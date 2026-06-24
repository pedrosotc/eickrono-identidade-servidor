package com.eickrono.api.identidade.apresentacao.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eickrono.api.identidade.AplicacaoApiIdentidade;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import com.eickrono.api.identidade.aplicacao.servico.AutenticacaoSessaoInternaServico;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import com.eickrono.api.identidade.support.ClienteAdministracaoCadastroKeycloakStubConfiguration;
import com.eickrono.api.identidade.support.InfraestruturaTesteIdentidade;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest(classes = AplicacaoApiIdentidade.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(ClienteAdministracaoCadastroKeycloakStubConfiguration.class)
@ContextConfiguration(initializers = InfraestruturaTesteIdentidade.Initializer.class)
class VinculosSociaisControllerIT {

    private static final String ENDPOINT = "/identidade/vinculos-sociais";
    private static final String USUARIO_SUB = "sub-123";
    private static final String EMAIL_PRINCIPAL = "teste@eickrono.com";
    private static final String USUARIO_PUBLICO_PRODUTO = "teste";
    private static final UUID PESSOA_ID = gerarUuidDeterministico("identidade.pessoa:" + USUARIO_SUB);
    private static final UUID EMAIL_ID = gerarUuidDeterministico("identidade.email:" + EMAIL_PRINCIPAL);
    private static final UUID USUARIO_ID = gerarUuidDeterministico("autenticacao.usuario:" + USUARIO_SUB);
    private static final UUID VINCULO_PRODUTO_ID = UUID.fromString("00000000-0000-0000-0000-000000000126");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteAdministracaoCadastroKeycloakStubConfiguration keycloakStub;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockBean
    private AutenticacaoSessaoInternaServico autenticacaoSessaoInternaServico;

    @MockBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    public void limparEstado() {
        keycloakStub.limparIdentidadesFederadas();
        limparDadosCanonicosSociais();
        prepararContaProdutoAtual();
    }

    @Test
    void deveSincronizarListarERemoverVinculosSociais() throws Exception {
        when(autenticacaoSessaoInternaServico.autenticar(
                eq("teste@eickrono.com"),
                eq("SenhaForte@123")))
                .thenReturn(new SessaoInternaAutenticada(true, "Bearer", "token", "refresh", 300));
        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com")));

        mockMvc.perform(post(ENDPOINT + "/google/sincronizacao")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provedores[0].provedor").value("google"))
                .andExpect(jsonPath("$.provedores[0].vinculado").value(true))
                .andExpect(jsonPath("$.provedores[0].identificadorMascarado").value("g***1"));

        assertThat(formasSociaisAtivas())
                .extracting(FormaSocialPersistida::provedor, FormaSocialPersistida::identificador)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("GOOGLE", "google-sub-1"));

        mockMvc.perform(get(ENDPOINT)
                        .with(jwtEscopo("vinculos:ler")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provedores[0].provedor").value("google"))
                .andExpect(jsonPath("$.provedores[0].vinculado").value(true));

        mockMvc.perform(delete(ENDPOINT + "/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senhaConfirmacao": "SenhaForte@123"
                                }
                                """)
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provedores[0].provedor").value("google"))
                .andExpect(jsonPath("$.provedores[0].vinculado").value(false));

        assertThat(formasSociaisAtivas()).isEmpty();
    }

    @Test
    void deveExigirSenhaAtualParaRemoverVinculoSocial() throws Exception {
        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com")));

        mockMvc.perform(post(ENDPOINT + "/google/sincronizacao")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk());

        mockMvc.perform(delete(ENDPOINT + "/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senhaConfirmacao": "   "
                                }
                                """)
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("senha_confirmacao_obrigatoria"))
                .andExpect(jsonPath("$.detalhes.provedor").value("google"))
                .andExpect(jsonPath("$.detalhes.exigeReautenticacao").value(true));

        assertThat(formasSociaisAtivas()).hasSize(1);
    }

    @Test
    void devePermitirRemoverVinculoSecundarioSemSenhaQuandoAindaExistirOutraCredencialSocial() throws Exception {
        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(
                        new IdentidadeFederadaKeycloak(
                                ProvedorVinculoSocial.GOOGLE,
                                "google-sub-1",
                                "teste@gmail.com"),
                        new IdentidadeFederadaKeycloak(
                                ProvedorVinculoSocial.APPLE,
                                "apple-sub-1",
                                "usuario@icloud.test")));

        mockMvc.perform(post(ENDPOINT + "/google/sincronizacao")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk());

        mockMvc.perform(delete(ENDPOINT + "/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senhaConfirmacao": "   "
                                }
                                """)
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provedores[0].provedor").value("google"))
                .andExpect(jsonPath("$.provedores[0].vinculado").value(false));

        assertThat(formasSociaisAtivas())
                .extracting(FormaSocialPersistida::provedor)
                .containsExactly("APPLE");
    }

    @Test
    void deveRejeitarRemocaoQuandoSenhaAtualNaoConfere() throws Exception {
        when(autenticacaoSessaoInternaServico.autenticar(
                eq("teste@eickrono.com"),
                eq("SenhaErrada@123")))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais invalidas."));
        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com")));

        mockMvc.perform(post(ENDPOINT + "/google/sincronizacao")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk());

        mockMvc.perform(delete(ENDPOINT + "/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senhaConfirmacao": "SenhaErrada@123"
                                }
                                """)
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("senha_confirmacao_invalida"))
                .andExpect(jsonPath("$.detalhes.exigeReautenticacao").value(true));

        assertThat(formasSociaisAtivas()).hasSize(1);
    }

    @Test
    void deveNegarListagemSemEscopo() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .with(jwtSemEscopo()))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveVincularRedeSocialNativamenteSemHtml() throws Exception {
        when(autenticacaoSessaoInternaServico.autenticarSocial(
                eq("google"),
                eq("google-access-token")))
                .thenReturn(new SessaoInternaAutenticada(
                        true,
                        "Bearer",
                        "access-social-google",
                        "refresh-social-google",
                        300));
        when(jwtDecoder.decode("access-social-google"))
                .thenReturn(Jwt.withTokenValue("access-social-google")
                        .header("alg", "none")
                        .subject("sub-social-google")
                        .claim("email", "teste@gmail.com")
                        .build());
        keycloakStub.definirIdentidadesFederadas(
                "sub-social-google",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com")));

        mockMvc.perform(post(ENDPOINT + "/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tokenExterno": "google-access-token"
                                }
                                """)
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provedores[0].provedor").value("google"))
                .andExpect(jsonPath("$.provedores[0].vinculado").value(true))
                .andExpect(jsonPath("$.provedores[0].identificadorMascarado").value("g***1"));

        assertThat(formasSociaisAtivas())
                .extracting(FormaSocialPersistida::provedor, FormaSocialPersistida::identificador)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("GOOGLE", "google-sub-1"));
    }

    @Test
    void deveVincularRedeSocialConfirmadaPeloAliasDaContaUsadoPeloApp() throws Exception {
        mockMvc.perform(post("/api/conta/redes-sociais/apple")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "identificadorExterno": "apple-sub-1",
                                  "nomeUsuarioExterno": "pedroso_tc",
                                  "email": "pedroso_tc@hotmail.com",
                                  "nomeCompleto": "Pedro Teste",
                                  "urlAvatarExterno": "https://cdn.eickrono.test/apple.png",
                                  "avatarPreferido": true
                                }
                                """)
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provedores[1].provedor").value("apple"))
                .andExpect(jsonPath("$.provedores[1].vinculado").value(true))
                .andExpect(jsonPath("$.provedores[1].identificadorMascarado").value("a***1"))
                .andExpect(jsonPath("$.provedores[1].urlAvatarExterno")
                        .value("https://cdn.eickrono.test/apple.png"))
                .andExpect(jsonPath("$.provedores[1].avatarPrincipalNoProjeto").value(true));

        assertThat(formasSociaisAtivas())
                .extracting(FormaSocialPersistida::provedor, FormaSocialPersistida::identificador)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("APPLE", "apple-sub-1"));
    }

    @Test
    void deveAtualizarAvatarPreferidoSocialPorProjeto() throws Exception {
        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com",
                        "Pessoa Google",
                        "https://cdn.eickrono.test/google.png")));

        mockMvc.perform(post(ENDPOINT + "/google/sincronizacao")
                        .param("aplicacaoId", "eickrono-thimisu-app")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provedores[0].urlAvatarExterno")
                        .value("https://cdn.eickrono.test/google.png"));

        mockMvc.perform(put(ENDPOINT + "/avatar-preferido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "origem": "SOCIAL",
                                  "provedor": "google"
                                }
                                """)
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatarPreferidoOrigem").value("SOCIAL"))
                .andExpect(jsonPath("$.avatarPreferidoUrl").value("https://cdn.eickrono.test/google.png"))
                .andExpect(jsonPath("$.provedores[0].provedor").value("google"))
                .andExpect(jsonPath("$.provedores[0].avatarPrincipalNoProjeto").value(true))
                .andExpect(jsonPath("$.provedores[0].urlAvatarExterno")
                        .value("https://cdn.eickrono.test/google.png"));
    }

    @Test
    void deveSincronizarVinculoSocialSemFotoDisponivel() throws Exception {
        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com",
                        "Pessoa Google",
                        null)));

        mockMvc.perform(post(ENDPOINT + "/google/sincronizacao")
                        .param("aplicacaoId", "eickrono-thimisu-app")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provedores[0].provedor").value("google"))
                .andExpect(jsonPath("$.provedores[0].avatarPrincipalNoProjeto").value(false))
                .andExpect(jsonPath("$.provedores[0].statusAvatarSocial").value("FOTO_NAO_DISPONIVEL"))
                .andExpect(jsonPath("$.provedores[0].mensagemAvatarSocial")
                        .value("Esta conta esta vinculada, mas nao ha foto disponivel para usar no perfil neste momento."));

        assertThat(formasSociaisAtivas().stream()
                .map(FormaSocialPersistida::urlAvatarExterno)
                .toList())
                .containsExactly((String) null);
    }

    @Test
    void deveSincronizarVinculoSocialFacebookSemFotoDisponivel() throws Exception {
        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.FACEBOOK,
                        "facebook-sub-1",
                        "usuario.facebook.test",
                        "Pessoa Facebook",
                        "")));

        mockMvc.perform(post(ENDPOINT + "/facebook/sincronizacao")
                        .param("aplicacaoId", "eickrono-thimisu-app")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provedores[2].provedor").value("facebook"))
                .andExpect(jsonPath("$.provedores[2].vinculado").value(true))
                .andExpect(jsonPath("$.provedores[2].avatarPrincipalNoProjeto").value(false))
                .andExpect(jsonPath("$.provedores[2].statusAvatarSocial").value("FOTO_NAO_DISPONIVEL"));

        assertThat(formasSociaisAtivas().stream()
                .filter(forma -> "FACEBOOK".equals(forma.provedor()))
                .map(FormaSocialPersistida::urlAvatarExterno)
                .toList())
                .containsExactly((String) null);
    }

    @Test
    void deveInformarQuandoProvedorNaoSuportaFotoNoProjetoAtual() throws Exception {
        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.APPLE,
                        "apple-sub-1",
                        "usuario@icloud.test",
                        "Pessoa Apple",
                        null)));

        mockMvc.perform(post(ENDPOINT + "/apple/sincronizacao")
                        .param("aplicacaoId", "eickrono-thimisu-app")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provedores[1].provedor").value("apple"))
                .andExpect(jsonPath("$.provedores[1].vinculado").value(true))
                .andExpect(jsonPath("$.provedores[1].statusAvatarSocial")
                        .value("PROVEDOR_SEM_SUPORTE_DE_FOTO"))
                .andExpect(jsonPath("$.provedores[1].mensagemAvatarSocial")
                        .value("Esta conta esta vinculada, mas este provedor nao disponibiliza foto para uso no perfil neste aplicativo."));
    }

    @Test
    void deveRejeitarAvatarPreferidoSocialQuandoRedeNaoPossuiFoto() throws Exception {
        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com",
                        "Pessoa Google",
                        null)));

        mockMvc.perform(post(ENDPOINT + "/google/sincronizacao")
                        .param("aplicacaoId", "eickrono-thimisu-app")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk());

        mockMvc.perform(put(ENDPOINT + "/avatar-preferido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "origem": "SOCIAL",
                                  "provedor": "google"
                                }
                                """)
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("avatar_social_indisponivel"))
                .andExpect(jsonPath("$.detalhes.provedor").value("google"));
    }

    @Test
    void deveRejeitarAvatarPreferidoSocialFacebookQuandoRedeNaoPossuiFoto() throws Exception {
        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.FACEBOOK,
                        "facebook-sub-1",
                        "usuario.facebook.test",
                        "Pessoa Facebook",
                        null)));

        mockMvc.perform(post(ENDPOINT + "/facebook/sincronizacao")
                        .param("aplicacaoId", "eickrono-thimisu-app")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk());

        mockMvc.perform(put(ENDPOINT + "/avatar-preferido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "origem": "SOCIAL",
                                  "provedor": "facebook"
                                }
                                """)
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("avatar_social_indisponivel"))
                .andExpect(jsonPath("$.detalhes.provedor").value("facebook"));
    }

    @Test
    void deveLimparAvatarPreferidoQuandoProvedorPerderFotoNaSincronizacao() throws Exception {
        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com",
                        "Pessoa Google",
                        "https://cdn.eickrono.test/google.png")));

        mockMvc.perform(post(ENDPOINT + "/google/sincronizacao")
                        .param("aplicacaoId", "eickrono-thimisu-app")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk());

        mockMvc.perform(put(ENDPOINT + "/avatar-preferido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "origem": "SOCIAL",
                                  "provedor": "google"
                                }
                                """)
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatarPreferidoOrigem").value("SOCIAL"));

        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com",
                        "Pessoa Google",
                        "   ")));

        mockMvc.perform(post(ENDPOINT + "/google/sincronizacao")
                        .param("aplicacaoId", "eickrono-thimisu-app")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatarPreferidoOrigem").value("NENHUM"))
                .andExpect(jsonPath("$.provedores[0].avatarPrincipalNoProjeto").value(false))
                .andExpect(jsonPath("$.provedores[0].statusAvatarSocial")
                        .value("FOTO_REMOVIDA_APOS_SINCRONIZACAO"))
                .andExpect(jsonPath("$.provedores[0].mensagemAvatarSocial")
                        .value("A foto desta rede social nao esta mais disponivel. Por isso ela deixou de poder ser usada como foto de perfil."));

        assertThat(formasSociaisAtivas().stream()
                .map(FormaSocialPersistida::urlAvatarExterno)
                .toList())
                .containsExactly((String) null);
    }

    @Test
    void deveManterAvatarPreferidoQuandoOutroProvedorSemFotoForSincronizado() throws Exception {
        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(
                        new IdentidadeFederadaKeycloak(
                                ProvedorVinculoSocial.GOOGLE,
                                "google-sub-1",
                                "teste@gmail.com",
                                "Pessoa Google",
                                "https://cdn.eickrono.test/google.png"),
                        new IdentidadeFederadaKeycloak(
                                ProvedorVinculoSocial.FACEBOOK,
                                "facebook-sub-1",
                                "usuario.facebook.test",
                                "Pessoa Facebook",
                                "https://cdn.eickrono.test/facebook.png")));

        mockMvc.perform(post(ENDPOINT + "/google/sincronizacao")
                        .param("aplicacaoId", "eickrono-thimisu-app")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk());

        mockMvc.perform(put(ENDPOINT + "/avatar-preferido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "origem": "SOCIAL",
                                  "provedor": "google"
                                }
                                """)
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatarPreferidoOrigem").value("SOCIAL"))
                .andExpect(jsonPath("$.provedores[0].avatarPrincipalNoProjeto").value(true));

        keycloakStub.definirIdentidadesFederadas(
                "sub-123",
                List.of(
                        new IdentidadeFederadaKeycloak(
                                ProvedorVinculoSocial.GOOGLE,
                                "google-sub-1",
                                "teste@gmail.com",
                                "Pessoa Google",
                                "https://cdn.eickrono.test/google.png"),
                        new IdentidadeFederadaKeycloak(
                                ProvedorVinculoSocial.FACEBOOK,
                                "facebook-sub-1",
                                "usuario.facebook.test",
                                "Pessoa Facebook",
                                "   ")));

        mockMvc.perform(post(ENDPOINT + "/facebook/sincronizacao")
                        .param("aplicacaoId", "eickrono-thimisu-app")
                        .with(jwtEscopo("vinculos:escrever")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatarPreferidoOrigem").value("SOCIAL"))
                .andExpect(jsonPath("$.avatarPreferidoUrl").value("https://cdn.eickrono.test/google.png"))
                .andExpect(jsonPath("$.provedores[0].avatarPrincipalNoProjeto").value(true))
                .andExpect(jsonPath("$.provedores[2].avatarPrincipalNoProjeto").value(false))
                .andExpect(jsonPath("$.provedores[2].statusAvatarSocial")
                        .value("FOTO_REMOVIDA_APOS_SINCRONIZACAO"));
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor jwtEscopo(final String escopo) {
        return jwt().jwt(builder -> builder
                        .subject("sub-123")
                        .claim("email", "teste@eickrono.com")
                        .claim("name", "Pessoa Teste"))
                .authorities(new SimpleGrantedAuthority("SCOPE_" + Objects.requireNonNull(escopo)));
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor jwtSemEscopo() {
        return jwt().jwt(builder -> builder
                .subject("sub-123")
                .claim("email", "teste@eickrono.com")
                .claim("name", "Pessoa Teste"));
    }

    private void limparDadosCanonicosSociais() {
        jdbcTemplate.update("DELETE FROM auditoria.google_play_integrity_veredictos");
        jdbcTemplate.update("DELETE FROM auditoria.operacoes_atestadas");
        jdbcTemplate.update("DELETE FROM seguranca.apple_app_attest_chaves");
        jdbcTemplate.update("DELETE FROM seguranca.credenciais_atestacao_dispositivo");
        jdbcTemplate.update("DELETE FROM seguranca.atestacoes_app_desafios");
        jdbcTemplate.update("DELETE FROM dispositivos.eventos_offline_dispositivo");
        jdbcTemplate.update("DELETE FROM dispositivos.tokens_dispositivo");
        jdbcTemplate.update("DELETE FROM dispositivos.codigos_verificacao_dispositivo");
        jdbcTemplate.update("DELETE FROM dispositivos.dispositivos_confiaveis");
        jdbcTemplate.update("DELETE FROM dispositivos.registros_dispositivo");
        jdbcTemplate.update("DELETE FROM identidade.avatar_usuario");
        jdbcTemplate.update("DELETE FROM autenticacao.usuarios_formas_acesso");
        jdbcTemplate.update("DELETE FROM autenticacao.usuarios_clientes_ecossistema");
        jdbcTemplate.update("DELETE FROM autenticacao.usuarios");
        jdbcTemplate.update("DELETE FROM identidade.contatos_email");
        jdbcTemplate.update("DELETE FROM identidade.pessoas");
    }

    private void prepararContaProdutoAtual() {
        OffsetDateTime agora = OffsetDateTime.parse("2026-06-24T10:00:00Z");
        Long clienteEcossistemaId = buscarClienteEcossistemaId();
        jdbcTemplate.update("""
                INSERT INTO identidade.pessoas (
                    id,
                    nome_completo,
                    nome_exibicao,
                    tipo_pessoa,
                    status_identidade,
                    criado_em,
                    atualizado_em
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET nome_completo = EXCLUDED.nome_completo,
                    nome_exibicao = EXCLUDED.nome_exibicao,
                    status_identidade = EXCLUDED.status_identidade,
                    atualizado_em = EXCLUDED.atualizado_em
                """,
                PESSOA_ID,
                "Pessoa Teste",
                "Pessoa Teste",
                "FISICA",
                "ATIVA",
                agora,
                agora);
        jdbcTemplate.update("""
                INSERT INTO identidade.contatos_email (
                    id,
                    pessoa_id,
                    email_normalizado,
                    principal,
                    verificado_em,
                    criado_em,
                    atualizado_em
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (email_normalizado) DO UPDATE
                SET pessoa_id = EXCLUDED.pessoa_id,
                    principal = EXCLUDED.principal,
                    verificado_em = EXCLUDED.verificado_em,
                    atualizado_em = EXCLUDED.atualizado_em
                """,
                EMAIL_ID,
                PESSOA_ID,
                EMAIL_PRINCIPAL,
                true,
                agora,
                agora,
                agora);
        jdbcTemplate.update("""
                INSERT INTO autenticacao.usuarios (
                    id,
                    pessoa_id,
                    sub_remoto,
                    status_global,
                    credencial_local_habilitada,
                    ultimo_login_em,
                    criado_em,
                    atualizado_em
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (sub_remoto) DO UPDATE
                SET pessoa_id = EXCLUDED.pessoa_id,
                    status_global = EXCLUDED.status_global,
                    credencial_local_habilitada = EXCLUDED.credencial_local_habilitada,
                    atualizado_em = EXCLUDED.atualizado_em
                """,
                USUARIO_ID,
                PESSOA_ID,
                USUARIO_SUB,
                "ATIVO",
                true,
                agora,
                agora,
                agora);
        jdbcTemplate.update("""
                INSERT INTO autenticacao.usuarios_clientes_ecossistema (
                    id,
                    usuario_id,
                    cliente_ecossistema_id,
                    status_vinculo,
                    identificador_publico_cliente,
                    ultimo_acesso_em,
                    vinculado_em,
                    atualizado_em,
                    revogado_em,
                    motivo_revogacao
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (usuario_id, cliente_ecossistema_id) DO UPDATE
                SET status_vinculo = EXCLUDED.status_vinculo,
                    identificador_publico_cliente = EXCLUDED.identificador_publico_cliente,
                    ultimo_acesso_em = EXCLUDED.ultimo_acesso_em,
                    atualizado_em = EXCLUDED.atualizado_em,
                    revogado_em = NULL,
                    motivo_revogacao = NULL
                """,
                VINCULO_PRODUTO_ID,
                USUARIO_ID,
                clienteEcossistemaId,
                "ATIVO",
                USUARIO_PUBLICO_PRODUTO,
                agora,
                agora,
                agora,
                null,
                null);
    }

    private Long buscarClienteEcossistemaId() {
        return jdbcTemplate.queryForObject("""
                SELECT id
                FROM catalogo.clientes_ecossistema
                WHERE codigo = 'eickrono-thimisu-app'
                """, Long.class);
    }

    private List<FormaSocialPersistida> formasSociaisAtivas() {
        return jdbcTemplate.query("""
                        SELECT provedor, identificador_externo, url_avatar_externo
                        FROM autenticacao.usuarios_formas_acesso
                        WHERE tipo = 'SOCIAL'
                          AND desvinculado_em IS NULL
                        ORDER BY provedor
                        """,
                (rs, rowNum) -> new FormaSocialPersistida(
                        rs.getString("provedor"),
                        rs.getString("identificador_externo"),
                        rs.getString("url_avatar_externo")
                ));
    }

    private record FormaSocialPersistida(String provedor, String identificador, String urlAvatarExterno) {
    }

    private static UUID gerarUuidDeterministico(final String material) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            byte[] digest = messageDigest.digest(material.getBytes(StandardCharsets.UTF_8));
            String hex = HexFormat.of().formatHex(digest);
            return UUID.fromString(
                    hex.substring(0, 8) + "-"
                            + hex.substring(8, 12) + "-"
                            + hex.substring(12, 16) + "-"
                            + hex.substring(16, 20) + "-"
                            + hex.substring(20, 32)
            );
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Algoritmo MD5 não disponível para geração de UUID determinístico.", ex);
        }
    }
}
