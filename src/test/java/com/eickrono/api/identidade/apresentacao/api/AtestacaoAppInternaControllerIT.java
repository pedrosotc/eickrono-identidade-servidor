package com.eickrono.api.identidade.apresentacao.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eickrono.api.identidade.AplicacaoApiIdentidade;
import com.eickrono.api.identidade.aplicacao.modelo.DesafioAtestacaoGerado;
import com.eickrono.api.identidade.aplicacao.modelo.ValidacaoAtestacaoAppConcluida;
import com.eickrono.api.identidade.aplicacao.modelo.ValidacaoLocalAtestacaoAppResultado;
import com.eickrono.api.identidade.aplicacao.modelo.ValidacaoOficialAtestacaoAppResultado;
import com.eickrono.api.identidade.aplicacao.modelo.StatusValidacaoAtestacaoApp;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAutenticacaoSessao;
import com.eickrono.api.identidade.dominio.modelo.OperacaoAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.PlataformaAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.ProvedorAtestacaoApp;
import com.eickrono.api.identidade.support.InfraestruturaTesteIdentidade;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Objects;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest(classes = AplicacaoApiIdentidade.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = InfraestruturaTesteIdentidade.Initializer.class)
class AtestacaoAppInternaControllerIT {

    private static final String SEGREDO_INTERNO = "local-internal-secret";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClienteAutenticacaoSessao clienteAutenticacaoSessao;

    @Test
    void deveGerarDesafioInternoComSegredoValido() throws Exception {
        when(clienteAutenticacaoSessao.gerarDesafioAtestacaoApp(
                eq(OperacaoAtestacaoApp.LOGIN),
                eq(PlataformaAtestacaoApp.ANDROID),
                eq("sub-teste"),
                eq(99L),
                eq(java.util.UUID.fromString("6cc70d55-3f39-4e2f-8f11-df45f0e3b911")),
                eq(java.util.UUID.fromString("b4db9c0d-7068-44ff-b54e-bfd0a2db470e")),
                eq("10.10.10.1"),
                eq("JUnit/MockMvc")
        )).thenReturn(desafio(PlataformaAtestacaoApp.ANDROID));
        mockMvc.perform(post("/identidade/atestacoes/interna/desafios")
                        .with(jwtInternoThimisu())
                        .header("X-Eickrono-Internal-Secret", SEGREDO_INTERNO)
                        .header("X-Eickrono-Client-Ip", "10.10.10.1")
                        .header("X-Eickrono-Client-User-Agent", "JUnit/MockMvc")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "operacao": "LOGIN",
                                  "plataforma": "ANDROID",
                                  "usuarioSub": "sub-teste",
                                  "pessoaIdPerfil": 99,
                                  "cadastroId": "6cc70d55-3f39-4e2f-8f11-df45f0e3b911",
                                  "registroDispositivoId": "b4db9c0d-7068-44ff-b54e-bfd0a2db470e"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.operacao").value("LOGIN"))
                .andExpect(jsonPath("$.plataforma").value("ANDROID"))
                .andExpect(jsonPath("$.provedorEsperado").value("GOOGLE_PLAY_INTEGRITY"))
                .andExpect(jsonPath("$.numeroProjetoNuvemAndroid").value("123456789"));

        verify(clienteAutenticacaoSessao).gerarDesafioAtestacaoApp(
                eq(OperacaoAtestacaoApp.LOGIN),
                eq(PlataformaAtestacaoApp.ANDROID),
                eq("sub-teste"),
                eq(99L),
                eq(java.util.UUID.fromString("6cc70d55-3f39-4e2f-8f11-df45f0e3b911")),
                eq(java.util.UUID.fromString("b4db9c0d-7068-44ff-b54e-bfd0a2db470e")),
                eq("10.10.10.1"),
                eq("JUnit/MockMvc")
        );
    }

    @Test
    void deveValidarComprovanteInternoEConsumirDesafio() throws Exception {
        when(clienteAutenticacaoSessao.gerarDesafioAtestacaoApp(
                eq(OperacaoAtestacaoApp.LOGIN),
                eq(PlataformaAtestacaoApp.IOS),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull()
        )).thenReturn(desafio(PlataformaAtestacaoApp.IOS));
        when(clienteAutenticacaoSessao.validarAtestacaoApp(any()))
                .thenReturn(validacao(PlataformaAtestacaoApp.IOS));
        JsonNode desafio = criarDesafio("IOS");

        mockMvc.perform(post("/identidade/atestacoes/interna/validacoes")
                        .with(jwtInternoThimisu())
                        .header("X-Eickrono-Internal-Secret", SEGREDO_INTERNO)
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "plataforma": "IOS",
                                  "provedor": "APPLE_APP_ATTEST",
                                  "tipoComprovante": "OBJETO_ATESTACAO",
                                  "identificadorDesafio": "%s",
                                  "desafioBase64": "%s",
                                  "conteudoComprovante": "objeto-atestacao-base64",
                                  "geradoEm": "2026-03-18T21:00:00Z",
                                  "chaveId": "key-id-ios"
                                }
                                """.formatted(
                                desafio.get("identificadorDesafio").asText(),
                                desafio.get("desafioBase64").asText())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusValidacao").value("VALIDADA_LOCALMENTE"))
                .andExpect(jsonPath("$.identificadorDesafio").value(desafio.get("identificadorDesafio").asText()));

        verify(clienteAutenticacaoSessao).validarAtestacaoApp(any());
    }

    @Test
    void deveRecusarSegredoInternoInvalido() throws Exception {
        mockMvc.perform(post("/identidade/atestacoes/interna/desafios")
                        .with(jwtInternoThimisu())
                        .header("X-Eickrono-Internal-Secret", "segredo-invalido")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "operacao": "LOGIN",
                                  "plataforma": "ANDROID"
                                }
                                """))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(clienteAutenticacaoSessao);
    }

    private JsonNode criarDesafio(final String plataforma) throws Exception {
        String corpo = mockMvc.perform(post("/identidade/atestacoes/interna/desafios")
                        .with(jwtInternoThimisu())
                        .header("X-Eickrono-Internal-Secret", SEGREDO_INTERNO)
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "operacao": "LOGIN",
                                  "plataforma": "%s"
                                }
                                """.formatted(plataforma)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(Objects.requireNonNull(corpo));
    }

    private static DesafioAtestacaoGerado desafio(final PlataformaAtestacaoApp plataforma) {
        return new DesafioAtestacaoGerado(
                "desafio-central",
                "nonce-central",
                OffsetDateTime.parse("2026-03-18T21:05:00Z"),
                OperacaoAtestacaoApp.LOGIN,
                plataforma,
                plataforma.getProvedorPadrao(),
                plataforma == PlataformaAtestacaoApp.ANDROID ? "123456789" : null
        );
    }

    private static ValidacaoAtestacaoAppConcluida validacao(final PlataformaAtestacaoApp plataforma) {
        return new ValidacaoAtestacaoAppConcluida(
                new ValidacaoLocalAtestacaoAppResultado(
                        "desafio-central",
                        OperacaoAtestacaoApp.LOGIN,
                        plataforma,
                        plataforma.getProvedorPadrao(),
                        OffsetDateTime.parse("2026-03-18T21:00:00Z"),
                        OffsetDateTime.parse("2026-03-18T21:05:00Z"),
                        OffsetDateTime.parse("2026-03-18T21:00:00Z"),
                        "key-id-teste"
                ),
                ValidacaoOficialAtestacaoAppResultado.naoExecutada("validacao oficial desabilitada no teste"),
                StatusValidacaoAtestacaoApp.VALIDADA_LOCALMENTE
        );
    }

    private RequestPostProcessor jwtInternoThimisu() {
        return jwt().jwt(jwt -> jwt
                .subject("service-account-thimisu-backend")
                .claim("azp", "thimisu-backend")
                .claim("preferred_username", "service-account-thimisu-backend"));
    }
}
