package com.eickrono.api.identidade.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.eickrono.api.identidade.aplicacao.modelo.DispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.modelo.TokenDispositivoCanonico;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusDispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import com.eickrono.api.identidade.infraestrutura.configuracao.DispositivoProperties;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

class TokenDispositivoServiceTest {

    private static final Clock CLOCK_FIXO = Clock.fixed(Instant.parse("2024-05-10T10:15:30Z"), ZoneOffset.UTC);

    private TokenDispositivoService tokenDispositivoService;
    private DispositivoProperties propriedades;
    private RegistroDispositivo registroDispositivo;
    private DispositivoCanonico dispositivoCanonico;
    private DispositivoCanonicoJdbcFake dispositivoCanonicoJdbc;

    private void inicializarServico() {
        propriedades = new DispositivoProperties();
        propriedades.getToken().setSegredoHmac("segredo-test-token");
        propriedades.getToken().setTamanhoBytes(16);
        propriedades.getToken().setValidadeHoras(48);

        dispositivoCanonicoJdbc = new DispositivoCanonicoJdbcFake();
        tokenDispositivoService = new TokenDispositivoService(dispositivoCanonicoJdbc, propriedades, CLOCK_FIXO);

        registroDispositivo = new RegistroDispositivo(
                UUID.randomUUID(),
                "usuario-123",
                "usuario@test.com",
                "+5511999990000",
                "ios|iphone14,3|abcd",
                "iOS",
                "1.0.0",
                null,
                StatusRegistroDispositivo.PENDENTE,
                OffsetDateTime.now(CLOCK_FIXO),
                OffsetDateTime.now(CLOCK_FIXO).plusHours(9)
        );
        dispositivoCanonico = new DispositivoCanonico(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "usuario-123",
                1L,
                registroDispositivo.getFingerprint(),
                registroDispositivo.getPlataforma(),
                registroDispositivo.getVersaoAplicativo().orElse(null),
                null,
                StatusDispositivoIdentidade.ATIVO,
                OffsetDateTime.now(CLOCK_FIXO),
                OffsetDateTime.now(CLOCK_FIXO),
                null);
    }

    @Test
    void deveEmitirTokenRevogandoAnteriores() {
        inicializarServico();
        TokenDispositivoCanonico tokenAnterior = criarToken("hash-antigo", StatusTokenDispositivo.ATIVO,
                OffsetDateTime.now(CLOCK_FIXO).minusHours(2),
                OffsetDateTime.now(CLOCK_FIXO).plusHours(12));
        dispositivoCanonicoJdbc.tokens.add(tokenAnterior);

        TokenDispositivoService.TokenEmitido tokenEmitido =
                tokenDispositivoService.emitirToken(registroDispositivo, dispositivoCanonico, "usuario-123");

        assertThat(tokenEmitido.tokenClaro()).isNotBlank();
        assertThat(tokenEmitido.entidade().status()).isEqualTo(StatusTokenDispositivo.ATIVO);
        assertThat(tokenEmitido.entidade().emitidoEm()).isEqualTo(OffsetDateTime.now(CLOCK_FIXO));
        assertThat(dispositivoCanonicoJdbc.buscarToken(tokenAnterior.id()).orElseThrow().status())
                .isEqualTo(StatusTokenDispositivo.REVOGADO);
        assertThat(dispositivoCanonicoJdbc.buscarToken(tokenEmitido.entidade().id())).isPresent();
    }

    @Test
    void deveValidarTokenAtivo() {
        inicializarServico();
        TokenDispositivoService.TokenEmitido tokenEmitido =
                tokenDispositivoService.emitirToken(registroDispositivo, dispositivoCanonico, "usuario-123");

        Optional<TokenDispositivoCanonico> resultado =
                tokenDispositivoService.validarTokenAtivo("usuario-123", tokenEmitido.tokenClaro());

        assertThat(resultado).isPresent();
        assertThat(resultado.get().estaAtivo(OffsetDateTime.now(CLOCK_FIXO))).isTrue();
    }

    @Test
    void deveClassificarTokenRevogado() {
        inicializarServico();
        TokenDispositivoService.TokenEmitido tokenEmitido =
                tokenDispositivoService.emitirToken(registroDispositivo, dispositivoCanonico, "usuario-123");
        dispositivoCanonicoJdbc.revogarToken(
                tokenEmitido.entidade(),
                MotivoRevogacaoToken.SOLICITACAO_CLIENTE,
                OffsetDateTime.now(CLOCK_FIXO));

        ResultadoValidacaoTokenDispositivo resultado =
                tokenDispositivoService.validarToken("usuario-123", tokenEmitido.tokenClaro());

        assertThat(resultado.status()).isEqualTo(StatusValidacaoTokenDispositivo.REVOGADO);
    }

    @Test
    void deveClassificarTokenExpirado() {
        inicializarServico();
        TokenDispositivoService.TokenEmitido tokenEmitido =
                tokenDispositivoService.emitirToken(registroDispositivo, dispositivoCanonico, "usuario-123");
        TokenDispositivoCanonico tokenExpirado = new TokenDispositivoCanonico(
                tokenEmitido.entidade().id(),
                tokenEmitido.entidade().dispositivoId(),
                tokenEmitido.entidade().registroDispositivoId(),
                tokenEmitido.entidade().usuarioId(),
                tokenEmitido.entidade().usuarioSub(),
                tokenEmitido.entidade().tokenHash(),
                StatusTokenDispositivo.ATIVO,
                OffsetDateTime.now(CLOCK_FIXO).minusHours(48),
                OffsetDateTime.now(CLOCK_FIXO).minusMinutes(1),
                null,
                null);
        dispositivoCanonicoJdbc.substituir(tokenExpirado);

        ResultadoValidacaoTokenDispositivo resultado =
                tokenDispositivoService.validarToken("usuario-123", tokenEmitido.tokenClaro());

        assertThat(resultado.status()).isEqualTo(StatusValidacaoTokenDispositivo.EXPIRADO);
    }

    @Test
    void deveRevogarTokensPorSolicitacaoCliente() {
        inicializarServico();
        TokenDispositivoCanonico tokenAtivo = criarToken("hash-ativo", StatusTokenDispositivo.ATIVO,
                OffsetDateTime.now(CLOCK_FIXO),
                OffsetDateTime.now(CLOCK_FIXO).plusHours(24));
        dispositivoCanonicoJdbc.tokens.add(tokenAtivo);

        tokenDispositivoService.revogarTokensAtivos("usuario-123", MotivoRevogacaoToken.SOLICITACAO_CLIENTE);

        TokenDispositivoCanonico revogado = dispositivoCanonicoJdbc.buscarToken(tokenAtivo.id()).orElseThrow();
        assertThat(revogado.status()).isEqualTo(StatusTokenDispositivo.REVOGADO);
        assertThat(revogado.motivoRevogacaoOpt()).contains(MotivoRevogacaoToken.SOLICITACAO_CLIENTE);
    }

    @Test
    void devePrepararServicoComPropriedadesPadrao() {
        inicializarServico();
        assertThat(tokenDispositivoService).isNotNull();
        assertThat(propriedades.getToken().getTamanhoBytes()).isEqualTo(16);
        assertThat(propriedades.getToken().getValidadeHoras()).isEqualTo(48);
    }

    private TokenDispositivoCanonico criarToken(String hash,
                                                StatusTokenDispositivo status,
                                                OffsetDateTime emitidoEm,
                                                OffsetDateTime expiraEm) {
        return new TokenDispositivoCanonico(
                UUID.randomUUID(),
                dispositivoCanonico.id(),
                registroDispositivo.getId(),
                dispositivoCanonico.usuarioId(),
                dispositivoCanonico.usuarioSub(),
                hash,
                status,
                emitidoEm,
                expiraEm,
                null,
                null);
    }

    private final class DispositivoCanonicoJdbcFake extends DispositivoCanonicoJdbc {

        private final List<TokenDispositivoCanonico> tokens = new ArrayList<>();

        private DispositivoCanonicoJdbcFake() {
            super(mock(NamedParameterJdbcTemplate.class));
        }

        @Override
        public void revogarTokensAtivos(String usuarioSub, MotivoRevogacaoToken motivo, OffsetDateTime agora) {
            tokens.replaceAll(token -> usuarioSub.equals(token.usuarioSub()) && token.status() == StatusTokenDispositivo.ATIVO
                    ? new TokenDispositivoCanonico(
                            token.id(),
                            token.dispositivoId(),
                            token.registroDispositivoId(),
                            token.usuarioId(),
                            token.usuarioSub(),
                            token.tokenHash(),
                            StatusTokenDispositivo.REVOGADO,
                            token.emitidoEm(),
                            token.expiraEm(),
                            agora,
                            motivo)
                    : token);
        }

        @Override
        public TokenDispositivoCanonico emitirToken(RegistroDispositivo registro,
                                                    DispositivoCanonico dispositivo,
                                                    String tokenHash,
                                                    OffsetDateTime emitidoEm,
                                                    OffsetDateTime expiraEm) {
            TokenDispositivoCanonico token = new TokenDispositivoCanonico(
                    UUID.randomUUID(),
                    dispositivo.id(),
                    registro.getId(),
                    dispositivo.usuarioId(),
                    dispositivo.usuarioSub(),
                    tokenHash,
                    StatusTokenDispositivo.ATIVO,
                    emitidoEm,
                    expiraEm,
                    null,
                    null);
            tokens.add(token);
            return token;
        }

        @Override
        public Optional<TokenDispositivoCanonico> buscarTokenPorUsuarioHash(String usuarioSub, String hash) {
            return tokens.stream()
                    .filter(token -> usuarioSub.equals(token.usuarioSub()))
                    .filter(token -> hash.equals(token.tokenHash()))
                    .findFirst();
        }

        @Override
        public Optional<TokenDispositivoCanonico> buscarTokenPorUsuarioHashEStatus(
                String usuarioSub,
                String hash,
                StatusTokenDispositivo status) {
            return buscarTokenPorUsuarioHash(usuarioSub, hash)
                    .filter(token -> token.status() == status);
        }

        @Override
        public Optional<TokenDispositivoCanonico> buscarTokenPorHash(String hash) {
            return tokens.stream()
                    .filter(token -> hash.equals(token.tokenHash()))
                    .findFirst();
        }

        @Override
        public void revogarToken(TokenDispositivoCanonico token, MotivoRevogacaoToken motivo, OffsetDateTime agora) {
            substituir(new TokenDispositivoCanonico(
                    token.id(),
                    token.dispositivoId(),
                    token.registroDispositivoId(),
                    token.usuarioId(),
                    token.usuarioSub(),
                    token.tokenHash(),
                    StatusTokenDispositivo.REVOGADO,
                    token.emitidoEm(),
                    token.expiraEm(),
                    agora,
                    motivo));
        }

        private Optional<TokenDispositivoCanonico> buscarToken(UUID id) {
            return tokens.stream().filter(token -> token.id().equals(id)).findFirst();
        }

        private void substituir(TokenDispositivoCanonico novo) {
            tokens.removeIf(token -> token.id().equals(novo.id()));
            tokens.add(novo);
        }
    }
}
