package com.eickrono.api.identidade.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.modelo.PerfilIdentidadeResultado;
import com.eickrono.api.identidade.dominio.modelo.Pessoa;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;

@ExtendWith(MockitoExtension.class)
class PerfilServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;
    @Mock
    private ProvisionamentoIdentidadeService provisionamentoIdentidadeService;

    private PerfilService perfilService;

    private void inicializarServico() {
        perfilService = new PerfilService(jdbcTemplate, provisionamentoIdentidadeService);
    }

    @Test
    @DisplayName("deve retornar perfil canônico quando encontrar usuário por sub")
    void deveRetornarPerfilQuandoEncontrar() {
        inicializarServico();
        OffsetDateTime atualizadoEm = OffsetDateTime.parse("2024-06-01T10:00:00Z");
        PerfilIdentidadeResultado perfil = new PerfilIdentidadeResultado(
                "sub-123",
                "teste@eickrono.com",
                "Pessoa Teste",
                Set.of(),
                Set.of(),
                atualizadoEm);
        simularConsultaPerfis(List.of(perfil));

        Optional<PerfilIdentidadeResultado> resultado = perfilService.buscarPorSub("sub-123");

        assertThat(resultado).contains(perfil);
    }

    @Test
    @DisplayName("deve retornar Optional.empty quando perfil não existir")
    void deveRetornarVazioQuandoNaoEncontrar() {
        inicializarServico();
        simularConsultaPerfis(List.of());

        Optional<PerfilIdentidadeResultado> resultado = perfilService.buscarPorSub("sub-inexistente");

        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("deve provisionar e retornar o perfil quando receber um JWT válido")
    void deveProvisionarPerfilComJwt() {
        inicializarServico();
        OffsetDateTime atualizadoEm = OffsetDateTime.parse("2024-06-01T10:00:00Z");
        Jwt jwt = Jwt.withTokenValue("token")
                .subject("sub-456")
                .claim("email", "novo@eickrono.com")
                .claim("name", "Pessoa Nova")
                .header("alg", "none")
                .build();
        PerfilIdentidadeResultado perfil = new PerfilIdentidadeResultado(
                "sub-456",
                "novo@eickrono.com",
                "Pessoa Nova",
                Set.of(),
                Set.of(),
                atualizadoEm);
        when(provisionamentoIdentidadeService.provisionarOuAtualizar(jwt)).thenReturn(new Pessoa(
                "sub-456",
                "novo@eickrono.com",
                "Pessoa Nova",
                Set.of(),
                Set.of(),
                atualizadoEm));
        simularConsultaPerfis(List.of(perfil));

        PerfilIdentidadeResultado dto = perfilService.buscarOuProvisionar(jwt);

        assertThat(dto).isEqualTo(perfil);
        verify(provisionamentoIdentidadeService).provisionarOuAtualizar(jwt);
    }

    /**
     * Configura a consulta JDBC para devolver resultados puros de perfil.
     *
     * @param perfis perfis que devem ser retornados pelo mock JDBC.
     */
    private void simularConsultaPerfis(List<PerfilIdentidadeResultado> perfis) {
        when(jdbcTemplate.query(
                anyString(),
                any(MapSqlParameterSource.class),
                ArgumentMatchers.<RowMapper<PerfilIdentidadeResultado>>any()))
                .thenReturn(perfis);
    }
}
