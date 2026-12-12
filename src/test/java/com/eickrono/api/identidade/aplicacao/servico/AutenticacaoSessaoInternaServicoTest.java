package com.eickrono.api.identidade.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class AutenticacaoSessaoInternaServicoTest {

    private AutenticacaoSessaoInternaServico servico;
    private ClienteAutenticacaoSessao clienteAutenticacaoSessao;

    @BeforeEach
    void setUp() {
        clienteAutenticacaoSessao = Mockito.mock(ClienteAutenticacaoSessao.class);
        servico = new AutenticacaoSessaoInternaServico(clienteAutenticacaoSessao);
    }

    @Test
    @DisplayName("deve delegar autenticacao por senha ao servico central")
    void deveAutenticarSessaoInterna() {
        SessaoInternaAutenticada sessaoEsperada = sessao("access-token-123", "refresh-token-456", 3600L);
        when(clienteAutenticacaoSessao.autenticar("ana@eickrono.com", "SenhaForte123"))
                .thenReturn(sessaoEsperada);

        SessaoInternaAutenticada sessao = servico.autenticar("ana@eickrono.com", "SenhaForte123");

        assertThat(sessao).isSameAs(sessaoEsperada);
        Mockito.verify(clienteAutenticacaoSessao).autenticar("ana@eickrono.com", "SenhaForte123");
    }

    @Test
    @DisplayName("deve delegar renovacao de sessao ao servico central")
    void deveRenovarSessaoInterna() {
        SessaoInternaAutenticada sessaoEsperada = sessao("access-token-novo", "refresh-token-novo", 1800L);
        when(clienteAutenticacaoSessao.renovar("refresh-token-antigo", "device-token-123"))
                .thenReturn(sessaoEsperada);

        SessaoInternaAutenticada sessao = servico.renovar("refresh-token-antigo", "device-token-123");

        assertThat(sessao).isSameAs(sessaoEsperada);
        Mockito.verify(clienteAutenticacaoSessao).renovar("refresh-token-antigo", "device-token-123");
    }

    @Test
    @DisplayName("deve delegar renovacao de refresh social ao servico central")
    void deveRenovarSessaoSocial() {
        String refreshTokenSocial = "refresh-token-social";
        SessaoInternaAutenticada sessaoEsperada = sessao("access-social-renovado", "refresh-social-renovado", 1800L);
        when(clienteAutenticacaoSessao.renovar(refreshTokenSocial, null)).thenReturn(sessaoEsperada);

        SessaoInternaAutenticada sessao = servico.renovar(refreshTokenSocial, null);

        assertThat(sessao).isSameAs(sessaoEsperada);
        Mockito.verify(clienteAutenticacaoSessao).renovar(refreshTokenSocial, null);
    }

    @Test
    @DisplayName("deve delegar troca de token Google ao servico central")
    void deveAutenticarSessaoInternaComGoogle() {
        SessaoInternaAutenticada sessaoEsperada = sessao("access-social-123", "refresh-social-456", 3600L);
        when(clienteAutenticacaoSessao.autenticarSocial("google", "google-access-token"))
                .thenReturn(sessaoEsperada);

        SessaoInternaAutenticada sessao = servico.autenticarSocial("google", "google-access-token");

        assertThat(sessao).isSameAs(sessaoEsperada);
        Mockito.verify(clienteAutenticacaoSessao).autenticarSocial("google", "google-access-token");
    }

    @Test
    @DisplayName("deve delegar troca de id token Apple ao servico central")
    void deveAutenticarSessaoInternaComApple() {
        SessaoInternaAutenticada sessaoEsperada = sessao("access-apple-123", "refresh-apple-456", 3600L);
        when(clienteAutenticacaoSessao.autenticarSocial("apple", "apple-id-token"))
                .thenReturn(sessaoEsperada);

        SessaoInternaAutenticada sessao = servico.autenticarSocial("apple", "apple-id-token");

        assertThat(sessao).isSameAs(sessaoEsperada);
        Mockito.verify(clienteAutenticacaoSessao).autenticarSocial("apple", "apple-id-token");
    }

    private static SessaoInternaAutenticada sessao(
            final String accessToken,
            final String refreshToken,
            final long expiresIn) {
        return new SessaoInternaAutenticada(true, "Bearer", accessToken, refreshToken, expiresIn);
    }
}
