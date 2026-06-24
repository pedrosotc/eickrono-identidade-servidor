package com.eickrono.api.identidade.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.excecao.ApiAutenticadaException;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.ProjetoFluxoPublicoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import com.eickrono.api.identidade.aplicacao.modelo.VinculoSocialConfirmadoCadastro;
import com.eickrono.api.identidade.aplicacao.servico.LocalizadorUsuarioFormaAcessoJdbc.FormaSocialCanonica;
import com.eickrono.api.identidade.apresentacao.dto.AtualizarAvatarPreferidoApiRequest;
import com.eickrono.api.identidade.apresentacao.dto.VinculoSocialDto;
import com.eickrono.api.identidade.apresentacao.dto.VinculosSociaisDto;
import com.eickrono.api.identidade.dominio.modelo.AuditoriaEventoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import com.eickrono.api.identidade.dominio.repositorio.AuditoriaEventoIdentidadeRepositorio;
import java.lang.reflect.Proxy;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class VinculoSocialServiceTest {

    @Mock
    private LocalizadorUsuarioFormaAcessoJdbc localizadorUsuarioFormaAcesso;
    @Mock
    private AutenticacaoSessaoInternaServico autenticacaoSessaoInternaServico;
    @Mock
    private ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak;
    @Mock
    private JwtDecoder jwtDecoder;
    @Mock
    private ResolvedorProjetoFluxoPublico resolvedorProjetoFluxoPublico;
    @Mock
    private AvatarSocialProjetoJdbc avatarSocialProjetoJdbc;

    private final Map<String, List<FormaSocialCanonica>> formasSociaisPorSub = new LinkedHashMap<>();
    private final Map<ChaveSocial, String> subPorFormaSocial = new LinkedHashMap<>();
    private final Map<String, String> emailSenhaPorSub = new LinkedHashMap<>();
    private final List<AuditoriaEventoIdentidade> auditorias = new ArrayList<>();
    private final ClienteAdministracaoVinculosSociaisKeycloakFake clienteAdministracaoVinculosSociaisKeycloak =
            new ClienteAdministracaoVinculosSociaisKeycloakFake();

    private VinculoSocialService vinculoSocialService;

    @Test
    @DisplayName("listar vínculos sociais: deve retornar os provedores suportados a partir das formas de acesso")
    void deveListarProvedoresSuportados() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");

        clienteAdministracaoVinculosSociaisKeycloak.definir(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "teste@gmail.com",
                        "teste@gmail.com")));

        VinculosSociaisDto resposta = vinculoSocialService.listar(jwt);

        assertThat(resposta.provedores()).hasSize(6);
        assertThat(resposta.provedores())
                .extracting(VinculoSocialDto::provedor, VinculoSocialDto::vinculado)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("google", true),
                        org.assertj.core.groups.Tuple.tuple("apple", false),
                        org.assertj.core.groups.Tuple.tuple("facebook", false),
                        org.assertj.core.groups.Tuple.tuple("linkedin", false),
                        org.assertj.core.groups.Tuple.tuple("instagram", false),
                        org.assertj.core.groups.Tuple.tuple("x", false));
        assertThat(resposta.provedores().getFirst().identificadorMascarado()).isEqualTo("t***@gmail.com");
    }

    @Test
    @DisplayName("sincronizar vínculos sociais: deve reconciliar Keycloak, projeção local e formas de acesso")
    void deveSincronizarVinculosComKeycloak() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");

        adicionarFormaSocial("sub-123", ProvedorVinculoSocial.GOOGLE, "legacy-google-id");
        adicionarFormaSocial("sub-123", ProvedorVinculoSocial.APPLE, "legacy-apple-id");

        clienteAdministracaoVinculosSociaisKeycloak.definir(
                "sub-123",
                List.of(
                        new IdentidadeFederadaKeycloak(
                                ProvedorVinculoSocial.GOOGLE,
                                "google-sub-1",
                                "teste@gmail.com"),
                        new IdentidadeFederadaKeycloak(
                                ProvedorVinculoSocial.LINKEDIN,
                                "linkedin-sub-55",
                                "thiago-linkedin")));

        VinculosSociaisDto resposta = vinculoSocialService.sincronizar(jwt, "google");

        assertThat(auditorias).hasSize(1);
        assertThat(auditorias.getFirst().getTipoEvento()).isEqualTo("VINCULO_SOCIAL_SINCRONIZADO");

        assertThat(formasSociaisPorSub.get("sub-123"))
                .extracting(FormaSocialCanonica::provedor, FormaSocialCanonica::identificadorExterno)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple(ProvedorVinculoSocial.GOOGLE, "google-sub-1"),
                        org.assertj.core.groups.Tuple.tuple(ProvedorVinculoSocial.LINKEDIN, "linkedin-sub-55"));

        assertThat(resposta.provedores())
                .extracting(VinculoSocialDto::provedor, VinculoSocialDto::vinculado)
                .contains(
                        org.assertj.core.groups.Tuple.tuple("google", true),
                        org.assertj.core.groups.Tuple.tuple("linkedin", true),
                        org.assertj.core.groups.Tuple.tuple("apple", false));
    }

    @Test
    @DisplayName("remover vínculo social: deve remover no Keycloak e limpar a projeção local")
    void deveRemoverVinculoSocial() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");

        adicionarFormaSocial("sub-123", ProvedorVinculoSocial.GOOGLE, "google-sub-1");
        configurarCredencialSenha("sub-123", "teste@eickrono.com");
        clienteAdministracaoVinculosSociaisKeycloak.definir(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com")));
        when(autenticacaoSessaoInternaServico.autenticar("teste@eickrono.com", "SenhaForte@123"))
                .thenReturn(new SessaoInternaAutenticada(true, "Bearer", "access", "refresh", 300L));

        VinculosSociaisDto resposta = vinculoSocialService.remover(jwt, "google", "SenhaForte@123");

        assertThat(clienteAdministracaoVinculosSociaisKeycloak.provedorRemovido("sub-123"))
                .contains(ProvedorVinculoSocial.GOOGLE);
        assertThat(formasSociaisPorSub.get("sub-123")).isEmpty();
        assertThat(auditorias.getFirst().getTipoEvento()).isEqualTo("VINCULO_SOCIAL_REMOVIDO");
        assertThat(resposta.provedores().stream()
                .filter(item -> item.provedor().equals("google"))
                .findFirst()
                .orElseThrow()
                .vinculado()).isFalse();
    }

    @Test
    @DisplayName("remover vínculo social: deve rejeitar quando a senha atual não confere")
    void deveRejeitarRemocaoQuandoSenhaAtualNaoConfere() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");

        adicionarFormaSocial("sub-123", ProvedorVinculoSocial.GOOGLE, "google-sub-1");
        configurarCredencialSenha("sub-123", "teste@eickrono.com");
        when(autenticacaoSessaoInternaServico.autenticar("teste@eickrono.com", "SenhaIncorreta"))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais invalidas."));

        assertThatThrownBy(() -> vinculoSocialService.remover(jwt, "google", "SenhaIncorreta"))
                .isInstanceOf(ApiAutenticadaException.class)
                .extracting("codigo")
                .isEqualTo("senha_confirmacao_invalida");
    }

    @Test
    @DisplayName("remover vínculo social: deve permitir remover vínculo secundário sem reautenticação por senha")
    void devePermitirRemoverVinculoSecundarioSemSenha() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");

        adicionarFormaSocial("sub-123", ProvedorVinculoSocial.GOOGLE, "google-sub-1");
        adicionarFormaSocial("sub-123", ProvedorVinculoSocial.APPLE, "apple-sub-1");
        clienteAdministracaoVinculosSociaisKeycloak.definir(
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

        VinculosSociaisDto resposta = vinculoSocialService.remover(jwt, "google", "   ");

        verifyNoInteractions(autenticacaoSessaoInternaServico);
        assertThat(clienteAdministracaoVinculosSociaisKeycloak.provedorRemovido("sub-123"))
                .contains(ProvedorVinculoSocial.GOOGLE);
        assertThat(formasSociaisPorSub.get("sub-123"))
                .extracting(FormaSocialCanonica::provedor)
                .containsExactly(ProvedorVinculoSocial.APPLE);
        assertThat(resposta.provedores().stream()
                .filter(item -> item.provedor().equals("google"))
                .findFirst()
                .orElseThrow()
                .vinculado()).isFalse();
    }

    @Test
    @DisplayName("remover vínculo social: deve exigir senha ao remover a última credencial social com senha disponível")
    void deveExigirSenhaAoRemoverUltimaCredencialSocial() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");

        adicionarFormaSocial("sub-123", ProvedorVinculoSocial.GOOGLE, "google-sub-1");
        configurarCredencialSenha("sub-123", "teste@eickrono.com");

        assertThatThrownBy(() -> vinculoSocialService.remover(jwt, "google", "   "))
                .isInstanceOf(ApiAutenticadaException.class)
                .extracting("codigo")
                .isEqualTo("senha_confirmacao_obrigatoria");
    }

    @Test
    @DisplayName("remover vínculo social: deve impedir a remoção da última credencial social sem alternativa de senha")
    void deveImpedirRemocaoDaUltimaCredencialSocialSemSenhaAlternativa() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");

        adicionarFormaSocial("sub-123", ProvedorVinculoSocial.GOOGLE, "google-sub-1");

        assertThatThrownBy(() -> vinculoSocialService.remover(jwt, "google", ""))
                .isInstanceOf(ApiAutenticadaException.class)
                .extracting("codigo")
                .isEqualTo("ultima_credencial_social");
    }

    @Test
    @DisplayName("vincular vínculo social nativo: deve reconciliar vínculo e forma de acesso sem broker HTML")
    void deveVincularRedeSocialNativamente() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");
        when(autenticacaoSessaoInternaServico.autenticarSocial("google", "google-access-token"))
                .thenReturn(new SessaoInternaAutenticada(
                        true,
                        "Bearer",
                        "access-social-google",
                        "refresh-social-google",
                        300L));
        when(jwtDecoder.decode("access-social-google"))
                .thenReturn(Jwt.withTokenValue("access-social-google")
                        .header("alg", "none")
                        .subject("sub-social-google")
                        .claim("email", "teste@gmail.com")
                        .build());
        clienteAdministracaoVinculosSociaisKeycloak.definir(
                "sub-social-google",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com")));
        Mockito.doAnswer(invocation -> {
            String subjectRemoto = invocation.getArgument(0, String.class);
            IdentidadeFederadaKeycloak identidadeFederada =
                    invocation.getArgument(1, IdentidadeFederadaKeycloak.class);
            clienteAdministracaoVinculosSociaisKeycloak.definir(subjectRemoto, List.of(identidadeFederada));
            return null;
        }).when(clienteAdministracaoCadastroKeycloak)
                .vincularIdentidadeFederada(eq("sub-123"), any(IdentidadeFederadaKeycloak.class));

        VinculosSociaisDto resposta = vinculoSocialService.vincular(jwt, "google", "google-access-token");

        assertThat(auditorias).hasSize(1);
        assertThat(auditorias.getFirst().getTipoEvento()).isEqualTo("VINCULO_SOCIAL_VINCULADO");
        assertThat(formasSociaisPorSub.get("sub-123"))
                .extracting(FormaSocialCanonica::provedor, FormaSocialCanonica::identificadorExterno)
                .containsExactly(org.assertj.core.groups.Tuple.tuple(ProvedorVinculoSocial.GOOGLE, "google-sub-1"));
        assertThat(resposta.provedores().stream()
                .filter(item -> item.provedor().equals("google"))
                .findFirst()
                .orElseThrow()
                .vinculado()).isTrue();
    }

    @Test
    @DisplayName("vincular vínculo social confirmado: deve persistir vínculo enviado pelo app após login local")
    void deveVincularRedeSocialConfirmadaPeloApp() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");
        Mockito.doAnswer(invocation -> {
            String subjectRemoto = invocation.getArgument(0, String.class);
            IdentidadeFederadaKeycloak identidadeFederada =
                    invocation.getArgument(1, IdentidadeFederadaKeycloak.class);
            clienteAdministracaoVinculosSociaisKeycloak.definir(subjectRemoto, List.of(identidadeFederada));
            return null;
        }).when(clienteAdministracaoCadastroKeycloak)
                .vincularIdentidadeFederada(eq("sub-123"), any(IdentidadeFederadaKeycloak.class));

        VinculosSociaisDto resposta = vinculoSocialService.vincularConfirmado(
                jwt,
                "apple",
                new VinculoSocialConfirmadoCadastro(
                        "apple",
                        "apple-sub-1",
                        "pedroso_tc",
                        "pedroso_tc@hotmail.com",
                        "Pedro Teste",
                        "https://cdn.eickrono.test/apple.png",
                        true),
                "eickrono-thimisu-app");

        assertThat(auditorias).hasSize(1);
        assertThat(auditorias.getFirst().getTipoEvento()).isEqualTo("VINCULO_SOCIAL_VINCULADO");
        assertThat(formasSociaisPorSub.get("sub-123"))
                .extracting(FormaSocialCanonica::provedor, FormaSocialCanonica::identificadorExterno)
                .containsExactly(org.assertj.core.groups.Tuple.tuple(ProvedorVinculoSocial.APPLE, "apple-sub-1"));
        verify(avatarSocialProjetoJdbc).definirAvatarSocial(
                eq("sub-123"),
                eq(1L),
                eq(ProvedorVinculoSocial.APPLE),
                any());
        assertThat(resposta.provedores().stream()
                .filter(item -> item.provedor().equals("apple"))
                .findFirst()
                .orElseThrow()
                .vinculado()).isTrue();
    }

    @Test
    @DisplayName("vincular vínculo social nativo: deve rejeitar quando a identidade já pertence a outra conta")
    void deveRejeitarVinculoSocialQuePertenceOutraConta() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");
        when(autenticacaoSessaoInternaServico.autenticarSocial("google", "google-access-token"))
                .thenReturn(new SessaoInternaAutenticada(
                        true,
                        "Bearer",
                        "access-social-google",
                        "refresh-social-google",
                        300L));
        when(jwtDecoder.decode("access-social-google"))
                .thenReturn(Jwt.withTokenValue("access-social-google")
                        .header("alg", "none")
                        .subject("sub-social-google")
                        .claim("email", "teste@gmail.com")
                        .build());
        clienteAdministracaoVinculosSociaisKeycloak.definir(
                "sub-social-google",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com")));
        adicionarFormaSocial("sub-999", ProvedorVinculoSocial.GOOGLE, "google-sub-1");

        assertThatThrownBy(() -> vinculoSocialService.vincular(jwt, "google", "google-access-token"))
                .isInstanceOf(ApiAutenticadaException.class)
                .extracting("codigo")
                .isEqualTo("vinculo_social_pertence_a_outra_conta");
        verifyNoInteractions(clienteAdministracaoCadastroKeycloak);
    }

    @Test
    @DisplayName("sincronizar vínculos sociais: deve rejeitar provedor não suportado")
    void deveRejeitarProvedorNaoSuportado() {
        inicializarServico();

        assertThatThrownBy(() -> vinculoSocialService.sincronizar(jwt("sub-123"), "github"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Provedor social não suportado");
    }

    @Test
    @DisplayName("atualizar avatar preferido: deve refletir o avatar social principal do projeto")
    void deveAtualizarAvatarPreferidoSocialDoProjeto() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");

        adicionarFormaSocial(
                "sub-123",
                ProvedorVinculoSocial.GOOGLE,
                "google-sub-1",
                "Pessoa Google",
                "https://cdn.eickrono.test/google.png",
                OffsetDateTime.parse("2024-05-03T10:00:00Z"));
        when(avatarSocialProjetoJdbc.buscarPreferencia("sub-123", 1L))
                .thenReturn(new AvatarSocialProjetoJdbc.PreferenciaAvatarProjeto(
                        "SOCIAL",
                        "https://cdn.eickrono.test/google.png",
                        "GOOGLE"));

        VinculosSociaisDto resposta = vinculoSocialService.atualizarAvatarPreferido(
                jwt,
                new AtualizarAvatarPreferidoApiRequest("eickrono-thimisu-app", "SOCIAL", "google", null));

        verify(avatarSocialProjetoJdbc).definirAvatarSocial(
                eq("sub-123"),
                eq(1L),
                eq(ProvedorVinculoSocial.GOOGLE),
                any());
        assertThat(resposta.avatarPreferidoOrigem()).isEqualTo("SOCIAL");
        assertThat(resposta.avatarPreferidoUrl()).isEqualTo("https://cdn.eickrono.test/google.png");
        VinculoSocialDto google = resposta.provedores().stream()
                .filter(item -> item.provedor().equals("google"))
                .findFirst()
                .orElseThrow();
        assertThat(google.avatarPrincipalNoProjeto()).isTrue();
        assertThat(google.urlAvatarExterno()).isEqualTo("https://cdn.eickrono.test/google.png");
    }

    @Test
    @DisplayName("sincronizar vínculos sociais: deve manter o vínculo mesmo quando o provedor não informar foto")
    void deveSincronizarVinculoSocialSemFotoDisponivel() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");

        clienteAdministracaoVinculosSociaisKeycloak.definir(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.GOOGLE,
                        "google-sub-1",
                        "teste@gmail.com",
                        "Pessoa Google",
                        null)));

        VinculosSociaisDto resposta = vinculoSocialService.sincronizar(
                jwt,
                "google",
                "eickrono-thimisu-app");

        VinculoSocialDto google = resposta.provedores().stream()
                .filter(item -> item.provedor().equals("google"))
                .findFirst()
                .orElseThrow();
        assertThat(google.vinculado()).isTrue();
        assertThat(google.urlAvatarExterno()).isNull();
        assertThat(google.avatarPrincipalNoProjeto()).isFalse();
        assertThat(google.statusAvatarSocial()).isEqualTo("FOTO_NAO_DISPONIVEL");
        assertThat(google.mensagemAvatarSocial())
                .isEqualTo("Esta conta esta vinculada, mas nao ha foto disponivel para usar no perfil neste momento.");
        assertThat(formasSociaisPorSub.get("sub-123").getFirst().urlAvatarExterno()).isNull();
    }

    @Test
    @DisplayName("sincronizar vínculos sociais: deve manter o vínculo da Apple mesmo quando o provedor não informar foto")
    void deveSincronizarVinculoAppleSemFotoDisponivel() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");

        clienteAdministracaoVinculosSociaisKeycloak.definir(
                "sub-123",
                List.of(new IdentidadeFederadaKeycloak(
                        ProvedorVinculoSocial.APPLE,
                        "apple-sub-1",
                        "usuario@icloud.test",
                        "Pessoa Apple",
                        "   ")));

        VinculosSociaisDto resposta = vinculoSocialService.sincronizar(
                jwt,
                "apple",
                "eickrono-thimisu-app");

        VinculoSocialDto apple = resposta.provedores().stream()
                .filter(item -> item.provedor().equals("apple"))
                .findFirst()
                .orElseThrow();
        assertThat(apple.vinculado()).isTrue();
        assertThat(apple.urlAvatarExterno()).isNull();
        assertThat(apple.avatarPrincipalNoProjeto()).isFalse();
        assertThat(apple.statusAvatarSocial()).isEqualTo("PROVEDOR_SEM_SUPORTE_DE_FOTO");
        assertThat(apple.mensagemAvatarSocial())
                .isEqualTo("Esta conta esta vinculada, mas este provedor nao disponibiliza foto para uso no perfil neste aplicativo.");
        assertThat(formasSociaisPorSub.get("sub-123").getFirst().provedor()).isEqualTo(ProvedorVinculoSocial.APPLE);
        assertThat(formasSociaisPorSub.get("sub-123").getFirst().urlAvatarExterno()).isNull();
    }

    @Test
    @DisplayName("atualizar avatar preferido: deve rejeitar quando a rede social não possui foto disponível")
    void deveRejeitarAvatarPreferidoSocialSemFotoDisponivel() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");
        doThrow(ApiAutenticadaException.conflito(
                "avatar_social_indisponivel",
                "A rede social informada ainda nao possui foto disponivel para este projeto.",
                Map.of("provedor", "google")))
                .when(avatarSocialProjetoJdbc)
                .definirAvatarSocial(eq("sub-123"), eq(1L), eq(ProvedorVinculoSocial.GOOGLE), any());

        assertThatThrownBy(() -> vinculoSocialService.atualizarAvatarPreferido(
                jwt,
                new AtualizarAvatarPreferidoApiRequest("eickrono-thimisu-app", "SOCIAL", "google", null)))
                .isInstanceOf(ApiAutenticadaException.class)
                .extracting("codigo")
                .isEqualTo("avatar_social_indisponivel");
    }

    @Test
    @DisplayName("atualizar avatar preferido: deve rejeitar Apple quando a rede social não possui foto disponível")
    void deveRejeitarAvatarPreferidoAppleSemFotoDisponivel() throws Exception {
        inicializarServico();
        Jwt jwt = jwt("sub-123");
        doThrow(ApiAutenticadaException.conflito(
                "avatar_social_indisponivel",
                "A rede social informada ainda nao possui foto disponivel para este projeto.",
                Map.of("provedor", "apple")))
                .when(avatarSocialProjetoJdbc)
                .definirAvatarSocial(eq("sub-123"), eq(1L), eq(ProvedorVinculoSocial.APPLE), any());

        assertThatThrownBy(() -> vinculoSocialService.atualizarAvatarPreferido(
                jwt,
                new AtualizarAvatarPreferidoApiRequest("eickrono-thimisu-app", "SOCIAL", "apple", null)))
                .isInstanceOf(ApiAutenticadaException.class)
                .extracting("codigo")
                .isEqualTo("avatar_social_indisponivel");
    }

    private void inicializarServico() {
        formasSociaisPorSub.clear();
        subPorFormaSocial.clear();
        emailSenhaPorSub.clear();
        auditorias.clear();
        clienteAdministracaoVinculosSociaisKeycloak.limpar();
        Mockito.lenient().when(localizadorUsuarioFormaAcesso.listarFormasSociaisPorSub(any()))
                .thenAnswer(invocation -> List.copyOf(formasSociaisPorSub.getOrDefault(
                        invocation.getArgument(0, String.class),
                        List.of())));
        Mockito.lenient().when(localizadorUsuarioFormaAcesso.localizarSubPorFormaSocial(any(), any()))
                .thenAnswer(invocation -> Optional.ofNullable(subPorFormaSocial.get(new ChaveSocial(
                        invocation.getArgument(0, String.class),
                        invocation.getArgument(1, String.class)))));
        Mockito.lenient().when(localizadorUsuarioFormaAcesso.possuiEmailSenhaPorSub(any()))
                .thenAnswer(invocation -> emailSenhaPorSub.containsKey(invocation.getArgument(0, String.class)));
        Mockito.lenient().when(localizadorUsuarioFormaAcesso.emailPrincipalPorSub(any()))
                .thenAnswer(invocation -> Optional.ofNullable(emailSenhaPorSub.get(invocation.getArgument(0, String.class))));
        Mockito.lenient().doAnswer(invocation -> {
            sincronizarFormasSociaisCanonicas(
                    invocation.getArgument(0, String.class),
                    invocation.getArgument(4, OffsetDateTime.class),
                    invocation.getArgument(5));
            return null;
        }).when(avatarSocialProjetoJdbc).sincronizar(any(), any(), any(), any(), any(), any());
        Mockito.lenient().doAnswer(invocation -> {
            sincronizarFormasSociaisCanonicas(
                    invocation.getArgument(0, String.class),
                    invocation.getArgument(3, OffsetDateTime.class),
                    invocation.getArgument(4));
            return null;
        }).when(avatarSocialProjetoJdbc).sincronizarFormasAcessoSociais(any(), any(), any(), any(), any());
        Mockito.lenient().when(avatarSocialProjetoJdbc.buscarPreferencia(any(), any()))
                .thenReturn(AvatarSocialProjetoJdbc.PreferenciaAvatarProjeto.vazia());
        Mockito.lenient().when(resolvedorProjetoFluxoPublico.resolverAtivo(any()))
                .thenReturn(new ProjetoFluxoPublicoResolvido(
                        1L,
                        "thimisu",
                        "Thimisu",
                        "Aplicacao",
                        "Thimisu",
                        "Mobile",
                        false));

        AuditoriaService auditoriaService = new AuditoriaService(auditoriaRepositorio());
        vinculoSocialService = new VinculoSocialService(
                Objects.requireNonNull(localizadorUsuarioFormaAcesso),
                auditoriaService,
                clienteAdministracaoVinculosSociaisKeycloak,
                Objects.requireNonNull(clienteAdministracaoCadastroKeycloak),
                Objects.requireNonNull(autenticacaoSessaoInternaServico),
                Objects.requireNonNull(jwtDecoder),
                Objects.requireNonNull(resolvedorProjetoFluxoPublico),
                Objects.requireNonNull(avatarSocialProjetoJdbc));
    }

    private AuditoriaEventoIdentidadeRepositorio auditoriaRepositorio() {
        return (AuditoriaEventoIdentidadeRepositorio) Proxy.newProxyInstance(
                AuditoriaEventoIdentidadeRepositorio.class.getClassLoader(),
                new Class<?>[] {AuditoriaEventoIdentidadeRepositorio.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "save" -> {
                        AuditoriaEventoIdentidade auditoria = (AuditoriaEventoIdentidade) Objects.requireNonNull(args)[0];
                        auditorias.add(auditoria);
                        yield auditoria;
                    }
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    case "toString" -> "AuditoriaEventoIdentidadeRepositorioFake";
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private Jwt jwt(final String sub) {
        return Jwt.withTokenValue("token")
                .subject(sub)
                .claim("email", "teste@eickrono.com")
                .claim("name", "Pessoa Teste")
                .header("alg", "none")
                .build();
    }

    private void configurarCredencialSenha(final String subjectRemoto, final String email) {
        emailSenhaPorSub.put(subjectRemoto, email);
    }

    private void adicionarFormaSocial(final String subjectRemoto,
                                      final ProvedorVinculoSocial provedor,
                                      final String identificadorExterno) {
        adicionarFormaSocial(
                subjectRemoto,
                provedor,
                identificadorExterno,
                identificadorExterno,
                null,
                null);
    }

    private void adicionarFormaSocial(final String subjectRemoto,
                                      final ProvedorVinculoSocial provedor,
                                      final String identificadorExterno,
                                      final String nomeExibicaoExterno,
                                      final String urlAvatarExterno,
                                      final OffsetDateTime avatarAtualizadoEm) {
        List<FormaSocialCanonica> formas = new ArrayList<>(
                formasSociaisPorSub.getOrDefault(subjectRemoto, List.of()));
        formas.removeIf(forma -> forma.provedor() == provedor);
        formas.add(new FormaSocialCanonica(
                provedor,
                identificadorExterno,
                nomeExibicaoExterno,
                urlAvatarExterno,
                OffsetDateTime.parse("2024-05-02T15:00:00Z"),
                avatarAtualizadoEm));
        formasSociaisPorSub.put(subjectRemoto, formas);
        subPorFormaSocial.put(new ChaveSocial(provedor.getAliasFormaAcesso(), identificadorExterno), subjectRemoto);
    }

    private void sincronizarFormasSociaisCanonicas(final String subjectRemoto,
                                                   final OffsetDateTime atualizadoEm,
                                                   final List<IdentidadeFederadaKeycloak> identidadesFederadas) {
        subPorFormaSocial.entrySet().removeIf(entrada -> Objects.equals(entrada.getValue(), subjectRemoto));
        List<FormaSocialCanonica> formas = new ArrayList<>();
        for (IdentidadeFederadaKeycloak identidadeFederada : identidadesFederadas) {
            String identificador = identidadeFederada.identificadorCanonico();
            formas.add(new FormaSocialCanonica(
                    identidadeFederada.provedor(),
                    identificador,
                    identidadeFederada.nomeExibicaoResolvido(),
                    identidadeFederada.urlAvatarExterno(),
                    atualizadoEm,
                    identidadeFederada.urlAvatarExterno() == null ? null : atualizadoEm));
            subPorFormaSocial.put(
                    new ChaveSocial(identidadeFederada.provedor().getAliasFormaAcesso(), identificador),
                    subjectRemoto);
        }
        formasSociaisPorSub.put(subjectRemoto, formas);
    }

    private record ChaveSocial(String provedor, String identificadorExterno) {
        private ChaveSocial {
            provedor = provedor == null ? null : provedor.trim().toUpperCase(java.util.Locale.ROOT);
            identificadorExterno = identificadorExterno == null ? null : identificadorExterno.trim();
        }
    }

    private static final class ClienteAdministracaoVinculosSociaisKeycloakFake
            implements ClienteAdministracaoVinculosSociaisKeycloak {

        private final Map<String, Map<ProvedorVinculoSocial, IdentidadeFederadaKeycloak>> identidadesPorUsuario =
                new java.util.LinkedHashMap<>();
        private final Map<String, ProvedorVinculoSocial> remocoes = new java.util.LinkedHashMap<>();

        @Override
        public List<IdentidadeFederadaKeycloak> listarIdentidadesFederadas(final String subjectRemoto) {
            return new ArrayList<>(identidadesPorUsuario.getOrDefault(subjectRemoto, Map.of()).values());
        }

        @Override
        public void removerIdentidadeFederada(final String subjectRemoto, final ProvedorVinculoSocial provedor) {
            identidadesPorUsuario.computeIfAbsent(subjectRemoto, ignored -> new java.util.LinkedHashMap<>())
                    .remove(provedor);
            remocoes.put(subjectRemoto, provedor);
        }

        void definir(final String subjectRemoto, final List<IdentidadeFederadaKeycloak> identidadesFederadas) {
            Map<ProvedorVinculoSocial, IdentidadeFederadaKeycloak> porProvedor = new java.util.LinkedHashMap<>();
            for (IdentidadeFederadaKeycloak identidadeFederada : identidadesFederadas) {
                porProvedor.put(identidadeFederada.provedor(), identidadeFederada);
            }
            identidadesPorUsuario.put(subjectRemoto, porProvedor);
        }

        Optional<ProvedorVinculoSocial> provedorRemovido(final String subjectRemoto) {
            return Optional.ofNullable(remocoes.get(subjectRemoto));
        }

        void limpar() {
            identidadesPorUsuario.clear();
            remocoes.clear();
        }
    }
}
