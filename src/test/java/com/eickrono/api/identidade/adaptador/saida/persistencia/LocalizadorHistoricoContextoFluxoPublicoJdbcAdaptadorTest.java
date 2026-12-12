package com.eickrono.api.identidade.adaptador.saida.persistencia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.modelo.ContextoFluxoPublicoHistorico;
import java.sql.ResultSet;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * Verifica o mapeamento JDBC dos contextos históricos de solicitações públicas.
 */
class LocalizadorHistoricoContextoFluxoPublicoJdbcAdaptadorTest {

    @Test
    void deveConsultarEMapearHistoricoPeloEmailNormalizado() throws Exception {
        NamedParameterJdbcTemplate jdbcTemplate = mock(NamedParameterJdbcTemplate.class);
        LocalizadorHistoricoContextoFluxoPublicoJdbcAdaptador adaptador =
                new LocalizadorHistoricoContextoFluxoPublicoJdbcAdaptador(jdbcTemplate);
        ResultSet resultado = mock(ResultSet.class);
        when(resultado.getObject("atualizado_em", OffsetDateTime.class))
                .thenReturn(OffsetDateTime.parse("2026-05-29T12:00:00Z"));
        when(resultado.getString("locale_solicitante")).thenReturn("pt-BR");
        when(resultado.getString("time_zone_solicitante")).thenReturn("America/Sao_Paulo");
        when(resultado.getString("tipo_produto_exibicao")).thenReturn("app");
        when(resultado.getString("produto_exibicao")).thenReturn("Thimisu");
        when(resultado.getString("canal_exibicao")).thenReturn("mobile");
        when(resultado.getString("empresa_exibicao")).thenReturn("Eickrono");
        when(resultado.getString("ambiente_exibicao")).thenReturn("stg");
        when(jdbcTemplate.query(
                anyString(),
                any(MapSqlParameterSource.class),
                ArgumentMatchers.<RowMapper<?>>any()))
                .thenAnswer(invocacao -> {
                    RowMapper<?> mapeador = invocacao.getArgument(2);
                    return List.of(mapeador.mapRow(resultado, 0));
                });

        List<ContextoFluxoPublicoHistorico> historicos = adaptador.buscarPorEmail("usuario@exemplo.com");

        assertThat(historicos).singleElement().satisfies(historico -> {
            assertThat(historico.contexto().locale()).isEqualTo("pt-BR");
            assertThat(historico.contexto().produtoExibicao()).isEqualTo("Thimisu");
        });
        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<MapSqlParameterSource> parametrosCaptor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbcTemplate).query(
                sqlCaptor.capture(),
                parametrosCaptor.capture(),
                ArgumentMatchers.<RowMapper<?>>any());
        assertThat(sqlCaptor.getValue()).contains("autenticacao.cadastros_conta");
        assertThat(sqlCaptor.getValue()).contains("identidade.contatos_email");
        assertThat(sqlCaptor.getValue()).contains("email.email_normalizado = :email");
        assertThat(sqlCaptor.getValue()).doesNotContain("LOWER(email.email)");
        assertThat(parametrosCaptor.getValue().getValue("email")).isEqualTo("usuario@exemplo.com");
    }
}
