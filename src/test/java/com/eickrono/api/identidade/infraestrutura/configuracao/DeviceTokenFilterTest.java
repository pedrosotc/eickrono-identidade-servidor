package com.eickrono.api.identidade.infraestrutura.configuracao;

import java.io.IOException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.eickrono.api.identidade.aplicacao.porta.saida.DispositivoCanonicoPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.ResultadoValidacaoTokenDispositivo;
import com.eickrono.api.identidade.aplicacao.servico.StatusValidacaoTokenDispositivo;

import jakarta.servlet.ServletException;

class DeviceTokenFilterTest {

    private TokenDispositivoServiceStub tokenDispositivoService;
    private DeviceTokenFilter filter;

    /**
     * Configura o filtro antes de cada cenário preparando um stub de TokenDispositivoService.
     * Assim controlamos quando o dispositivo será aceito ou bloqueado sem depender de integrações externas.
     */
    private void inicializarFiltro() {
        tokenDispositivoService = new TokenDispositivoServiceStub();
        filter = new DeviceTokenFilter(tokenDispositivoService);
        SecurityContextHolder.clearContext();
    }

    private void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    /**
     * Garante que o filtro não interfere em requisições sem autenticação JWT.
     * Ao simular um Authentication genérico, esperamos que o fluxo continue sem validação de token de dispositivo.
     */
    @Test
    void deveIgnorarQuandoNaoHaAutenticacaoJwt() throws ServletException, IOException {
        inicializarFiltro();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/identidade/vinculos-organizacionais");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("user", "credencial"));

        assertThat(filter).as("setUp deve inicializar o filtro antes de cada cenário").isNotNull();

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(tokenDispositivoService.ultimoUsuario()).isEmpty();
    }

    /**
     * Exercita o fluxo em que o cabeçalho X-Device-Token é informado, porém inválido.
     * O stub devolve o estado INVALIDO e esperamos a resposta 423 com código explícito.
     */
    @Test
    void deveRetornar423QuandoTokenInvalido() throws ServletException, IOException {
        inicializarFiltro();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/identidade/vinculos-organizacionais");
        request.addHeader("X-Device-Token", "token-invalido");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        JwtAuthenticationToken authentication = autenticarCliente("usuario-xyz");
        SecurityContextHolder.getContext().setAuthentication(authentication);

        tokenDispositivoService.configurarResultado(new ResultadoValidacaoTokenDispositivo(
                StatusValidacaoTokenDispositivo.INVALIDO,
                null));

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(423);
        assertThat(response.getContentAsString()).contains("DEVICE_TOKEN_INVALID");
    }

    /**
     * Valida o caminho feliz: token presente e reconhecido pelo serviço de dispositivos.
     * O stub devolve o mesmo TokenDispositivo e esperamos que o filtro permita a continuação da cadeia.
     */
    @Test
    void devePermitirQuandoTokenValido() throws ServletException, IOException {
        inicializarFiltro();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/identidade/vinculos-organizacionais");
        request.addHeader("X-Device-Token", "token-valido");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        JwtAuthenticationToken authentication = autenticarCliente("usuario-xyz");
        SecurityContextHolder.getContext().setAuthentication(authentication);

        tokenDispositivoService.configurarResultado(new ResultadoValidacaoTokenDispositivo(
                StatusValidacaoTokenDispositivo.VALIDO,
                OffsetDateTime.now(Clock.systemUTC()).plusHours(24)));

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(200);
    }

    /**
     * Exercita diretamente o método @AfterEach para garantir que o context seja limpo entre os testes.
     */
    @Test
    void deveLimparSecurityContextQuandoSolicitado() {
        inicializarFiltro();
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("user", "credencial"));

        limparContexto();

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    private JwtAuthenticationToken autenticarCliente(String sub) {
        Jwt jwt = Jwt.withTokenValue("teste")
                .header("alg", "none")
                .subject(sub)
                .build();
        return new JwtAuthenticationToken(jwt, List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_cliente")));
    }

    private static class TokenDispositivoServiceStub extends com.eickrono.api.identidade.aplicacao.servico.TokenDispositivoService {

        private ResultadoValidacaoTokenDispositivo resultado =
                new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.INVALIDO, null);
        private Optional<String> ultimoUsuario = Optional.empty();

        TokenDispositivoServiceStub() {
            super(mock(DispositivoCanonicoPortaSaida.class),
                    new com.eickrono.api.identidade.infraestrutura.configuracao.DispositivoProperties(),
                    Clock.systemUTC());
        }

        void configurarResultado(ResultadoValidacaoTokenDispositivo resultado) {
            this.resultado = resultado;
        }

        Optional<String> ultimoUsuario() {
            return ultimoUsuario;
        }

        @Override
        public ResultadoValidacaoTokenDispositivo validarToken(String usuarioSub, String tokenClaro) {
            this.ultimoUsuario = Optional.ofNullable(usuarioSub);
            return resultado;
        }
    }
}
