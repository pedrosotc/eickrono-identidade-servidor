package com.eickrono.api.identidade.adaptador.saida.persistencia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.modelo.PerfilSistemaProjetoPorEmailResolvido;
import java.sql.ResultSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * Verifica a consulta JDBC que localiza perfis ativos de um projeto por e-mail.
 */
class LocalizadorPerfilSistemaProjetoPorEmailJdbcAdaptadorTest {

    private NamedParameterJdbcTemplate jdbcTemplate;
    private LocalizadorPerfilSistemaProjetoPorEmailJdbcAdaptador adaptador;

    /**
     * Inicializa o adaptador com um executor JDBC isolado para cada cenário.
     */
    @BeforeEach
    void setUp() {
        jdbcTemplate = mock(NamedParameterJdbcTemplate.class);
        adaptador = new LocalizadorPerfilSistemaProjetoPorEmailJdbcAdaptador(jdbcTemplate);
    }

    /**
     * Garante a normalização do e-mail, o mapeamento do resultado e os filtros do projeto.
     *
     * @throws Exception quando o mock do conjunto de resultados não puder ser configurado.
     */
    @Test
    void deveLocalizarPerfilAtivoComEmailNormalizado() throws Exception {
        UUID perfilId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        ResultSet resultadoJdbc = mock(ResultSet.class);
        when(resultadoJdbc.getObject("usuario_id", UUID.class)).thenReturn(perfilId);
        when(resultadoJdbc.getString("email_normalizado")).thenReturn("ana@eickrono.com");
        when(resultadoJdbc.getString("login_sugerido")).thenReturn("ana.souza");
        when(jdbcTemplate.query(
                anyString(),
                any(MapSqlParameterSource.class),
                ArgumentMatchers.<RowMapper<?>>any()
        )).thenAnswer(invocacao -> {
            RowMapper<?> mapeador = invocacao.getArgument(2);
            return List.of(mapeador.mapRow(resultadoJdbc, 0));
        });

        Optional<PerfilSistemaProjetoPorEmailResolvido> resultado = adaptador.localizar(7L, " ANA@EICKRONO.COM ");

        assertThat(resultado).contains(new PerfilSistemaProjetoPorEmailResolvido(
                perfilId,
                "ana@eickrono.com",
                "ana.souza"
        ));
        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<MapSqlParameterSource> parametrosCaptor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbcTemplate).query(
                sqlCaptor.capture(),
                parametrosCaptor.capture(),
                ArgumentMatchers.<RowMapper<?>>any()
        );
        assertThat(sqlCaptor.getValue()).contains("uce.cliente_ecossistema_id = :clienteEcossistemaId");
        assertThat(parametrosCaptor.getValue().getValue("clienteEcossistemaId")).isEqualTo(7L);
        assertThat(parametrosCaptor.getValue().getValue("email")).isEqualTo("ana@eickrono.com");
    }

    /**
     * Garante que argumentos incompletos não disparem consulta ao banco de dados.
     */
    @Test
    void deveRetornarVazioSemConsultarBancoQuandoArgumentosForemInvalidos() {
        assertThat(adaptador.localizar(null, "ana@eickrono.com")).isEmpty();
        assertThat(adaptador.localizar(7L, "   ")).isEmpty();

        verifyNoInteractions(jdbcTemplate);
    }
}
