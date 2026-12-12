package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.excecao.EntregaEmailException;
import com.eickrono.api.identidade.aplicacao.excecao.FluxoPublicoException;
import com.eickrono.api.identidade.aplicacao.modelo.ConfirmacaoCodigoRecuperacaoSenhaRealizada;
import com.eickrono.api.identidade.aplicacao.modelo.PoliticaCodigoDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.ContextoSolicitacaoFluxoPublico;
import com.eickrono.api.identidade.aplicacao.modelo.ProjetoFluxoPublicoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.RecuperacaoSenhaIniciada;
import com.eickrono.api.identidade.aplicacao.modelo.UsuarioCadastroKeycloakExistente;
import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.RecuperacaoSenha;
import com.eickrono.api.identidade.dominio.repositorio.CadastroContaRepositorio;
import com.eickrono.api.identidade.dominio.repositorio.RecuperacaoSenhaRepositorio;
import jakarta.transaction.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@Transactional
public class RecuperacaoSenhaService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RecuperacaoSenhaService.class);
    private static final String HMAC_ALG = "HmacSHA256";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RecuperacaoSenhaRepositorio recuperacaoSenhaRepositorio;
    private final CadastroContaRepositorio cadastroContaRepositorio;
    private final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak;
    private final CanalEnvioCodigoRecuperacaoSenhaEmail canalEnvioCodigoRecuperacaoSenhaEmail;
    private final PoliticaCodigoDispositivo dispositivoProperties;
    private final Clock clock;
    private final TokenDispositivoService tokenDispositivoService;
    private final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiapp;
    private final AuditoriaService auditoriaService;
    private final ResolvedorContextoFluxoPublico resolvedorContextoFluxoPublico;
    private final ResolvedorProjetoFluxoPublico resolvedorProjetoFluxoPublico;
    private final HexFormat hexFormat = HexFormat.of();

    @Autowired
    public RecuperacaoSenhaService(final RecuperacaoSenhaRepositorio recuperacaoSenhaRepositorio,
                                   final CadastroContaRepositorio cadastroContaRepositorio,
                                   final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
                                   final CanalEnvioCodigoRecuperacaoSenhaEmail canalEnvioCodigoRecuperacaoSenhaEmail,
                                   final PoliticaCodigoDispositivo dispositivoProperties,
                                   final Clock clock,
                                   final TokenDispositivoService tokenDispositivoService,
                                   final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiapp,
                                   final AuditoriaService auditoriaService,
                                   final ResolvedorContextoFluxoPublico resolvedorContextoFluxoPublico,
                                   final ResolvedorProjetoFluxoPublico resolvedorProjetoFluxoPublico) {
        this.recuperacaoSenhaRepositorio = Objects.requireNonNull(
                recuperacaoSenhaRepositorio, "recuperacaoSenhaRepositorio é obrigatório");
        this.cadastroContaRepositorio = Objects.requireNonNull(
                cadastroContaRepositorio, "cadastroContaRepositorio é obrigatório");
        this.clienteAdministracaoCadastroKeycloak = Objects.requireNonNull(
                clienteAdministracaoCadastroKeycloak, "clienteAdministracaoCadastroKeycloak é obrigatório");
        this.canalEnvioCodigoRecuperacaoSenhaEmail = Objects.requireNonNull(
                canalEnvioCodigoRecuperacaoSenhaEmail, "canalEnvioCodigoRecuperacaoSenhaEmail é obrigatório");
        this.dispositivoProperties = Objects.requireNonNull(dispositivoProperties, "dispositivoProperties é obrigatório");
        this.clock = Objects.requireNonNull(clock, "clock é obrigatório");
        this.tokenDispositivoService = Objects.requireNonNull(
                tokenDispositivoService, "tokenDispositivoService é obrigatório");
        this.sincronizacaoModeloMultiapp = sincronizacaoModeloMultiapp;
        this.auditoriaService = auditoriaService;
        this.resolvedorContextoFluxoPublico = Objects.requireNonNull(
                resolvedorContextoFluxoPublico, "resolvedorContextoFluxoPublico e obrigatorio");
        this.resolvedorProjetoFluxoPublico = Objects.requireNonNull(
                resolvedorProjetoFluxoPublico, "resolvedorProjetoFluxoPublico e obrigatorio");
    }

    public RecuperacaoSenhaIniciada iniciar(final String aplicacaoId, final String emailPrincipal) {
        return iniciar(aplicacaoId, emailPrincipal, null);
    }

    public RecuperacaoSenhaIniciada iniciar(final String aplicacaoId,
                                            final String emailPrincipal,
                                            final ContextoSolicitacaoFluxoPublico contextoSolicitacao) {
        ProjetoFluxoPublicoResolvido projeto = resolvedorProjetoFluxoPublico.resolverAtivo(aplicacaoId);
        String emailNormalizado = obrigatorio(emailPrincipal, "emailPrincipal").toLowerCase(Locale.ROOT);
        Optional<UUID> cadastroPendenteMesmoProjeto = buscarCadastroPendenteMesmoProjeto(
                emailNormalizado,
                projeto.clienteEcossistemaId()
        );
        if (cadastroPendenteMesmoProjeto.isPresent()) {
            return RecuperacaoSenhaIniciada.validarContatosCadastro(
                    cadastroPendenteMesmoProjeto.get(),
                    false
            );
        }
        OffsetDateTime agora = OffsetDateTime.now(clock);
        Optional<UsuarioCadastroKeycloakExistente> usuarioExistente =
                clienteAdministracaoCadastroKeycloak.buscarUsuarioPorEmail(emailNormalizado);
        String codigoClaro = gerarCodigoNumerico();
        ContextoSolicitacaoFluxoPublico contextoResolvido = resolvedorContextoFluxoPublico.resolver(
                emailNormalizado,
                contextoSolicitacao
        ).mesclarFaltantes(projeto.comoContextoPadrao());
        String materialHash = usuarioExistente.map(UsuarioCadastroKeycloakExistente::subjectRemoto)
                .filter(valor -> !valor.isBlank())
                .orElse("email-desconhecido:" + UUID.randomUUID());

        RecuperacaoSenha recuperacaoSenha = new RecuperacaoSenha(
                UUID.randomUUID(),
                usuarioExistente.map(UsuarioCadastroKeycloakExistente::subjectRemoto).orElse(null),
                emailNormalizado,
                hashCodigoEmail(codigoClaro, emailNormalizado, materialHash),
                agora,
                agora.plusHours(dispositivoProperties.expiracaoCodigoHoras()),
                agora,
                agora,
                contextoResolvido
        );
        recuperacaoSenha.registrarProjetoFluxoPublico(
                projeto.clienteEcossistemaId(),
                projeto.exigeValidacaoTelefone()
        );
        recuperacaoSenha = recuperacaoSenhaRepositorio.save(recuperacaoSenha);

        sincronizarRecuperacaoSeConfigurado(recuperacaoSenha);
        if (usuarioExistente.isPresent()) {
            try {
                canalEnvioCodigoRecuperacaoSenhaEmail.enviar(recuperacaoSenha, codigoClaro);
            } catch (EntregaEmailException ex) {
                throw traduzirFalhaEnvioRecuperacao(recuperacaoSenha, ex);
            }
        }

        return RecuperacaoSenhaIniciada.validarCodigoRecuperacao(recuperacaoSenha.getFluxoId());
    }

    public ConfirmacaoCodigoRecuperacaoSenhaRealizada confirmarCodigo(final UUID fluxoId, final String codigo) {
        RecuperacaoSenha recuperacaoSenha = obterRecuperacao(fluxoId);
        if (recuperacaoSenha.senhaJaRedefinida()) {
            return new ConfirmacaoCodigoRecuperacaoSenhaRealizada(fluxoId, true, false);
        }
        if (recuperacaoSenha.codigoJaConfirmado()) {
            return new ConfirmacaoCodigoRecuperacaoSenhaRealizada(fluxoId, true, true);
        }

        OffsetDateTime agora = OffsetDateTime.now(clock);
        if (recuperacaoSenha.codigoExpirado(agora)) {
            throw new ResponseStatusException(HttpStatus.GONE, "O código de recuperação expirou.");
        }
        if (recuperacaoSenha.getTentativasConfirmacaoEmail() >= dispositivoProperties.tentativasMaximasCodigo()) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "O limite de tentativas de recuperação foi atingido."
            );
        }

        recuperacaoSenha.registrarTentativaConfirmacao(agora);
        String codigoNormalizado = obrigatorio(codigo, "codigo");
        if (!recuperacaoSenha.possuiDestinoReal()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "O código de recuperação informado é inválido.");
        }
        if (!Objects.equals(
                recuperacaoSenha.getCodigoEmailHash(),
                hashCodigoEmail(
                        codigoNormalizado,
                        recuperacaoSenha.getEmailPrincipal(),
                        recuperacaoSenha.getSubjectRemoto()))) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "O código de recuperação informado é inválido.");
        }

        recuperacaoSenha.marcarCodigoConfirmado(agora);
        sincronizarRecuperacaoSeConfigurado(recuperacaoSenha);
        return new ConfirmacaoCodigoRecuperacaoSenhaRealizada(fluxoId, true, true);
    }

    public void reenviarCodigo(final UUID fluxoId) {
        RecuperacaoSenha recuperacaoSenha = obterRecuperacao(fluxoId);
        if (recuperacaoSenha.senhaJaRedefinida() || recuperacaoSenha.codigoJaConfirmado()) {
            return;
        }
        if (recuperacaoSenha.ultrapassouReenviosEmail(dispositivoProperties.reenviosMaximosCodigo())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "O limite de reenvios foi atingido.");
        }

        OffsetDateTime agora = OffsetDateTime.now(clock);
        String codigoClaro = gerarCodigoNumerico();
        String materialHash = recuperacaoSenha.possuiDestinoReal()
                ? recuperacaoSenha.getSubjectRemoto()
                : "email-desconhecido:" + UUID.randomUUID();
        recuperacaoSenha.atualizarCodigoEmail(
                hashCodigoEmail(codigoClaro, recuperacaoSenha.getEmailPrincipal(), materialHash),
                agora,
                agora.plusHours(dispositivoProperties.expiracaoCodigoHoras()),
                agora
        );
        sincronizarRecuperacaoSeConfigurado(recuperacaoSenha);
        if (recuperacaoSenha.possuiDestinoReal()) {
            try {
                canalEnvioCodigoRecuperacaoSenhaEmail.enviar(recuperacaoSenha, codigoClaro);
            } catch (EntregaEmailException ex) {
                throw traduzirFalhaEnvioRecuperacao(recuperacaoSenha, ex);
            }
        }
    }

    private FluxoPublicoException traduzirFalhaEnvioRecuperacao(final RecuperacaoSenha recuperacaoSenha,
                                                                final EntregaEmailException excecao) {
        LOGGER.warn(
                "recuperacao_senha_envio_email_falhou codigo={} tipoErro={}",
                excecao.getCodigo(),
                excecao.getClass().getSimpleName()
        );
        if (auditoriaService != null) {
            auditoriaService.registrarEvento(
                    "RECUPERACAO_EMAIL_FALHA",
                    Objects.requireNonNullElse(recuperacaoSenha.getSubjectRemoto(), recuperacaoSenha.getFluxoId().toString()),
                    "codigo=" + excecao.getCodigo()
                            + ";fluxoId=" + recuperacaoSenha.getFluxoId()
            );
        }
        return new FluxoPublicoException(
                HttpStatus.SERVICE_UNAVAILABLE,
                excecao.getCodigo(),
                excecao.getMensagemPublica()
        );
    }

    private Optional<UUID> buscarCadastroPendenteMesmoProjeto(final String emailPrincipal,
                                                              final Long clienteEcossistemaId) {
        return cadastroContaRepositorio.findAllByEmailPrincipal(emailPrincipal).stream()
                .filter(cadastro -> Objects.equals(cadastro.getClienteEcossistemaId(), clienteEcossistemaId))
                .filter(this::cadastroPendenteMesmoProjeto)
                .map(CadastroConta::getCadastroId)
                .findFirst();
    }

    private boolean cadastroPendenteMesmoProjeto(final CadastroConta cadastroConta) {
        return !cadastroConta.emailJaConfirmado() || !cadastroConta.etapaTelefoneConcluida();
    }

    public void redefinirSenha(final UUID fluxoId, final String senhaPura, final String confirmacaoSenha) {
        RecuperacaoSenha recuperacaoSenha = obterRecuperacao(fluxoId);
        if (!recuperacaoSenha.codigoJaConfirmado()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A recuperação de senha ainda não foi validada por código."
            );
        }
        if (recuperacaoSenha.senhaJaRedefinida()) {
            return;
        }

        String senha = exigirSenhaObrigatoria(senhaPura, "senha");
        String confirmacao = exigirSenhaObrigatoria(confirmacaoSenha, "confirmacaoSenha");
        if (!Objects.equals(senha, confirmacao)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "A confirmação de senha não confere.");
        }
        validarPoliticaSenha(senha);

        if (!recuperacaoSenha.possuiDestinoReal()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Não foi possível redefinir a senha informada.");
        }

        clienteAdministracaoCadastroKeycloak.redefinirSenha(recuperacaoSenha.getSubjectRemoto(), senha);
        tokenDispositivoService.revogarTokensAtivos(
                recuperacaoSenha.getSubjectRemoto(),
                MotivoRevogacaoToken.REDEFINICAO_SENHA
        );
        encerrarSessoesAutenticadasSePossivel(recuperacaoSenha.getSubjectRemoto());
        recuperacaoSenha.marcarSenhaRedefinida(OffsetDateTime.now(clock));
        sincronizarRecuperacaoSeConfigurado(recuperacaoSenha);
    }

    public static void validarPoliticaSenha(final String senhaPura) {
        String senha = exigirSenhaObrigatoria(senhaPura, "senha").trim();
        boolean possuiMaiuscula = senha.chars().anyMatch(Character::isUpperCase);
        boolean possuiMinuscula = senha.chars().anyMatch(Character::isLowerCase);
        boolean possuiNumero = senha.chars().anyMatch(Character::isDigit);
        boolean possuiEspecial = senha.chars().anyMatch(caractere -> !Character.isLetterOrDigit(caractere));
        if (senha.length() < 8 || !possuiMaiuscula || !possuiMinuscula || !possuiNumero || !possuiEspecial) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "A senha deve ter no mínimo 8 caracteres, uma letra maiúscula, uma letra minúscula, um número e um caractere especial."
            );
        }
    }

    private RecuperacaoSenha obterRecuperacao(final UUID fluxoId) {
        if (fluxoId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fluxoId é obrigatório.");
        }
        return recuperacaoSenhaRepositorio.findByFluxoId(fluxoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fluxo de recuperação não encontrado."));
    }

    private String gerarCodigoNumerico() {
        int limite = (int) Math.pow(10, dispositivoProperties.tamanhoCodigo());
        String formato = "%0" + dispositivoProperties.tamanhoCodigo() + "d";
        return formato.formatted(SECURE_RANDOM.nextInt(limite));
    }

    private String hashCodigoEmail(final String codigoClaro,
                                   final String emailPrincipal,
                                   final String subjectRemoto) {
        String material = obrigatorio(codigoClaro, "codigoClaro")
                + "|" + obrigatorio(emailPrincipal, "emailPrincipal")
                + "|" + obrigatorio(subjectRemoto, "subjectRemoto")
                + "|RECUPERACAO_SENHA";
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(
                    dispositivoProperties.segredoHmacCodigo().getBytes(StandardCharsets.UTF_8),
                    HMAC_ALG
            ));
            return hexFormat.formatHex(mac.doFinal(material.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Falha ao calcular o hash do código de recuperação de senha.", ex);
        }
    }

    private static String obrigatorio(final String valor, final String campo) {
        String normalizado = Objects.requireNonNull(valor, campo + " é obrigatório").trim();
        if (normalizado.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, campo + " é obrigatório.");
        }
        return normalizado;
    }

    static String exigirSenhaObrigatoria(final String senha, final String campo) {
        if (senha == null || senha.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, campo + " é obrigatório.");
        }
        return senha;
    }

    private void sincronizarRecuperacaoSeConfigurado(final RecuperacaoSenha recuperacaoSenha) {
        if (sincronizacaoModeloMultiapp != null) {
            sincronizacaoModeloMultiapp.sincronizarRecuperacaoSenha(recuperacaoSenha);
        }
    }

    private void encerrarSessoesAutenticadasSePossivel(final String subjectRemoto) {
        try {
            clienteAdministracaoCadastroKeycloak.encerrarSessoesUsuario(subjectRemoto);
        } catch (RuntimeException exception) {
            LOGGER.warn(
                    "Falha ao encerrar sessoes remotas apos redefinicao de senha. tipoErro={}",
                    exception.getClass().getSimpleName()
            );
        }
    }
}
