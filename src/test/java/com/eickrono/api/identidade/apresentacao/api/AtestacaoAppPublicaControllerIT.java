package com.eickrono.api.identidade.apresentacao.api;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eickrono.api.identidade.AplicacaoApiIdentidade;
import com.eickrono.api.identidade.aplicacao.modelo.DesafioAtestacaoGerado;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAutenticacaoSessao;
import com.eickrono.api.identidade.dominio.modelo.OperacaoAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.PlataformaAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.ProvedorAtestacaoApp;
import com.eickrono.api.identidade.support.InfraestruturaTesteIdentidade;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = AplicacaoApiIdentidade.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = InfraestruturaTesteIdentidade.Initializer.class)
class AtestacaoAppPublicaControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClienteAutenticacaoSessao clienteAutenticacaoSessao;

    @Test
    void deveAceitarAplicacaoIdNoDesafioPublico() throws Exception {
        when(clienteAutenticacaoSessao.gerarDesafioAtestacaoApp(
                eq(OperacaoAtestacaoApp.LOGIN),
                eq(PlataformaAtestacaoApp.IOS),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("127.0.0.1"),
                eq("JUnit/MockMvc")
        )).thenReturn(new DesafioAtestacaoGerado(
                "desafio-central",
                "nonce-central",
                OffsetDateTime.parse("2026-03-18T21:05:00Z"),
                OperacaoAtestacaoApp.LOGIN,
                PlataformaAtestacaoApp.IOS,
                ProvedorAtestacaoApp.APPLE_APP_ATTEST,
                null
        ));

        mockMvc.perform(post("/api/publica/atestacoes/desafios")
                        .header("User-Agent", "JUnit/MockMvc")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "operacao": "LOGIN",
                                  "plataforma": "IOS"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.operacao").value("LOGIN"))
                .andExpect(jsonPath("$.plataforma").value("IOS"))
                .andExpect(jsonPath("$.provedorEsperado").value("APPLE_APP_ATTEST"));

        verify(clienteAutenticacaoSessao).gerarDesafioAtestacaoApp(
                eq(OperacaoAtestacaoApp.LOGIN),
                eq(PlataformaAtestacaoApp.IOS),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("127.0.0.1"),
                eq("JUnit/MockMvc")
        );
    }
}
