package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.infraestrutura.configuracao.DispositivoProperties;
import com.eickrono.api.identidade.aplicacao.modelo.DispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.modelo.TokenDispositivoCanonico;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import jakarta.transaction.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Serviço responsável pela emissão e validação de tokens de dispositivos.
 */
@Service
public class TokenDispositivoService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TokenDispositivoService.class);
    private static final String HMAC_ALG = "HmacSHA256";

    private final DispositivoCanonicoJdbc dispositivoCanonicoJdbc;
    private final DispositivoProperties dispositivoProperties;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();
    private final Base64.Encoder base64Encoder = Base64.getUrlEncoder().withoutPadding();
    private final HexFormat hexFormat = HexFormat.of();

    @Autowired
    public TokenDispositivoService(DispositivoCanonicoJdbc dispositivoCanonicoJdbc,
                                   DispositivoProperties dispositivoProperties,
                                   Clock clock) {
        this.dispositivoCanonicoJdbc = Objects.requireNonNull(dispositivoCanonicoJdbc, "dispositivoCanonicoJdbc é obrigatório");
        this.dispositivoProperties = dispositivoProperties;
        this.clock = clock;
    }

    @Transactional
    public TokenEmitido emitirToken(RegistroDispositivo registro,
                                    DispositivoCanonico dispositivo,
                                    String usuarioSub) {
        Objects.requireNonNull(registro, "registro é obrigatório");
        Objects.requireNonNull(dispositivo, "dispositivo é obrigatório");
        Objects.requireNonNull(usuarioSub, "usuarioSub é obrigatório");

        revogarTokensAtivos(usuarioSub, MotivoRevogacaoToken.NOVO_DISPOSITIVO_CONFIRMANDO);

        OffsetDateTime agora = OffsetDateTime.now(clock);
        OffsetDateTime expiraEm = agora.plusHours(dispositivoProperties.getToken().getValidadeHoras());
        String tokenClaro = gerarTokenClaro();
        String hash = gerarHashToken(tokenClaro);

        TokenDispositivoCanonico entidade = dispositivoCanonicoJdbc.emitirToken(
                registro,
                dispositivo,
                hash,
                agora,
                expiraEm);

        LOGGER.info("Token de dispositivo emitido para usuarioSub={} registro={} fingerprint={}",
                usuarioSub, registro.getId(), registro.getFingerprint());

        return new TokenEmitido(tokenClaro, entidade);
    }

    @Transactional
    public void revogarTokensAtivos(String usuarioSub, MotivoRevogacaoToken motivo) {
        OffsetDateTime agora = OffsetDateTime.now(clock);
        dispositivoCanonicoJdbc.revogarTokensAtivos(usuarioSub, motivo, agora);
        LOGGER.info("Tokens de dispositivo ativos revogados. usuarioSub={} motivo={}", usuarioSub, motivo);
    }

    public Optional<TokenDispositivoCanonico> validarTokenAtivo(String usuarioSub, String tokenClaro) {
        if (!StringUtils.hasText(tokenClaro)) {
            return Optional.empty();
        }
        return dispositivoCanonicoJdbc.buscarTokenPorUsuarioHashEStatus(
                        usuarioSub,
                        gerarHashToken(tokenClaro),
                        StatusTokenDispositivo.ATIVO)
                .filter(token -> token.estaAtivo(OffsetDateTime.now(clock)));
    }

    public ResultadoValidacaoTokenDispositivo validarToken(String usuarioSub, String tokenClaro) {
        if (!StringUtils.hasText(tokenClaro)) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.AUSENTE, null);
        }
        String hash = gerarHashToken(tokenClaro);
        Optional<TokenDispositivoCanonico> tokenOpt = dispositivoCanonicoJdbc.buscarTokenPorUsuarioHash(usuarioSub, hash);
        if (tokenOpt.isEmpty()) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.INVALIDO, null);
        }

        TokenDispositivoCanonico token = tokenOpt.orElseThrow();
        OffsetDateTime agora = OffsetDateTime.now(clock);
        if (token.status() == StatusTokenDispositivo.REVOGADO) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.REVOGADO, token.expiraEm());
        }
        if (!token.estaAtivo(agora)) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.EXPIRADO, token.expiraEm());
        }
        return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.VALIDO, token.expiraEm());
    }

    public ResultadoValidacaoTokenDispositivo validarTokenSemUsuario(String tokenClaro) {
        if (!StringUtils.hasText(tokenClaro)) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.AUSENTE, null);
        }
        String hash = gerarHashToken(tokenClaro);
        Optional<TokenDispositivoCanonico> tokenOpt = dispositivoCanonicoJdbc.buscarTokenPorHash(hash);
        if (tokenOpt.isEmpty()) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.INVALIDO, null);
        }

        TokenDispositivoCanonico token = tokenOpt.orElseThrow();
        OffsetDateTime agora = OffsetDateTime.now(clock);
        if (token.status() == StatusTokenDispositivo.REVOGADO) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.REVOGADO, token.expiraEm());
        }
        if (!token.estaAtivo(agora)) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.EXPIRADO, token.expiraEm());
        }
        return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.VALIDO, token.expiraEm());
    }

    @Transactional
    public void revogarToken(final TokenDispositivoCanonico token,
                             final MotivoRevogacaoToken motivo) {
        dispositivoCanonicoJdbc.revogarToken(token, motivo, OffsetDateTime.now(clock));
    }

    private String gerarTokenClaro() {
        byte[] buffer = new byte[dispositivoProperties.getToken().getTamanhoBytes()];
        secureRandom.nextBytes(buffer);
        return base64Encoder.encodeToString(buffer);
    }

    private String gerarHashToken(String tokenClaro) {
        String segredo = dispositivoProperties.getToken().getSegredoHmac();
        if (!StringUtils.hasText(segredo)) {
            throw new IllegalStateException("identidade.dispositivo.token.segredo-hmac deve ser configurado");
        }
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), HMAC_ALG));
            byte[] resultado = mac.doFinal(tokenClaro.getBytes(StandardCharsets.UTF_8));
            return hexFormat.formatHex(resultado);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao gerar hash do token de dispositivo", e);
        }
    }

    public record TokenEmitido(String tokenClaro, TokenDispositivoCanonico entidade) {
    }
}
