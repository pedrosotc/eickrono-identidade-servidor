package com.eickrono.api.identidade.infraestrutura.integracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.eickrono.api.identidade.aplicacao.excecao.AtestacaoAppInvalidaException;
import com.eickrono.api.identidade.aplicacao.modelo.ComprovanteAtestacaoAppEntrada;
import com.eickrono.api.identidade.aplicacao.modelo.DesafioAtestacaoGerado;
import com.eickrono.api.identidade.aplicacao.modelo.StatusValidacaoAtestacaoApp;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAutenticacaoSessao;
import com.eickrono.api.identidade.dominio.modelo.OperacaoAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.PlataformaAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.ProvedorAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.TipoComprovanteAtestacaoApp;
import com.eickrono.api.identidade.infraestrutura.configuracao.ConfiguradorRestTemplateBackchannelMtls;
import com.eickrono.api.identidade.infraestrutura.configuracao.IntegracaoInternaProperties;
import com.eickrono.api.identidade.infraestrutura.configuracao.PerfilDominioBackchannelProperties;
import com.eickrono.api.identidade.infraestrutura.configuracao.TlsMutuoProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

class ClienteAutenticacaoSessaoHttpAtestacaoTest {

    private static final String URL_AUTENTICACAO = "http://autenticacao-teste";

    private MockRestServiceServer servidorAutenticacao;
    private ClienteAutenticacaoSessao cliente;

    @BeforeEach
    void setUp() {
        PerfilDominioBackchannelProperties perfil = new PerfilDominioBackchannelProperties();
        perfil.setDisponibilidadeUrlBase(URL_AUTENTICACAO);
        perfil.getJwtInterno().setClientSecret("segredo-local-teste");
        IntegracaoInternaProperties integracao = new IntegracaoInternaProperties();
        integracao.setSegredo("segredo-interno-teste");
        ClienteTokenBackchannelPerfilKeycloak clienteToken = new ClienteTokenBackchannelPerfilKeycloak(
                new RestTemplateBuilder(),
                perfil
        );
        ReflectionTestUtils.setField(clienteToken, "tokenAtual", "token-interno-teste");
        ReflectionTestUtils.setField(clienteToken, "tokenExpiraEm", Instant.now().plusSeconds(300));

        cliente = new ClienteAutenticacaoSessaoHttp(
                new RestTemplateBuilder(),
                new ObjectMapper().findAndRegisterModules(),
                perfil,
                integracao,
                new ConfiguradorRestTemplateBackchannelMtls(
                        new TlsMutuoProperties(false, 0, null, null, null, null),
                        new DefaultResourceLoader()
                ),
                clienteToken
        );
        RestTemplate restTemplate = Objects.requireNonNull(
                (RestTemplate) ReflectionTestUtils.getField(cliente, "restTemplate")
        );
        servidorAutenticacao = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void deveCriarDesafioNoServicoCentralPreservandoOrigemDaChamada() {
        servidorAutenticacao.expect(requestTo(URL_AUTENTICACAO + "/api/publica/atestacoes/desafios"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Forwarded-For", "203.0.113.7"))
                .andExpect(header(HttpHeaders.USER_AGENT, "Thimisu/1.0"))
                .andExpect(header("X-Eickrono-Internal-Secret", "segredo-interno-teste"))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token-interno-teste"))
                .andExpect(content().json("""
                        {
                          "operacao": "LOGIN",
                          "plataforma": "IOS",
                          "usuarioSub": "usuario-teste",
                          "pessoaIdPerfil": 42
                        }
                        """, false))
                .andRespond(withStatus(org.springframework.http.HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {
                                  "identificadorDesafio": "desafio-central",
                                  "desafioBase64": "nonce-central",
                                  "expiraEm": "2026-03-18T21:05:00Z",
                                  "operacao": "LOGIN",
                                  "plataforma": "IOS",
                                  "provedorEsperado": "APPLE_APP_ATTEST"
                                }
                                """));

        DesafioAtestacaoGerado desafio = cliente.gerarDesafioAtestacaoApp(
                OperacaoAtestacaoApp.LOGIN,
                PlataformaAtestacaoApp.IOS,
                "usuario-teste",
                42L,
                null,
                null,
                "203.0.113.7",
                "Thimisu/1.0"
        );

        assertThat(desafio.identificadorDesafio()).isEqualTo("desafio-central");
        assertThat(desafio.provedorEsperado()).isEqualTo(ProvedorAtestacaoApp.APPLE_APP_ATTEST);
        servidorAutenticacao.verify();
    }

    @Test
    void deveConverterRespostaCentralDeValidacaoParaContratoLocal() {
        servidorAutenticacao.expect(requestTo(URL_AUTENTICACAO + "/api/publica/atestacoes/validacoes"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("""
                        {
                          "plataforma": "ANDROID",
                          "provedor": "GOOGLE_PLAY_INTEGRITY",
                          "tipoComprovante": "TOKEN_INTEGRIDADE",
                          "identificadorDesafio": "desafio-central",
                          "desafioBase64": "nonce-central",
                          "conteudoComprovante": "token-integridade"
                        }
                        """, false))
                .andRespond(withSuccess("""
                        {
                          "identificadorDesafio": "desafio-central",
                          "statusValidacao": "VALIDADA_OFICIALMENTE",
                          "operacao": "LOGIN",
                          "plataforma": "ANDROID",
                          "provedorEsperado": "GOOGLE_PLAY_INTEGRITY",
                          "criadoEm": "2026-03-18T21:00:00Z",
                          "expiraEm": "2026-03-18T21:05:00Z",
                          "geradoEm": "2026-03-18T21:00:30Z",
                          "validacaoOficialExecutada": true,
                          "resumoValidacaoOficial": "validada",
                          "appRecognitionVerdict": "PLAY_RECOGNIZED",
                          "appLicensingVerdict": "LICENSED",
                          "deviceRecognitionVerdict": ["MEETS_DEVICE_INTEGRITY"],
                          "chaveId": null
                        }
                        """, MediaType.APPLICATION_JSON));

        var resultado = cliente.validarAtestacaoApp(new ComprovanteAtestacaoAppEntrada(
                PlataformaAtestacaoApp.ANDROID,
                ProvedorAtestacaoApp.GOOGLE_PLAY_INTEGRITY,
                TipoComprovanteAtestacaoApp.TOKEN_INTEGRIDADE,
                "desafio-central",
                "nonce-central",
                "token-integridade",
                OffsetDateTime.parse("2026-03-18T21:00:30Z"),
                null
        ));

        assertThat(resultado.statusValidacao()).isEqualTo(StatusValidacaoAtestacaoApp.VALIDADA_OFICIALMENTE);
        assertThat(resultado.validacaoLocal().identificadorDesafio()).isEqualTo("desafio-central");
        assertThat(resultado.validacaoOficial().deviceRecognitionVerdict())
                .containsExactly("MEETS_DEVICE_INTEGRITY");
        servidorAutenticacao.verify();
    }

    @Test
    void devePreservarCodigoEDescricaoDeErroDeAtestacaoCentral() {
        servidorAutenticacao.expect(requestTo(URL_AUTENTICACAO + "/api/publica/atestacoes/validacoes"))
                .andRespond(withStatus(org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {"codigo":"desafio_expirado","mensagem":"O desafio expirou."}
                                """));

        assertThatThrownBy(() -> cliente.validarAtestacaoApp(new ComprovanteAtestacaoAppEntrada(
                PlataformaAtestacaoApp.IOS,
                ProvedorAtestacaoApp.APPLE_APP_ATTEST,
                TipoComprovanteAtestacaoApp.OBJETO_ATESTACAO,
                "desafio-expirado",
                "nonce",
                "comprovante",
                OffsetDateTime.parse("2026-03-18T21:00:30Z"),
                null
        )))
                .isInstanceOfSatisfying(AtestacaoAppInvalidaException.class, exception -> {
                    assertThat(exception.getCodigo()).isEqualTo("desafio_expirado");
                    assertThat(exception).hasMessage("O desafio expirou.");
                });
        servidorAutenticacao.verify();
    }
}
