package com.eickrono.api.identidade.apresentacao.api;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.web.server.ResponseStatusException;

import com.eickrono.api.identidade.AplicacaoApiIdentidade;
import com.eickrono.api.identidade.aplicacao.modelo.AvatarCadastroConfirmado;
import com.eickrono.api.identidade.aplicacao.modelo.CadastroInternoRealizado;
import com.eickrono.api.identidade.aplicacao.modelo.ConfirmacaoEmailCadastroPublicoRealizada;
import com.eickrono.api.identidade.aplicacao.modelo.ContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.modelo.ConviteOrganizacionalValidado;
import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialNativaValidada;
import com.eickrono.api.identidade.aplicacao.modelo.DispositivoSessaoRegistrado;
import com.eickrono.api.identidade.aplicacao.modelo.PerfilSistemaProjetoPorEmailResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.PreferenciaAvatarProjeto;
import com.eickrono.api.identidade.aplicacao.modelo.ProjetoFluxoPublicoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.RecuperacaoSenhaIniciada;
import com.eickrono.api.identidade.aplicacao.modelo.StatusCadastroPublico;
import com.eickrono.api.identidade.aplicacao.modelo.VinculoSocialConfirmadoCadastro;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConsultarFormasAcessoUsuarioPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConsultarPreferenciaAvatarProjetoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.entrada.LocalizarPerfilSistemaProjetoPorEmailPortaEntrada;
import com.eickrono.api.identidade.aplicacao.servico.AutenticacaoSessaoInternaServico;
import com.eickrono.api.identidade.aplicacao.servico.AvaliacaoSegurancaAplicativoService;
import com.eickrono.api.identidade.aplicacao.servico.CadastroContaInternaServico;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAutenticacaoSessao;
import com.eickrono.api.identidade.aplicacao.servico.ClienteContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.servico.ConviteOrganizacionalService;
import com.eickrono.api.identidade.aplicacao.servico.RecuperacaoSenhaService;
import com.eickrono.api.identidade.aplicacao.servico.RegistroDispositivoLoginSilenciosoService;
import com.eickrono.api.identidade.aplicacao.servico.ResolvedorProjetoFluxoPublicoJdbc;
import com.eickrono.api.identidade.aplicacao.servico.ValidadorCredencialSocialNativa;
import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.CanalValidacaoTelefoneCadastro;
import com.eickrono.api.identidade.dominio.modelo.ContextoSolicitacaoFluxoPublico;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import com.eickrono.api.identidade.dominio.modelo.TipoPessoaCadastro;
import com.eickrono.api.identidade.support.InfraestruturaTesteIdentidade;

@SpringBootTest(classes = AplicacaoApiIdentidade.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = InfraestruturaTesteIdentidade.Initializer.class)
class FluxoPublicoControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CadastroContaInternaServico cadastroContaInternaServico;

    @MockBean
    private ClienteAutenticacaoSessao clienteAutenticacaoSessao;

    @MockBean
    private AvaliacaoSegurancaAplicativoService avaliacaoSegurancaAplicativoService;

    @MockBean
    private AutenticacaoSessaoInternaServico autenticacaoSessaoInternaServico;

    @MockBean
    private ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema;

    @MockBean
    private RecuperacaoSenhaService recuperacaoSenhaService;

    @MockBean
    private RegistroDispositivoLoginSilenciosoService registroDispositivoLoginSilenciosoService;

    @MockBean
    private ConviteOrganizacionalService conviteOrganizacionalService;

    @MockBean
    private ResolvedorProjetoFluxoPublicoJdbc resolvedorProjetoFluxoPublico;

    @MockBean
    private LocalizarPerfilSistemaProjetoPorEmailPortaEntrada localizadorPerfilSistemaProjetoPorEmail;

    @MockBean
    private ConsultarFormasAcessoUsuarioPortaEntrada consultarFormasAcessoUsuario;

    @MockBean
    private ValidadorCredencialSocialNativa validadorCredencialSocialNativa;

    @MockBean
    private ConsultarPreferenciaAvatarProjetoPortaEntrada consultarPreferenciaAvatarProjeto;

    @BeforeEach
    void setUp() {
        when(clienteAutenticacaoSessao.validarAtestacaoApp(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new com.eickrono.api.identidade.aplicacao.modelo.ValidacaoAtestacaoAppConcluida(
                        null,
                        com.eickrono.api.identidade.aplicacao.modelo.ValidacaoOficialAtestacaoAppResultado.naoExecutada(
                                "validacao oficial nao executada no teste"
                        ),
                        com.eickrono.api.identidade.aplicacao.modelo.StatusValidacaoAtestacaoApp.VALIDADA_LOCALMENTE
                ));
        org.mockito.Mockito.doAnswer(invocacao -> new com.eickrono.api.identidade.aplicacao.modelo
                        .AvaliacaoSegurancaAplicativoRealizada(false, true, 0, java.util.List.of()))
                .when(avaliacaoSegurancaAplicativoService)
                .avaliar(org.mockito.ArgumentMatchers.any());
        when(registroDispositivoLoginSilenciosoService.registrar(
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(new DispositivoSessaoRegistrado(
                        "device-token-teste",
                        OffsetDateTime.parse("2026-03-27T20:00:00Z")
                ));
        when(resolvedorProjetoFluxoPublico.resolverAtivo("eickrono-thimisu-app"))
                .thenReturn(new ProjetoFluxoPublicoResolvido(
                        7L,
                        "eickrono-thimisu-app",
                        "Thimisu",
                        "app",
                        "Thimisu",
                        "ios",
                        false
                ));
        when(localizadorPerfilSistemaProjetoPorEmail.localizar(any(), anyString()))
                .thenReturn(Optional.empty());
        when(consultarFormasAcessoUsuario.localizarSubPorFormaSocial(anyString(), anyString()))
                .thenReturn(Optional.empty());
        when(validadorCredencialSocialNativa.validar(eq("google"), anyString(), any()))
                .thenReturn(new CredencialSocialNativaValidada(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-user-123",
                        "google@eickrono.com",
                        "google",
                        "Pessoa Google",
                        "https://img/google.png"
                ));
        when(validadorCredencialSocialNativa.validar(eq("apple"), anyString(), any()))
                .thenReturn(new CredencialSocialNativaValidada(
                        ProvedorVinculoSocial.APPLE,
                        "apple-user-123",
                        "estudiantemeduba@gmail.com",
                        "estudiantemeduba",
                        "Estudiante Meduba",
                        null
                ));
        when(consultarPreferenciaAvatarProjeto.consultar(anyString(), any()))
                .thenReturn(PreferenciaAvatarProjeto.vazia());
    }

    @Test
    void deveConsultarDisponibilidadePublicaDoUsuario() throws Exception {
        setUp();
        when(cadastroContaInternaServico.identificadorPublicoSistemaDisponivelPublico(
                "ana.souza",
                "eickrono-thimisu-app"
        ))
                .thenReturn(false);

        mockMvc.perform(get("/api/publica/cadastros/usuarios/disponibilidade")
                        .param("usuario", " Ana.Souza ")
                        .param("aplicacaoId", " Eickrono-Thimisu-App "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario").value("ana.souza"))
                .andExpect(jsonPath("$.disponivel").value(false));

        verify(cadastroContaInternaServico).identificadorPublicoSistemaDisponivelPublico(
                "ana.souza",
                "eickrono-thimisu-app"
        );
    }

    @Test
    void deveCancelarCadastroPendentePublico() throws Exception {
        mockMvc.perform(delete("/api/publica/cadastros/{cadastroId}",
                        "11111111-1111-1111-1111-111111111111"))
                .andExpect(status().isNoContent());

        verify(cadastroContaInternaServico).cancelarCadastroPendentePublico(
                java.util.UUID.fromString("11111111-1111-1111-1111-111111111111"));
    }

    @Test
    void deveMapearContaNaoLiberadaQuandoKeycloakRetornaContaDesabilitada() throws Exception {
        UUID cadastroId = UUID.fromString("22222222-2222-2222-2222-222222222222");
        when(autenticacaoSessaoInternaServico.autenticar("b@b.com", "SenhaForte123"))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account disabled"));
        when(cadastroContaInternaServico.buscarCadastroPendenteEmailPublico("b@b.com"))
                .thenReturn(Optional.of(cadastroId));

        mockMvc.perform(post("/api/publica/sessoes")
                        .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "login": "b@b.com",
                                  "senha": "SenhaForte123",
                                  "dispositivo": {
                                    "plataforma": "IOS",
                                    "identificadorInstalacao": "instalacao-teste",
                                    "modelo": "simulador",
                                    "sistemaOperacional": "ios",
                                    "versaoSistema": "18",
                                    "versaoApp": "1.0.0"
                                  },
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("conta_nao_liberada"))
                .andExpect(jsonPath("$.detalhes.cadastroId").value(cadastroId.toString()));
    }

    @Test
    void deveMapearCredenciaisInvalidasQuandoKeycloakRetornaSenhaInvalida() throws Exception {
        when(autenticacaoSessaoInternaServico.autenticar("a@a.com", "SenhaErrada123"))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid user credentials"));

        mockMvc.perform(post("/api/publica/sessoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "login": "a@a.com",
                                  "senha": "SenhaErrada123",
                                  "dispositivo": {
                                    "plataforma": "IOS",
                                    "identificadorInstalacao": "instalacao-teste",
                                    "modelo": "simulador",
                                    "sistemaOperacional": "ios",
                                    "versaoSistema": "18",
                                    "versaoApp": "1.0.0"
                                  },
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("credenciais_invalidas"));
    }

    @Test
    void deveMapearFalhaDeAutenticacaoSocialSemUsarCredenciaisInvalidas() throws Exception {
        when(validadorCredencialSocialNativa.validar("google", "google-access-token", null))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token social rejeitado"));

        mockMvc.perform(post("/api/publica/sessoes/sociais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "provedor": "google",
                                  "tokenExterno": "google-access-token",
                                  "dispositivo": {
                                    "plataforma": "IOS",
                                    "identificadorInstalacao": "instalacao-social",
                                    "modelo": "simulador",
                                    "sistemaOperacional": "ios",
                                    "versaoSistema": "18",
                                    "versaoApp": "1.0.0"
                                  },
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("autenticacao_social_invalida"))
                .andExpect(jsonPath("$.mensagem")
                        .value("Não foi possível concluir a autenticação com a rede social informada."));
    }

    @Test
    void deveClassificarConflitoSocialComoEntrarEVincularQuandoEmailJaPossuiContaNoProjeto() throws Exception {
        when(localizadorPerfilSistemaProjetoPorEmail.localizar(7L, "estudiantemeduba@gmail.com"))
                .thenReturn(Optional.of(new PerfilSistemaProjetoPorEmailResolvido(
                        UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
                        "estudiantemeduba@gmail.com",
                        "pedroso_tc"
                )));

        mockMvc.perform(post("/api/publica/sessoes/sociais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "provedor": "apple",
                                  "tokenExterno": "apple-id-token",
                                  "nomeUsuarioExterno": "estudiantemeduba",
                                  "nomeCompleto": "Estudiante Meduba",
                                  "urlAvatarExterno": "https://img/apple.png",
                                  "dispositivo": {
                                    "plataforma": "IOS",
                                    "identificadorInstalacao": "instalacao-social",
                                    "modelo": "simulador",
                                    "sistemaOperacional": "ios",
                                    "versaoSistema": "18",
                                    "versaoApp": "1.0.0"
                                  },
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("social_sem_conta_local"))
                .andExpect(jsonPath("$.detalhes.acaoSugerida").value("ENTRAR_E_VINCULAR"))
                .andExpect(jsonPath("$.detalhes.loginSugerido").value("pedroso_tc"))
                .andExpect(jsonPath("$.detalhes.emailContaExistente").value("estudiantemeduba@gmail.com"));
        verify(validadorCredencialSocialNativa).validar(
                "apple",
                "apple-id-token",
                "ZGVzYWZpbw==");
        verify(autenticacaoSessaoInternaServico, never()).autenticarSocial(anyString(), anyString());
    }

    @Test
    void deveClassificarSocialSemContaLocalComoAbrirCadastroSemCriarSessaoKeycloak() throws Exception {
        mockMvc.perform(post("/api/publica/sessoes/sociais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "provedor": "apple",
                                  "tokenExterno": "apple-id-token",
                                  "dispositivo": {
                                    "plataforma": "IOS",
                                    "identificadorInstalacao": "instalacao-social",
                                    "modelo": "simulador",
                                    "sistemaOperacional": "ios",
                                    "versaoSistema": "18",
                                    "versaoApp": "1.0.0"
                                  },
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("social_sem_conta_local"))
                .andExpect(jsonPath("$.detalhes.acaoSugerida").value("ABRIR_CADASTRO"));
        verify(autenticacaoSessaoInternaServico, never()).autenticarSocial(anyString(), anyString());
    }

    @Test
    void deveEmitirSessaoSocialQuandoIdentidadeJaEstaVinculadaLocalmente() throws Exception {
        when(consultarFormasAcessoUsuario.localizarSubPorFormaSocial(
                "APPLE",
                "apple-user-123"
        )).thenReturn(Optional.of("sub-estudiante"));
        when(clienteContextoPessoaPerfilSistema.buscarPorSub("sub-estudiante"))
                .thenReturn(Optional.of(new ContextoPessoaPerfilSistema(
                        10L,
                        "sub-estudiante",
                        "estudiantemeduba@gmail.com",
                        "Estudiante Meduba",
                        "estudiantemeduba",
                        "perfil-estudiante",
                        "LIBERADO"
                )));
        when(consultarPreferenciaAvatarProjeto.consultar("sub-estudiante", 7L))
                .thenReturn(new PreferenciaAvatarProjeto(
                        "SOCIAL",
                        "https://cdn.eickrono.test/apple-avatar.png",
                        "avatar-social-v1",
                        OffsetDateTime.parse("2026-05-20T15:00:00Z"),
                        "APPLE"
                ));
        when(autenticacaoSessaoInternaServico.autenticarSocial("apple", "apple-id-token"))
                .thenReturn(new com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada(
                        true,
                        "Bearer",
                        "access-token-social",
                        "refresh-token-social",
                        3600
                ));

        mockMvc.perform(post("/api/publica/sessoes/sociais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "provedor": "apple",
                                  "tokenExterno": "apple-id-token",
                                  "nomeUsuarioExterno": "estudiantemeduba",
                                  "nomeCompleto": "Estudiante Meduba",
                                  "dispositivo": {
                                    "plataforma": "IOS",
                                    "identificadorInstalacao": "instalacao-social",
                                    "modelo": "simulador",
                                    "sistemaOperacional": "ios",
                                    "versaoSistema": "18",
                                    "versaoApp": "1.0.0"
                                  },
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado").value(true))
                .andExpect(jsonPath("$.accessToken").value("access-token-social"))
                .andExpect(jsonPath("$.statusUsuario").value("LIBERADO"))
                .andExpect(jsonPath("$.emailPrincipal").value("estudiantemeduba@gmail.com"))
                .andExpect(jsonPath("$.usuario").value("estudiantemeduba"))
                .andExpect(jsonPath("$.avatarPreferidoUrl").value("https://cdn.eickrono.test/apple-avatar.png"))
                .andExpect(jsonPath("$.avatarPreferidoOrigem").value("APPLE"))
                .andExpect(jsonPath("$.avatarPreferidoVersao").value("avatar-social-v1"))
                .andExpect(jsonPath("$.avatarPreferidoAtualizadoEm").value("2026-05-20T15:00:00Z"));
    }

    @Test
    void deveOferecerRegularizacaoComNovaSenhaQuandoContaPendenteDoProjetoAtualTiverSenhaInvalida() throws Exception {
        CadastroConta cadastro = new CadastroConta(
                UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff"),
                "sub-ana",
                TipoPessoaCadastro.FISICA,
                "Ana Souza",
                null,
                "ana.souza",
                null,
                null,
                null,
                "ana@eickrono.com",
                "+5511999999999",
                CanalValidacaoTelefoneCadastro.SMS,
                "hash",
                OffsetDateTime.parse("2026-03-25T18:00:00Z"),
                OffsetDateTime.parse("2026-03-26T03:00:00Z"),
                "thimisu-backend",
                "127.0.0.1",
                "JUnit",
                OffsetDateTime.parse("2026-03-25T18:00:00Z"),
                OffsetDateTime.parse("2026-03-25T18:00:00Z")
        );
        cadastro.registrarProjetoFluxoPublico(7L, true, OffsetDateTime.parse("2026-03-25T18:00:00Z"));
        when(autenticacaoSessaoInternaServico.autenticar("ana@eickrono.com", "SenhaErrada123"))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid user credentials"));
        when(cadastroContaInternaServico.buscarCadastroPendenteEmailPublicoPorProjeto(
                "eickrono-thimisu-app",
                "ana@eickrono.com"
        )).thenReturn(Optional.of(cadastro));

        mockMvc.perform(post("/api/publica/sessoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "login": "ana@eickrono.com",
                                  "senha": "SenhaErrada123",
                                  "dispositivo": {
                                    "plataforma": "IOS",
                                    "identificadorInstalacao": "instalacao-teste",
                                    "modelo": "simulador",
                                    "sistemaOperacional": "ios",
                                    "versaoSistema": "18",
                                    "versaoApp": "1.0.0"
                                  },
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("conta_pendente_redefinir_senha"))
                .andExpect(jsonPath("$.detalhes.cadastroId").value(cadastro.getCadastroId().toString()))
                .andExpect(jsonPath("$.detalhes.email").value("ana@eickrono.com"))
                .andExpect(jsonPath("$.detalhes.requerNovaSenha").value(true));
    }

    @Test
    void deveAceitarLoginPublicoComUsuarioEAutenticarNoKeycloakComEmailCanonico() throws Exception {
        when(clienteContextoPessoaPerfilSistema.buscarPorIdentificadorPublicoSistema("ana.souza"))
                .thenReturn(Optional.of(new ContextoPessoaPerfilSistema(
                        10L,
                        "sub-ana-souza",
                        "ana@eickrono.com",
                        "Ana Souza",
                        "ana.souza",
                        "usuario-id-ana",
                        "LIBERADO"
                )));
        when(autenticacaoSessaoInternaServico.autenticar("ana@eickrono.com", "SenhaForte123"))
                .thenReturn(new com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada(
                        true,
                        "Bearer",
                        "access-token",
                        "refresh-token",
                        3600
                ));
        when(consultarPreferenciaAvatarProjeto.consultar("sub-ana-souza", 7L))
                .thenReturn(new PreferenciaAvatarProjeto(
                        "URL_EXTERNA",
                        "https://cdn.eickrono.test/thimisu-avatar.png",
                        "avatar-upload-v2",
                        OffsetDateTime.parse("2026-05-20T16:00:00Z"),
                        null
                ));

        mockMvc.perform(post("/api/publica/sessoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "login": " Ana.Souza ",
                                  "senha": "SenhaForte123",
                                  "dispositivo": {
                                    "plataforma": "IOS",
                                    "identificadorInstalacao": "instalacao-teste",
                                    "modelo": "simulador",
                                    "sistemaOperacional": "ios",
                                    "versaoSistema": "18",
                                    "versaoApp": "1.0.0"
                                  },
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado").value(true))
                .andExpect(jsonPath("$.statusUsuario").value("LIBERADO"))
                .andExpect(jsonPath("$.emailPrincipal").value("ana@eickrono.com"))
                .andExpect(jsonPath("$.usuario").value("ana.souza"))
                .andExpect(jsonPath("$.tokenDispositivo").value("device-token-teste"))
                .andExpect(jsonPath("$.avatarPreferidoUrl").value("https://cdn.eickrono.test/thimisu-avatar.png"))
                .andExpect(jsonPath("$.avatarPreferidoOrigem").value("THIMISU"))
                .andExpect(jsonPath("$.avatarPreferidoVersao").value("avatar-upload-v2"))
                .andExpect(jsonPath("$.avatarPreferidoAtualizadoEm").value("2026-05-20T16:00:00Z"));

        verify(clienteContextoPessoaPerfilSistema).buscarPorIdentificadorPublicoSistema("ana.souza");
        verify(autenticacaoSessaoInternaServico).autenticar("ana@eickrono.com", "SenhaForte123");
        verify(clienteContextoPessoaPerfilSistema)
                .buscarPorEmail(argThat(email -> "ana@eickrono.com".equalsIgnoreCase(email)));
    }

    @Test
    void deveEncaminharAvatarLocalConfirmadoNoCadastroPublico() throws Exception {
        doReturn(new CadastroInternoRealizado(
                UUID.fromString("dededed0-dede-dede-dede-dededededede"),
                "sub-avatar",
                "avatar@eickrono.com",
                true
        )).when(cadastroContaInternaServico).cadastrarPublico(
                any(TipoPessoaCadastro.class),
                anyString(),
                nullable(String.class),
                anyString(),
                any(com.eickrono.api.identidade.dominio.modelo.SexoPessoaCadastro.class),
                anyString(),
                any(java.time.LocalDate.class),
                anyString(),
                anyString(),
                any(CanalValidacaoTelefoneCadastro.class),
                anyString(),
                nullable(ConviteOrganizacionalValidado.class),
                anyString(),
                anyString(),
                anyString(),
                nullable(String.class),
                nullable(ContextoSolicitacaoFluxoPublico.class),
                anyList(),
                anyList()
        );

        mockMvc.perform(post("/api/publica/cadastros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "tipoPessoa": "FISICA",
                                  "nomeCompleto": "Avatar Teste",
                                  "usuario": "avatar.teste",
                                  "sexo": "FEMININO",
                                  "paisNascimento": "BR",
                                  "dataNascimento": "1992-08-10",
                                  "emailPrincipal": "avatar@eickrono.com",
                                  "telefone": "+5511999999999",
                                  "tipoValidacaoTelefone": "SMS",
                                  "senha": "SenhaForte@123",
                                  "confirmacaoSenha": "SenhaForte@123",
                                  "aceitouTermos": true,
                                  "aceitouPrivacidade": true,
                                  "plataformaApp": "IOS",
                                  "vinculosSociaisConfirmados": [
                                    {
                                      "provedor": "google",
                                      "tokenExterno": "google-access-token",
                                      "nomeUsuarioExterno": "nome-nao-confiavel",
                                      "nomeCompleto": "Nome nao confiavel",
                                      "urlAvatarExterno": "https://nao-confiavel.test/avatar.png",
                                      "avatarPreferido": false
                                    }
                                  ],
                                  "avataresCadastroConfirmados": [
                                    {
                                      "origem": "THIMISU",
                                      "nomeArquivo": "perfil.png",
                                      "contentType": "image/png",
                                      "tamanhoBytes": 5,
                                      "conteudoBase64": "YWJjZGU=",
                                      "preferido": true
                                    }
                                  ],
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cadastroId").value("dededed0-dede-dede-dede-dededededede"))
                .andExpect(jsonPath("$.emailPrincipal").value("avatar@eickrono.com"));

        verify(cadastroContaInternaServico).cadastrarPublico(
                eq(TipoPessoaCadastro.FISICA),
                eq("Avatar Teste"),
                isNull(),
                eq("avatar.teste"),
                eq(com.eickrono.api.identidade.dominio.modelo.SexoPessoaCadastro.FEMININO),
                eq("BR"),
                eq(java.time.LocalDate.parse("1992-08-10")),
                eq("avatar@eickrono.com"),
                eq("+5511999999999"),
                eq(CanalValidacaoTelefoneCadastro.SMS),
                eq("SenhaForte@123"),
                isNull(),
                eq("eickrono-thimisu-app"),
                eq("eickrono-thimisu-app"),
                eq("127.0.0.1"),
                nullable(String.class),
                isNull(),
                argThat((List<VinculoSocialConfirmadoCadastro> vinculos) ->
                        vinculos.size() == 1
                                && "google".equals(vinculos.getFirst().provedor())
                                && "google-user-123".equals(vinculos.getFirst().identificadorExterno())
                                && "google".equals(vinculos.getFirst().nomeUsuarioExterno())
                                && "google@eickrono.com".equals(vinculos.getFirst().email())
                                && "Pessoa Google".equals(vinculos.getFirst().nomeCompleto())
                                && "https://img/google.png".equals(vinculos.getFirst().urlAvatarExterno())
                                && !vinculos.getFirst().avatarPreferido()),
                argThat((List<AvatarCadastroConfirmado> avatares) ->
                        avatares.size() == 1
                                && "THIMISU".equals(avatares.getFirst().origem())
                                && "perfil.png".equals(avatares.getFirst().nomeArquivo())
                                && "image/png".equals(avatares.getFirst().contentType())
                                && "YWJjZGU=".equals(avatares.getFirst().conteudoBase64())
                                && avatares.getFirst().preferido())
        );
        verify(validadorCredencialSocialNativa).validar("google", "google-access-token", null);
    }

    @Test
    void deveAceitarCadastroPublicoPorConviteOrganizacional() throws Exception {
        ConviteOrganizacionalValidado convite = new ConviteOrganizacionalValidado(
                "ORG-ACME-2026",
                "org-acme",
                "Acme Educacao",
                "convite@acme.test",
                "Jane Doe",
                true,
                false,
                OffsetDateTime.parse("2026-05-01T00:00:00Z")
        );
        when(conviteOrganizacionalService.consultarPublico("ORG-ACME-2026")).thenReturn(convite);
        doReturn(new CadastroInternoRealizado(
                UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"),
                "sub-jane",
                "convite@acme.test",
                true
        )).when(cadastroContaInternaServico).cadastrarPublico(
                any(TipoPessoaCadastro.class),
                anyString(),
                nullable(String.class),
                anyString(),
                any(com.eickrono.api.identidade.dominio.modelo.SexoPessoaCadastro.class),
                anyString(),
                any(java.time.LocalDate.class),
                anyString(),
                anyString(),
                any(CanalValidacaoTelefoneCadastro.class),
                anyString(),
                any(ConviteOrganizacionalValidado.class),
                anyString(),
                anyString(),
                anyString(),
                nullable(String.class),
                nullable(ContextoSolicitacaoFluxoPublico.class),
                anyList(),
                anyList()
        );

        mockMvc.perform(post("/api/publica/convites/{codigo}/cadastros", "ORG-ACME-2026")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "tipoPessoa": "FISICA",
                                  "nomeCompleto": "Jane Doe",
                                  "usuario": "jane.doe",
                                  "sexo": "FEMININO",
                                  "paisNascimento": "BR",
                                  "dataNascimento": "1990-05-10",
                                  "emailPrincipal": "convite@acme.test",
                                  "telefone": "+5511999999999",
                                  "tipoValidacaoTelefone": "SMS",
                                  "senha": "SenhaForte@123",
                                  "confirmacaoSenha": "SenhaForte@123",
                                  "aceitouTermos": true,
                                  "aceitouPrivacidade": true,
                                  "plataformaApp": "IOS",
                                  "locale": "pt-BR",
                                  "timeZone": "America/Sao_Paulo",
                                  "tipoProdutoExibicao": "app",
                                  "produtoExibicao": "Thimisu",
                                  "canalExibicao": "ios",
                                  "empresaExibicao": "Eickrono",
                                  "ambienteExibicao": "STG",
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cadastroId").value("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"))
                .andExpect(jsonPath("$.emailPrincipal").value("convite@acme.test"))
                .andExpect(jsonPath("$.proximoPasso").value("VALIDAR_CONTATOS"));

        verify(conviteOrganizacionalService).consultarPublico("ORG-ACME-2026");
        verify(cadastroContaInternaServico).cadastrarPublico(
                eq(TipoPessoaCadastro.FISICA),
                eq("Jane Doe"),
                isNull(),
                eq("jane.doe"),
                eq(com.eickrono.api.identidade.dominio.modelo.SexoPessoaCadastro.FEMININO),
                eq("BR"),
                eq(java.time.LocalDate.parse("1990-05-10")),
                eq("convite@acme.test"),
                eq("+5511999999999"),
                eq(CanalValidacaoTelefoneCadastro.SMS),
                eq("SenhaForte@123"),
                eq(convite),
                eq("eickrono-thimisu-app"),
                eq("eickrono-thimisu-app"),
                eq("127.0.0.1"),
                nullable(String.class),
                eq(new ContextoSolicitacaoFluxoPublico(
                        "pt-BR",
                        "America/Sao_Paulo",
                        "app",
                        "Thimisu",
                        "ios",
                        "Eickrono",
                        "STG"
                )),
                eq(List.<VinculoSocialConfirmadoCadastro>of()),
                eq(List.<AvatarCadastroConfirmado>of())
        );
    }

    @Test
    void deveAceitarCadastroPublicoPorConviteComEmailAlternativoQuandoContaSeparadaForObrigatoria() throws Exception {
        ConviteOrganizacionalValidado convite = new ConviteOrganizacionalValidado(
                "ORG-ACME-2026",
                "org-acme",
                "Acme Educacao",
                "convite@acme.test",
                "Jane Doe",
                true,
                true,
                OffsetDateTime.parse("2026-05-01T00:00:00Z")
        );
        when(conviteOrganizacionalService.consultarPublico("ORG-ACME-2026")).thenReturn(convite);
        doReturn(new CadastroInternoRealizado(
                UUID.fromString("abababab-abab-abab-abab-abababababab"),
                "sub-jane-org",
                "jane.empresa@acme.test",
                true
        )).when(cadastroContaInternaServico).cadastrarPublico(
                any(TipoPessoaCadastro.class),
                anyString(),
                nullable(String.class),
                anyString(),
                any(com.eickrono.api.identidade.dominio.modelo.SexoPessoaCadastro.class),
                anyString(),
                any(java.time.LocalDate.class),
                anyString(),
                anyString(),
                any(CanalValidacaoTelefoneCadastro.class),
                anyString(),
                any(ConviteOrganizacionalValidado.class),
                anyString(),
                anyString(),
                anyString(),
                nullable(String.class),
                nullable(ContextoSolicitacaoFluxoPublico.class),
                anyList(),
                anyList()
        );

        mockMvc.perform(post("/api/publica/convites/{codigo}/cadastros", "ORG-ACME-2026")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "tipoPessoa": "FISICA",
                                  "nomeCompleto": "Jane Doe",
                                  "usuario": "jane.org",
                                  "sexo": "FEMININO",
                                  "paisNascimento": "BR",
                                  "dataNascimento": "1990-05-10",
                                  "emailPrincipal": "jane.empresa@acme.test",
                                  "telefone": "+5511999999999",
                                  "tipoValidacaoTelefone": "SMS",
                                  "senha": "SenhaForte@123",
                                  "confirmacaoSenha": "SenhaForte@123",
                                  "aceitouTermos": true,
                                  "aceitouPrivacidade": true,
                                  "plataformaApp": "IOS",
                                  "locale": "pt-BR",
                                  "timeZone": "America/Sao_Paulo",
                                  "tipoProdutoExibicao": "app",
                                  "produtoExibicao": "Thimisu",
                                  "canalExibicao": "ios",
                                  "empresaExibicao": "Eickrono",
                                  "ambienteExibicao": "STG",
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cadastroId").value("abababab-abab-abab-abab-abababababab"))
                .andExpect(jsonPath("$.emailPrincipal").value("jane.empresa@acme.test"));

        verify(cadastroContaInternaServico).cadastrarPublico(
                eq(TipoPessoaCadastro.FISICA),
                eq("Jane Doe"),
                isNull(),
                eq("jane.org"),
                eq(com.eickrono.api.identidade.dominio.modelo.SexoPessoaCadastro.FEMININO),
                eq("BR"),
                eq(java.time.LocalDate.parse("1990-05-10")),
                eq("jane.empresa@acme.test"),
                eq("+5511999999999"),
                eq(CanalValidacaoTelefoneCadastro.SMS),
                eq("SenhaForte@123"),
                eq(convite),
                eq("eickrono-thimisu-app"),
                eq("eickrono-thimisu-app"),
                eq("127.0.0.1"),
                nullable(String.class),
                eq(new ContextoSolicitacaoFluxoPublico(
                        "pt-BR",
                        "America/Sao_Paulo",
                        "app",
                        "Thimisu",
                        "ios",
                        "Eickrono",
                        "STG"
                )),
                eq(List.<VinculoSocialConfirmadoCadastro>of()),
                eq(List.<AvatarCadastroConfirmado>of())
        );
    }

    @Test
    void deveIniciarRecuperacaoSenhaComContextoDeLocaleEFuso() throws Exception {
        when(recuperacaoSenhaService.iniciar(
                eq("eickrono-thimisu-app"),
                eq("ana@eickrono.com"),
                eq(new ContextoSolicitacaoFluxoPublico(
                        "es-AR",
                        "America/Argentina/Buenos_Aires",
                        "app",
                        "Thimisu",
                        "ios",
                        "Eickrono",
                        "STG"
                ))
        )).thenReturn(RecuperacaoSenhaIniciada.validarCodigoRecuperacao(
                UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc")
        ));

        mockMvc.perform(post("/api/publica/recuperacoes-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "emailPrincipal": "ana@eickrono.com",
                                  "locale": "es-AR",
                                  "timeZone": "America/Argentina/Buenos_Aires",
                                  "tipoProdutoExibicao": "app",
                                  "produtoExibicao": "Thimisu",
                                  "canalExibicao": "ios",
                                  "empresaExibicao": "Eickrono",
                                  "ambienteExibicao": "STG"
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.fluxoId").value("cccccccc-cccc-cccc-cccc-cccccccccccc"))
                .andExpect(jsonPath("$.cadastroId").doesNotExist())
                .andExpect(jsonPath("$.proximoPasso").value("VALIDAR_CODIGO_RECUPERACAO"))
                .andExpect(jsonPath("$.requerNovaSenha").value(true));

        verify(recuperacaoSenhaService).iniciar(
                "eickrono-thimisu-app",
                "ana@eickrono.com",
                new ContextoSolicitacaoFluxoPublico(
                        "es-AR",
                        "America/Argentina/Buenos_Aires",
                        "app",
                        "Thimisu",
                        "ios",
                        "Eickrono",
                        "STG"
                )
        );
    }

    @Test
    void deveIniciarRecuperacaoSenhaComValidacaoDeContatosQuandoContaEstiverPendenteNoProjetoAtual() throws Exception {
        when(recuperacaoSenhaService.iniciar(
                eq("eickrono-thimisu-app"),
                eq("ana@eickrono.com"),
                eq(new ContextoSolicitacaoFluxoPublico(
                        "pt-BR",
                        "America/Sao_Paulo",
                        "app",
                        "Thimisu",
                        "ios",
                        "Eickrono",
                        "STG"
                ))
        )).thenReturn(RecuperacaoSenhaIniciada.validarContatosCadastro(
                UUID.fromString("dddddddd-dddd-dddd-dddd-dddddddddddd"),
                false
        ));

        mockMvc.perform(post("/api/publica/recuperacoes-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "emailPrincipal": "ana@eickrono.com",
                                  "locale": "pt-BR",
                                  "timeZone": "America/Sao_Paulo",
                                  "tipoProdutoExibicao": "app",
                                  "produtoExibicao": "Thimisu",
                                  "canalExibicao": "ios",
                                  "empresaExibicao": "Eickrono",
                                  "ambienteExibicao": "STG"
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.fluxoId").doesNotExist())
                .andExpect(jsonPath("$.cadastroId").value("dddddddd-dddd-dddd-dddd-dddddddddddd"))
                .andExpect(jsonPath("$.proximoPasso").value("VALIDAR_CONTATOS"))
                .andExpect(jsonPath("$.requerNovaSenha").value(false));
    }

    @Test
    void deveRejeitarCadastroPublicoPorConviteQuandoContaSeparadaUsaEmailOriginal() throws Exception {
        ConviteOrganizacionalValidado convite = new ConviteOrganizacionalValidado(
                "ORG-ACME-2026",
                "org-acme",
                "Acme Educacao",
                "convite@acme.test",
                "Jane Doe",
                true,
                true,
                OffsetDateTime.parse("2026-05-01T00:00:00Z")
        );
        when(conviteOrganizacionalService.consultarPublico("ORG-ACME-2026")).thenReturn(convite);

        mockMvc.perform(post("/api/publica/convites/{codigo}/cadastros", "ORG-ACME-2026")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "tipoPessoa": "FISICA",
                                  "nomeCompleto": "Jane Doe",
                                  "usuario": "jane.doe",
                                  "sexo": "FEMININO",
                                  "paisNascimento": "BR",
                                  "dataNascimento": "1990-05-10",
                                  "emailPrincipal": "convite@acme.test",
                                  "telefone": "+5511999999999",
                                  "tipoValidacaoTelefone": "SMS",
                                  "senha": "SenhaForte@123",
                                  "confirmacaoSenha": "SenhaForte@123",
                                  "aceitouTermos": true,
                                  "aceitouPrivacidade": true,
                                  "plataformaApp": "IOS",
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").value("conta_separada_obrigatoria"))
                .andExpect(jsonPath("$.detalhes.emailConvidado").value("convite@acme.test"));
    }

    @Test
    void deveConfirmarCadastroPublicoComCodigoEmailETelefone() throws Exception {
        UUID cadastroId = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");
        when(cadastroContaInternaServico.confirmarEmailPublico(
                eq(cadastroId),
                eq("123456"),
                eq("654321")
        )).thenReturn(new ConfirmacaoEmailCadastroPublicoRealizada(
                cadastroId,
                "sub-ana",
                "ana@eickrono.com",
                "usuario-001",
                "LIBERADO",
                true,
                true,
                true,
                true
                ,
                "LOGIN"
        ));

        mockMvc.perform(post("/api/publica/cadastros/{cadastroId}/confirmacoes/email", cadastroId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": "123456",
                                  "codigoTelefone": "654321"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cadastroId").value(cadastroId.toString()))
                .andExpect(jsonPath("$.emailConfirmado").value(true))
                .andExpect(jsonPath("$.telefoneConfirmado").value(true))
                .andExpect(jsonPath("$.telefoneObrigatorio").value(true))
                .andExpect(jsonPath("$.liberadoParaLogin").value(true))
                .andExpect(jsonPath("$.proximoPasso").value("LOGIN"));
    }

    @Test
    void deveConfirmarTelefoneDoCadastroPublicoNaRotaDedicada() throws Exception {
        UUID cadastroId = UUID.fromString("dddddddd-dddd-dddd-dddd-dddddddddddd");
        when(cadastroContaInternaServico.confirmarTelefonePublico(
                eq(cadastroId),
                eq("654321")
        )).thenReturn(new ConfirmacaoEmailCadastroPublicoRealizada(
                cadastroId,
                "sub-ana",
                "ana@eickrono.com",
                "usuario-001",
                "LIBERADO",
                true,
                true,
                true,
                true,
                "LOGIN"
        ));

        mockMvc.perform(post("/api/publica/cadastros/{cadastroId}/confirmacoes/telefone", cadastroId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": "654321"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cadastroId").value(cadastroId.toString()))
                .andExpect(jsonPath("$.telefoneConfirmado").value(true))
                .andExpect(jsonPath("$.liberadoParaLogin").value(true))
                .andExpect(jsonPath("$.proximoPasso").value("LOGIN"));
    }

    @Test
    void deveDefinirSenhaDoCadastroPendenteNaRotaPublica() throws Exception {
        UUID cadastroId = UUID.fromString("12121212-1212-1212-1212-121212121212");

        mockMvc.perform(post("/api/publica/cadastros/{cadastroId}/senha", cadastroId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senha": "SenhaNova@123",
                                  "confirmacaoSenha": "SenhaNova@123"
                                }
                                """))
                .andExpect(status().isNoContent());

        verify(cadastroContaInternaServico).definirSenhaCadastroPendentePublico(
                cadastroId,
                "SenhaNova@123",
                "SenhaNova@123"
        );
    }

    @Test
    void deveConsultarStatusDoCadastroPublicoPendente() throws Exception {
        UUID cadastroId = UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee");
        when(cadastroContaInternaServico.consultarStatusCadastroPublico(cadastroId))
                .thenReturn(new StatusCadastroPublico(
                        cadastroId,
                        "ana@eickrono.com",
                        "+5511999999999",
                        true,
                        false,
                        true,
                        false,
                        "VALIDAR_TELEFONE"
                ));

        mockMvc.perform(get("/api/publica/cadastros/{cadastroId}/status", cadastroId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cadastroId").value(cadastroId.toString()))
                .andExpect(jsonPath("$.emailConfirmado").value(true))
                .andExpect(jsonPath("$.telefoneConfirmado").value(false))
                .andExpect(jsonPath("$.telefoneObrigatorio").value(true))
                .andExpect(jsonPath("$.liberadoParaLogin").value(false))
                .andExpect(jsonPath("$.proximoPasso").value("VALIDAR_TELEFONE"));
    }

    @Test
    void deveMapearContaNaoLiberadaQuandoKeycloakRetornaContaNaoConfigurada() throws Exception {
        UUID cadastroId = UUID.fromString("33333333-3333-3333-3333-333333333333");
        when(autenticacaoSessaoInternaServico.autenticar("b@b.com", "SenhaForte123"))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is not fully set up"));
        when(cadastroContaInternaServico.buscarCadastroPendenteEmailPublico("b@b.com"))
                .thenReturn(Optional.of(cadastroId));

        mockMvc.perform(post("/api/publica/sessoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "login": "b@b.com",
                                  "senha": "SenhaForte123",
                                  "dispositivo": {
                                    "plataforma": "IOS",
                                    "identificadorInstalacao": "instalacao-teste",
                                    "modelo": "simulador",
                                    "sistemaOperacional": "ios",
                                    "versaoSistema": "18",
                                    "versaoApp": "1.0.0"
                                  },
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("conta_nao_liberada"))
                .andExpect(jsonPath("$.detalhes.cadastroId").value(cadastroId.toString()));
    }

    @Test
    void deveMapearContaIncompletaQuandoKeycloakRetornaContaNaoConfiguradaSemCadastroPendente() throws Exception {
        when(autenticacaoSessaoInternaServico.autenticar("c@c.com", "SenhaForte123"))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is not fully set up"));
        when(cadastroContaInternaServico.buscarCadastroPendenteEmailPublico("c@c.com"))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/api/publica/sessoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "login": "c@c.com",
                                  "senha": "SenhaForte123",
                                  "dispositivo": {
                                    "plataforma": "IOS",
                                    "identificadorInstalacao": "instalacao-teste",
                                    "modelo": "simulador",
                                    "sistemaOperacional": "ios",
                                    "versaoSistema": "18",
                                    "versaoApp": "1.0.0"
                                  },
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("conta_incompleta"));
    }

    @Test
    void deveEmitirTokenDispositivoJaNoLoginPublico() throws Exception {
        when(autenticacaoSessaoInternaServico.autenticar("a@a.com", "SenhaForte123"))
                .thenReturn(new com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada(
                        true,
                        "Bearer",
                        "access-token",
                        "refresh-token",
                        3600
                ));
        when(clienteContextoPessoaPerfilSistema.buscarPorEmail("a@a.com"))
                .thenReturn(Optional.of(new ContextoPessoaPerfilSistema(
                        10L,
                        "sub-123",
                        "a@a.com",
                        "Ana",
                        "usuario-1",
                        "LIBERADO"
                )));

        mockMvc.perform(post("/api/publica/sessoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aplicacaoId": "eickrono-thimisu-app",
                                  "login": "a@a.com",
                                  "senha": "SenhaForte123",
                                  "dispositivo": {
                                    "plataforma": "IOS",
                                    "identificadorInstalacao": "instalacao-teste",
                                    "modelo": "simulador",
                                    "sistemaOperacional": "ios",
                                    "versaoSistema": "18",
                                    "versaoApp": "1.0.0"
                                  },
                                  "atestacao": {
                                    "plataforma": "IOS",
                                    "provedor": "APPLE_APP_ATTEST",
                                    "tipoComprovante": "OBJETO_ASSERCAO",
                                    "identificadorDesafio": "desafio",
                                    "desafioBase64": "ZGVzYWZpbw==",
                                    "conteudoComprovante": "Y29tcHJvdmFudGU=",
                                    "geradoEm": "2026-03-26T20:00:00Z",
                                    "chaveId": "chave"
                                  },
                                  "segurancaAplicativo": {
                                    "plataforma": "IOS",
                                    "provedorAtestacao": "APPLE_APP_ATTEST",
                                    "rootOuJailbreak": false,
                                    "debuggerDetectado": false,
                                    "hookingSuspeito": false,
                                    "tamperSuspeito": false,
                                    "riscoCapturaTela": false,
                                    "assinaturaValida": true,
                                    "identidadeAplicativoValida": true,
                                    "sinaisRisco": [],
                                    "scoreRiscoLocal": 0,
                                    "bundleIdentifier": "com.eickrono.thimisu",
                                    "teamIdentifier": "TEAM123"
                                  }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado").value(true))
                .andExpect(jsonPath("$.tokenDispositivo").value("device-token-teste"));
    }
}
