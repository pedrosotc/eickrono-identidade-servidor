package com.eickrono.api.identidade.apresentacao.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eickrono.api.identidade.AplicacaoApiIdentidade;
import com.eickrono.api.identidade.aplicacao.servico.ProvisionamentoIdentidadeService;
import com.eickrono.api.identidade.support.InfraestruturaTesteIdentidade;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest(classes = AplicacaoApiIdentidade.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = InfraestruturaTesteIdentidade.Initializer.class)
class PessoasInternaControllerIT {

    private static final String SEGREDO_INTERNO = "local-internal-secret";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProvisionamentoIdentidadeService provisionamentoIdentidadeService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    /** Confirma a associação de cadastro ao ID central e o e-mail recebido. */
    @Test
    void deveConfirmarPessoaDeCadastroPendentePorChamadaInterna() throws Exception {
        provisionamentoIdentidadeService.provisionarCadastroPendente(
                "sub-pessoa-interna-001",
                "pendente@eickrono.com",
                "Pessoa Pendente",
                OffsetDateTime.parse("2026-05-03T03:00:00Z")
        );

        var resposta = mockMvc.perform(post("/identidade/pessoas/interna/confirmacoes-email")
                        .with(jwtInternoAutenticacao())
                        .header("X-Eickrono-Internal-Secret", SEGREDO_INTERNO)
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "sub": "sub-pessoa-interna-001",
                                  "email": "confirmado@eickrono.com",
                                  "nomeCompleto": "Pessoa Confirmada",
                                  "confirmadoEm": "2026-05-03T03:10:00Z"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sub").value("sub-pessoa-interna-001"))
                .andExpect(jsonPath("$.emailPrincipal").value("confirmado@eickrono.com"))
                .andReturn();

        Long pessoaIdCentral = jdbcTemplate.queryForObject("""
                SELECT p.pessoa_id_central
                FROM autenticacao.usuarios u
                JOIN identidade.pessoas p ON p.id = u.pessoa_id
                WHERE u.sub_remoto = ?
                """, Long.class, "sub-pessoa-interna-001");
        assertThat(objectMapper.readTree(resposta.getResponse().getContentAsString())
                .path("pessoaId").asLong()).isEqualTo(pessoaIdCentral);

        assertThat(emailPrincipalPorSub("sub-pessoa-interna-001"))
                .isEqualTo("confirmado@eickrono.com");
    }

    @Test
    void deveRecusarConfirmacaoInternaComSegredoInvalido() throws Exception {
        mockMvc.perform(post("/identidade/pessoas/interna/confirmacoes-email")
                        .with(jwtInternoAutenticacao())
                        .header("X-Eickrono-Internal-Secret", "segredo-invalido")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "sub": "sub-pessoa-interna-002",
                                  "email": "confirmado@eickrono.com",
                                  "nomeCompleto": "Pessoa Confirmada",
                                  "confirmadoEm": "2026-05-03T03:10:00Z"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    /** Garante que Pagamentos recebe apenas o ID central da pessoa ativa. */
    @Test
    void deveResolverSomenteIdCentralParaClientePagamento() throws Exception {
        String sub = "sub-pagamento-identidade-001";
        provisionamentoIdentidadeService.provisionarCadastroPendente(
                sub,
                "pagador@eickrono.com",
                "Pagador de Teste",
                OffsetDateTime.parse("2026-12-07T03:00:00Z")
        );
        mockMvc.perform(post("/identidade/pessoas/interna/confirmacoes-email")
                        .with(jwtInternoAutenticacao())
                        .header("X-Eickrono-Internal-Secret", SEGREDO_INTERNO)
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "sub": "sub-pagamento-identidade-001",
                                  "email": "pagador@eickrono.com",
                                  "nomeCompleto": "Pagador de Teste",
                                  "confirmadoEm": "2026-12-07T03:10:00Z"
                                }
                                """))
                .andExpect(status().isOk());

        Long pessoaIdCentral = jdbcTemplate.queryForObject("""
                SELECT p.pessoa_id_central
                FROM autenticacao.usuarios u
                JOIN identidade.pessoas p ON p.id = u.pessoa_id
                WHERE u.sub_remoto = ?
                """, Long.class, sub);

        mockMvc.perform(post("/identidade/pessoas/interna/resolver-id-central")
                        .with(jwtInternoPagamento())
                        .header("X-Eickrono-Internal-Secret", SEGREDO_INTERNO)
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"sub":"sub-pagamento-identidade-001"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pessoaIdCentral").value(pessoaIdCentral))
                .andExpect(jsonPath("$.emailPrincipal").doesNotExist());
    }

    /** Impede que outros serviços internos consultem o vínculo canônico de Pagamentos. */
    @Test
    void deveRecusarOutroClienteInternoNaResolucaoDoIdCentral() throws Exception {
        mockMvc.perform(post("/identidade/pessoas/interna/resolver-id-central")
                        .with(jwtInternoAutenticacao())
                        .header("X-Eickrono-Internal-Secret", SEGREDO_INTERNO)
                        .contentType(APPLICATION_JSON)
                        .content("{\"sub\":\"sub-validado\"}"))
                .andExpect(status().isForbidden());
    }

    private RequestPostProcessor jwtInternoAutenticacao() {
        return jwt().jwt(jwt -> jwt
                .subject("service-account-eickrono-autenticacao-interno")
                .claim("azp", "eickrono-autenticacao-interno")
                .claim("preferred_username", "service-account-eickrono-autenticacao-interno"));
    }

    /** Cria o JWT de teste exclusivo do serviço de Pagamentos. */
    private RequestPostProcessor jwtInternoPagamento() {
        return jwt().jwt(jwt -> jwt
                .subject("service-account-eickrono-pagamento-servidor")
                .claim("azp", "eickrono-pagamento-servidor")
                .claim("preferred_username", "service-account-eickrono-pagamento-servidor"));
    }

    private String emailPrincipalPorSub(final String sub) {
        return jdbcTemplate.queryForObject("""
                        SELECT ce.email_normalizado
                        FROM autenticacao.usuarios u
                        JOIN identidade.contatos_email ce
                          ON ce.pessoa_id = u.pessoa_id
                         AND ce.principal IS TRUE
                        WHERE u.sub_remoto = ?
                        LIMIT 1
                        """,
                String.class,
                sub);
    }
}
