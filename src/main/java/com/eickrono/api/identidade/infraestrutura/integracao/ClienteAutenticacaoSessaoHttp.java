package com.eickrono.api.identidade.infraestrutura.integracao;

import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

import com.eickrono.api.identidade.aplicacao.excecao.AtestacaoAppInvalidaException;
import com.eickrono.api.identidade.aplicacao.modelo.CadastroKeycloakProvisionado;
import com.eickrono.api.identidade.aplicacao.modelo.ComprovanteAtestacaoAppEntrada;
import com.eickrono.api.identidade.aplicacao.modelo.DesafioAtestacaoGerado;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import com.eickrono.api.identidade.aplicacao.modelo.StatusValidacaoAtestacaoApp;
import com.eickrono.api.identidade.aplicacao.modelo.UsuarioCadastroKeycloakExistente;
import com.eickrono.api.identidade.aplicacao.modelo.ValidacaoAtestacaoAppConcluida;
import com.eickrono.api.identidade.aplicacao.modelo.ValidacaoLocalAtestacaoAppResultado;
import com.eickrono.api.identidade.aplicacao.modelo.ValidacaoOficialAtestacaoAppResultado;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAutenticacaoSessao;
import com.eickrono.api.identidade.dominio.modelo.OperacaoAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.PlataformaAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.ProvedorAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import com.eickrono.api.identidade.dominio.modelo.TipoComprovanteAtestacaoApp;
import com.eickrono.api.identidade.infraestrutura.configuracao.ConfiguradorRestTemplateBackchannelMtls;
import com.eickrono.api.identidade.infraestrutura.configuracao.IntegracaoInternaProperties;
import com.eickrono.api.identidade.infraestrutura.configuracao.PerfilDominioBackchannelProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriUtils;

/** Encaminha as operações de autenticação e conta ao serviço central. */
@Component
public final class ClienteAutenticacaoSessaoHttp implements ClienteAutenticacaoSessao {

    private static final String HEADER_SEGREDO_INTERNO = "X-Eickrono-Internal-Secret";
    private static final String CAMINHO_SESSAO_INTERNA = "/identidade/sessoes/interna";
    private static final String CAMINHO_ATESTACOES_PUBLICAS = "/api/publica/atestacoes";
    private static final String CAMINHO_RENOVACAO = CAMINHO_SESSAO_INTERNA + "/renovacao";
    private static final String CAMINHO_SOCIAL = CAMINHO_SESSAO_INTERNA + "/social";
    private static final String CAMINHO_ATIVACAO = CAMINHO_SESSAO_INTERNA + "/usuarios/%s/ativacao";
    private static final String CAMINHO_SENHA = CAMINHO_SESSAO_INTERNA + "/usuarios/%s/senha";
    private static final String CAMINHO_ENCERRAR_SESSOES = CAMINHO_SESSAO_INTERNA + "/usuarios/%s/sessoes/encerramento";
    private static final String CAMINHO_BUSCAR_USUARIO = CAMINHO_SESSAO_INTERNA + "/usuarios?email=%s";
    private static final String CAMINHO_REMOVER_USUARIO = CAMINHO_SESSAO_INTERNA + "/usuarios/%s";
    private static final String CAMINHO_CRIAR_USUARIO_PENDENTE = CAMINHO_SESSAO_INTERNA + "/usuarios/pendentes";
    private static final String CAMINHO_VINCULOS_SOCIAIS =
            CAMINHO_SESSAO_INTERNA + "/usuarios/%s/identidades-federadas";
    private static final String CAMINHO_VINCULO_SOCIAL = CAMINHO_VINCULOS_SOCIAIS + "/%s";
    private static final String MENSAGEM_FALHA =
            "Nao foi possivel operar a sessao no servidor central de autenticacao.";
    private static final DefaultResponseErrorHandler NO_OP_ERROR_HANDLER = new NoOpResponseErrorHandler();

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String urlAutenticacaoBase;
    private final String segredoInterno;
    private final ClienteTokenBackchannelPerfilKeycloak clienteTokenBackchannelPerfilKeycloak;

    public ClienteAutenticacaoSessaoHttp(
            final RestTemplateBuilder restTemplateBuilder,
            final ObjectMapper objectMapper,
            final PerfilDominioBackchannelProperties perfilDominioBackchannelProperties,
            final IntegracaoInternaProperties integracaoInternaProperties,
            final ConfiguradorRestTemplateBackchannelMtls configuradorRestTemplateBackchannelMtls,
            final ClienteTokenBackchannelPerfilKeycloak clienteTokenBackchannelPerfilKeycloak) {
        PerfilDominioBackchannelProperties perfil = Objects.requireNonNull(
                perfilDominioBackchannelProperties,
                "perfilDominioBackchannelProperties e obrigatorio"
        );
        this.urlAutenticacaoBase = Objects.requireNonNull(
                perfil.getDisponibilidadeUrlBase(),
                "integracao.perfil.disponibilidade-url-base e obrigatorio"
        ).replaceAll("/+$", "");
        this.restTemplate = Objects.requireNonNull(
                        configuradorRestTemplateBackchannelMtls,
                        "configuradorRestTemplateBackchannelMtls e obrigatorio")
                .configurar(restTemplateBuilder, urlAutenticacaoBase, perfil.getTimeout())
                .errorHandler(NO_OP_ERROR_HANDLER)
                .build();
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper e obrigatorio");
        this.segredoInterno = Objects.requireNonNull(integracaoInternaProperties, "integracaoInternaProperties e obrigatorio")
                .getSegredo();
        this.clienteTokenBackchannelPerfilKeycloak = Objects.requireNonNull(
                clienteTokenBackchannelPerfilKeycloak,
                "clienteTokenBackchannelPerfilKeycloak e obrigatorio"
        );
    }

    @Override
    public DesafioAtestacaoGerado gerarDesafioAtestacaoApp(final OperacaoAtestacaoApp operacao,
                                                           final PlataformaAtestacaoApp plataforma,
                                                           final String usuarioSub,
                                                           final Long pessoaIdPerfil,
                                                           final UUID cadastroId,
                                                           final UUID registroDispositivoId,
                                                           final String ipSolicitante,
                                                           final String userAgentSolicitante) {
        HttpHeaders headers = cabecalhos();
        if (StringUtils.hasText(ipSolicitante)) {
            headers.set("X-Forwarded-For", ipSolicitante);
        }
        if (StringUtils.hasText(userAgentSolicitante)) {
            headers.set(HttpHeaders.USER_AGENT, userAgentSolicitante);
        }
        ResponseEntity<String> response = requisitar(
                HttpMethod.POST,
                CAMINHO_ATESTACOES_PUBLICAS + "/desafios",
                new CriarDesafioAtestacaoRequest(
                        operacao,
                        plataforma,
                        usuarioSub,
                        pessoaIdPerfil,
                        cadastroId,
                        registroDispositivoId
                ),
                headers
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            validarRespostaAtestacao(response.getStatusCode().value(), response.getBody());
        }
        return lerResposta(response.getBody(), DesafioAtestacaoGerado.class);
    }

    @Override
    public ValidacaoAtestacaoAppConcluida validarAtestacaoApp(final ComprovanteAtestacaoAppEntrada comprovante) {
        ResponseEntity<String> response = postar(
                CAMINHO_ATESTACOES_PUBLICAS + "/validacoes",
                new ValidarAtestacaoRequest(comprovante)
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            validarRespostaAtestacao(response.getStatusCode().value(), response.getBody());
        }
        RespostaValidacaoAtestacao resposta = lerResposta(response.getBody(), RespostaValidacaoAtestacao.class);
        return new ValidacaoAtestacaoAppConcluida(
                new ValidacaoLocalAtestacaoAppResultado(
                        resposta.identificadorDesafio(),
                        resposta.operacao(),
                        resposta.plataforma(),
                        resposta.provedorEsperado(),
                        resposta.criadoEm(),
                        resposta.expiraEm(),
                        resposta.geradoEm(),
                        resposta.chaveId()
                ),
                new ValidacaoOficialAtestacaoAppResultado(
                        resposta.validacaoOficialExecutada(),
                        resposta.resumoValidacaoOficial(),
                        resposta.appRecognitionVerdict(),
                        resposta.appLicensingVerdict(),
                        resposta.deviceRecognitionVerdict()
                ),
                resposta.statusValidacao()
        );
    }

    @Override
    public SessaoInternaAutenticada autenticar(final String login, final String senha) {
        return postarSessao(CAMINHO_SESSAO_INTERNA, new CriarSessaoInternaRequest(login, senha));
    }

    @Override
    public SessaoInternaAutenticada renovar(final String refreshToken, final String tokenDispositivo) {
        return postarSessao(CAMINHO_RENOVACAO, new RenovarSessaoInternaRequest(refreshToken, tokenDispositivo));
    }

    @Override
    public SessaoInternaAutenticada autenticarSocial(final String provedor, final String tokenExterno) {
        return postarSessao(CAMINHO_SOCIAL, new CriarSessaoSocialInternaRequest(provedor, tokenExterno));
    }

    @Override
    public void confirmarEmailEAtivarUsuario(final String subjectRemoto,
                                             final String nomeCompleto,
                                             final LocalDate dataNascimento) {
        ResponseEntity<String> response = postar(
                CAMINHO_ATIVACAO.formatted(codificarSubject(subjectRemoto)),
                new ConfirmarEmailEAtivarUsuarioRequest(
                        Objects.requireNonNull(nomeCompleto, "nomeCompleto e obrigatorio"),
                        dataNascimento
                )
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw traduzirErro(response.getStatusCode().value(), response.getBody());
        }
    }

    @Override
    public void removerUsuarioPendente(final String subjectRemoto) {
        ResponseEntity<String> response = requisitar(
                HttpMethod.DELETE,
                CAMINHO_REMOVER_USUARIO.formatted(codificarSubject(subjectRemoto)),
                null
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw traduzirErro(response.getStatusCode().value(), response.getBody());
        }
    }

    @Override
    public CadastroKeycloakProvisionado criarUsuarioPendente(final String nomeCompleto,
                                                             final String usuarioAutenticacao,
                                                             final String emailPrincipal,
                                                             final String senhaPura) {
        String nome = Objects.requireNonNull(nomeCompleto, "nomeCompleto e obrigatorio").trim();
        String usuario = Objects.requireNonNull(usuarioAutenticacao, "usuarioAutenticacao e obrigatorio").trim();
        String email = Objects.requireNonNull(emailPrincipal, "emailPrincipal e obrigatorio").trim();
        String senha = Objects.requireNonNull(senhaPura, "senhaPura e obrigatoria");
        if (!StringUtils.hasText(nome) || !StringUtils.hasText(usuario)
                || !StringUtils.hasText(email) || !StringUtils.hasText(senha)) {
            throw new ResponseStatusException(BAD_REQUEST, "Dados para criar a conta pendente são obrigatórios.");
        }
        ResponseEntity<String> response = postar(
                CAMINHO_CRIAR_USUARIO_PENDENTE,
                new CriarUsuarioPendenteRequest(nome, usuario, email, senha)
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw traduzirErro(response.getStatusCode().value(), response.getBody());
        }
        try {
            JsonNode payload = objectMapper.readTree(Objects.requireNonNullElse(response.getBody(), "{}"));
            String subjectRemoto = textoResposta(payload, "subjectRemoto", null);
            if (!StringUtils.hasText(subjectRemoto)) {
                throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA);
            }
            return new CadastroKeycloakProvisionado(
                    subjectRemoto,
                    textoResposta(payload, "emailPrincipal", email),
                    textoResposta(payload, "nomeCompleto", nome)
            );
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA, exception);
        }
    }

    @Override
    public void redefinirSenha(final String subjectRemoto, final String senha) {
        ResponseEntity<String> response = postar(
                CAMINHO_SENHA.formatted(codificarSubject(subjectRemoto)),
                new RedefinirSenhaInternaRequest(Objects.requireNonNull(senha, "senha e obrigatoria"))
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw traduzirErro(response.getStatusCode().value(), response.getBody());
        }
    }

    @Override
    public void encerrarSessoes(final String subjectRemoto) {
        ResponseEntity<String> response = postar(
                CAMINHO_ENCERRAR_SESSOES.formatted(codificarSubject(subjectRemoto)),
                null
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw traduzirErro(response.getStatusCode().value(), response.getBody());
        }
    }

    @Override
    public Optional<UsuarioCadastroKeycloakExistente> buscarUsuarioPorEmail(final String emailPrincipal) {
        String emailNormalizado = Objects.requireNonNull(emailPrincipal, "emailPrincipal e obrigatorio").trim();
        if (emailNormalizado.isBlank()) {
            return Optional.empty();
        }
        String caminho = CAMINHO_BUSCAR_USUARIO.formatted(
                UriUtils.encodeQueryParam(emailNormalizado, StandardCharsets.UTF_8)
        );
        ResponseEntity<String> response = requisitar(HttpMethod.GET, caminho, null);
        if (response.getStatusCode() == NOT_FOUND) {
            return Optional.empty();
        }
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw traduzirErro(response.getStatusCode().value(), response.getBody());
        }
        try {
            JsonNode payload = objectMapper.readTree(Objects.requireNonNullElse(response.getBody(), "{}"));
            String subjectRemoto = textoResposta(payload, "subjectRemoto", null);
            if (!StringUtils.hasText(subjectRemoto)) {
                throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA);
            }
            String emailRetornado = textoResposta(payload, "emailPrincipal", emailNormalizado);
            if (!emailNormalizado.equalsIgnoreCase(emailRetornado)) {
                throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA);
            }
            JsonNode emailVerificado = payload.get("emailVerificado");
            JsonNode habilitado = payload.get("habilitado");
            JsonNode createdTimestamp = payload.get("createdTimestamp");
            if ((emailVerificado != null && !emailVerificado.isNull() && !emailVerificado.isBoolean())
                    || (habilitado != null && !habilitado.isNull() && !habilitado.isBoolean())
                    || (createdTimestamp != null && !createdTimestamp.isNull()
                    && (!createdTimestamp.isIntegralNumber() || !createdTimestamp.canConvertToLong()
                    || createdTimestamp.asLong() < 0))) {
                throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA);
            }
            return Optional.of(new UsuarioCadastroKeycloakExistente(
                    subjectRemoto,
                    emailRetornado,
                    emailVerificado != null && !emailVerificado.isNull() && emailVerificado.asBoolean(),
                    habilitado != null && !habilitado.isNull() && habilitado.asBoolean(),
                    createdTimestamp == null || createdTimestamp.isNull() ? 0L : createdTimestamp.asLong()
            ));
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA, exception);
        }
    }

    @Override
    public void vincularIdentidadeFederada(final String subjectRemoto,
                                           final IdentidadeFederadaKeycloak identidadeFederada) {
        IdentidadeFederadaKeycloak identidade = Objects.requireNonNull(
                identidadeFederada,
                "identidadeFederada e obrigatoria"
        );
        ResponseEntity<String> response = postar(
                CAMINHO_VINCULOS_SOCIAIS.formatted(codificarSubject(subjectRemoto)),
                new VincularIdentidadeFederadaRequest(
                        identidade.provedor().getAliasApi(),
                        identidade.identificadorCanonico(),
                        identidade.nomeUsuarioExterno()
                )
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw traduzirErro(response.getStatusCode().value(), response.getBody());
        }
    }

    @Override
    public List<IdentidadeFederadaKeycloak> listarIdentidadesFederadas(final String subjectRemoto) {
        ResponseEntity<String> response = requisitar(
                HttpMethod.GET,
                CAMINHO_VINCULOS_SOCIAIS.formatted(codificarSubject(subjectRemoto)),
                null
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw traduzirErro(response.getStatusCode().value(), response.getBody());
        }
        try {
            JsonNode lista = objectMapper.readTree(Objects.requireNonNullElse(response.getBody(), "[]"));
            if (!lista.isArray()) {
                throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA);
            }
            List<IdentidadeFederadaKeycloak> identidades = new ArrayList<>();
            for (JsonNode item : lista) {
                ProvedorVinculoSocial.fromAlias(item.path("aliasProvedor").asText(null))
                        .ifPresent(provedor -> identidades.add(new IdentidadeFederadaKeycloak(
                                provedor,
                                textoOuNulo(item.path("identificadorExterno").asText(null)),
                                textoOuNulo(item.path("nomeUsuarioExterno").asText(null)))));
            }
            return identidades;
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA, exception);
        }
    }

    @Override
    public void removerIdentidadeFederada(final String subjectRemoto, final ProvedorVinculoSocial provedor) {
        String alias = Objects.requireNonNull(provedor, "provedor e obrigatorio").getAliasApi();
        ResponseEntity<String> response = requisitar(
                HttpMethod.DELETE,
                CAMINHO_VINCULO_SOCIAL.formatted(
                        codificarSubject(subjectRemoto),
                        UriUtils.encodePathSegment(alias, StandardCharsets.UTF_8)
                ),
                null
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw traduzirErro(response.getStatusCode().value(), response.getBody());
        }
    }

    private String codificarSubject(final String subjectRemoto) {
        return UriUtils.encodePathSegment(
                Objects.requireNonNull(subjectRemoto, "subjectRemoto e obrigatorio"),
                StandardCharsets.UTF_8
        );
    }

    private String textoOuNulo(final String valor) {
        return StringUtils.hasText(valor) ? valor.trim() : null;
    }

    private String textoResposta(final JsonNode payload, final String campo, final String fallback) {
        JsonNode valor = payload == null ? null : payload.get(campo);
        if (valor == null || valor.isNull()) {
            return fallback;
        }
        if (!valor.isTextual() || !StringUtils.hasText(valor.asText())) {
            throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA);
        }
        return valor.asText();
    }

    private SessaoInternaAutenticada postarSessao(final String caminho, final Object request) {
        ResponseEntity<String> response = postar(caminho, request);
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw traduzirErro(response.getStatusCode().value(), response.getBody());
        }
        return lerSessao(response.getBody());
    }

    private ResponseEntity<String> postar(final String caminho, final Object request) {
        return requisitar(HttpMethod.POST, caminho, request);
    }

    private ResponseEntity<String> requisitar(final HttpMethod metodo, final String caminho, final Object request) {
        return requisitar(metodo, caminho, request, cabecalhos());
    }

    private ResponseEntity<String> requisitar(final HttpMethod metodo,
                                              final String caminho,
                                              final Object request,
                                              final HttpHeaders headers) {
        try {
            return restTemplate.exchange(
                    URI.create(urlAutenticacaoBase + caminho),
                    metodo,
                    new HttpEntity<>(request, headers),
                    String.class
            );
        } catch (RestClientException exception) {
            throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA, exception);
        }
    }

    private HttpHeaders cabecalhos() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HEADER_SEGREDO_INTERNO, segredoInterno);
        headers.setBearerAuth(clienteTokenBackchannelPerfilKeycloak.obterTokenBearer());
        return headers;
    }

    private SessaoInternaAutenticada lerSessao(final String body) {
        try {
            JsonNode payload = objectMapper.readTree(Objects.requireNonNullElse(body, "{}"));
            JsonNode autenticado = payload == null ? null : payload.get("autenticado");
            JsonNode tipoToken = payload == null ? null : payload.get("tipoToken");
            JsonNode accessToken = payload == null ? null : payload.get("accessToken");
            JsonNode refreshToken = payload == null ? null : payload.get("refreshToken");
            JsonNode expiresIn = payload == null ? null : payload.get("expiresIn");
            if (autenticado == null || !autenticado.isBoolean() || !autenticado.asBoolean()
                    || accessToken == null || !accessToken.isTextual() || !StringUtils.hasText(accessToken.asText())
                    || (tipoToken != null && !tipoToken.isNull()
                    && (!tipoToken.isTextual() || !StringUtils.hasText(tipoToken.asText())))
                    || (refreshToken != null && !refreshToken.isNull()
                    && (!refreshToken.isTextual() || !StringUtils.hasText(refreshToken.asText())))
                    || expiresIn == null || !expiresIn.isIntegralNumber() || !expiresIn.canConvertToLong()
                    || expiresIn.asLong() <= 0) {
                throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA);
            }
            return new SessaoInternaAutenticada(
                    autenticado.asBoolean(),
                    tipoToken == null || tipoToken.isNull() ? "Bearer" : tipoToken.asText(),
                    accessToken.asText(),
                    refreshToken == null || refreshToken.isNull() ? null : refreshToken.asText(),
                    expiresIn.asLong()
            );
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA, exception);
        }
    }

    private ResponseStatusException traduzirErro(final int status, final String body) {
        String detalhe = extrairDetalhe(body);
        if (status == BAD_REQUEST.value()) {
            return new ResponseStatusException(BAD_REQUEST, StringUtils.hasText(detalhe) ? detalhe : MENSAGEM_FALHA);
        }
        if (status == CONFLICT.value()) {
            return new ResponseStatusException(CONFLICT, StringUtils.hasText(detalhe) ? detalhe : MENSAGEM_FALHA);
        }
        if (status == UNAUTHORIZED.value()
                && StringUtils.hasText(detalhe)
                && !falhaAutorizacaoInterna(detalhe)) {
            return new ResponseStatusException(UNAUTHORIZED, detalhe);
        }
        return new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA);
    }

    private void validarRespostaAtestacao(final int status, final String body) {
        if (status == UNPROCESSABLE_ENTITY.value()) {
            try {
                JsonNode payload = objectMapper.readTree(Objects.requireNonNullElse(body, "{}"));
                JsonNode codigo = payload.path("codigo");
                JsonNode mensagem = payload.path("mensagem");
                if (codigo.isTextual() && StringUtils.hasText(codigo.asText())
                        && mensagem.isTextual() && StringUtils.hasText(mensagem.asText())) {
                    throw new AtestacaoAppInvalidaException(codigo.asText(), mensagem.asText());
                }
            } catch (JsonProcessingException exception) {
                throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA, exception);
            }
        }
        throw traduzirErro(status, body);
    }

    private <T> T lerResposta(final String body, final Class<T> tipoResposta) {
        try {
            return objectMapper.readValue(Objects.requireNonNullElse(body, "{}"), tipoResposta);
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(BAD_GATEWAY, MENSAGEM_FALHA, exception);
        }
    }

    private String extrairDetalhe(final String body) {
        try {
            JsonNode payload = objectMapper.readTree(Objects.requireNonNullElse(body, "{}"));
            String detalhe = payload.path("detail").asText("");
            return StringUtils.hasText(detalhe) ? detalhe : payload.path("error_description").asText("");
        } catch (JsonProcessingException exception) {
            return "";
        }
    }

    private static boolean falhaAutorizacaoInterna(final String detalhe) {
        String normalizado = detalhe.toLowerCase(Locale.ROOT);
        return normalizado.contains("segredo interno")
                || normalizado.contains("jwt interno")
                || normalizado.contains("cliente interno")
                || normalizado.contains("authentication is required");
    }

    private record CriarSessaoInternaRequest(String login, String senha) {
    }

    private record RenovarSessaoInternaRequest(String refreshToken, String tokenDispositivo) {
    }

    private record CriarSessaoSocialInternaRequest(String provedor, String tokenExterno) {
    }

    private record RedefinirSenhaInternaRequest(String senha) {
    }

    private record CriarUsuarioPendenteRequest(
            String nomeCompleto,
            String usuarioAutenticacao,
            String emailPrincipal,
            String senhaPura
    ) {
    }

    private record ConfirmarEmailEAtivarUsuarioRequest(String nomeCompleto, LocalDate dataNascimento) {
    }

    private record VincularIdentidadeFederadaRequest(
            String aliasProvedor,
            String identificadorExterno,
            String nomeUsuarioExterno
    ) {
    }

    private record CriarDesafioAtestacaoRequest(
            OperacaoAtestacaoApp operacao,
            PlataformaAtestacaoApp plataforma,
            String usuarioSub,
            Long pessoaIdPerfil,
            UUID cadastroId,
            UUID registroDispositivoId
    ) {
    }

    private record ValidarAtestacaoRequest(
            PlataformaAtestacaoApp plataforma,
            ProvedorAtestacaoApp provedor,
            TipoComprovanteAtestacaoApp tipoComprovante,
            String identificadorDesafio,
            String desafioBase64,
            String conteudoComprovante,
            @JsonFormat(shape = JsonFormat.Shape.STRING) OffsetDateTime geradoEm,
            String chaveId
    ) {
        private ValidarAtestacaoRequest(final ComprovanteAtestacaoAppEntrada comprovante) {
            this(
                    comprovante.plataforma(),
                    comprovante.provedor(),
                    comprovante.tipoComprovante(),
                    comprovante.identificadorDesafio(),
                    comprovante.desafioBase64(),
                    comprovante.conteudoComprovante(),
                    comprovante.geradoEm(),
                    comprovante.chaveId()
            );
        }
    }

    private record RespostaValidacaoAtestacao(
            String identificadorDesafio,
            StatusValidacaoAtestacaoApp statusValidacao,
            OperacaoAtestacaoApp operacao,
            PlataformaAtestacaoApp plataforma,
            ProvedorAtestacaoApp provedorEsperado,
            OffsetDateTime criadoEm,
            OffsetDateTime expiraEm,
            OffsetDateTime geradoEm,
            boolean validacaoOficialExecutada,
            String resumoValidacaoOficial,
            String appRecognitionVerdict,
            String appLicensingVerdict,
            List<String> deviceRecognitionVerdict,
            String chaveId
    ) {
    }

    private static final class NoOpResponseErrorHandler extends DefaultResponseErrorHandler {
        @Override
        public boolean hasError(@NonNull final ClientHttpResponse response) {
            return false;
        }
    }
}
