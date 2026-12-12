package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.aplicacao.modelo.ContextoFluxoPublicoHistorico;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorHistoricoContextoFluxoPublicoPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.ContextoSolicitacaoFluxoPublico;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Busca com JDBC os contextos multiapp que podem completar solicitações públicas.
 */
@Component
public final class LocalizadorHistoricoContextoFluxoPublicoJdbcAdaptador
        implements LocalizadorHistoricoContextoFluxoPublicoPortaSaida {

    private static final String SQL_CONTEXTOS_MULTIAPP = """
            SELECT atualizado_em,
                   locale_solicitante,
                   time_zone_solicitante,
                   tipo_produto_exibicao,
                   produto_exibicao,
                   canal_exibicao,
                   empresa_exibicao,
                   ambiente_exibicao
              FROM autenticacao.cadastros_conta
             WHERE email_id = (
                    SELECT email.id
                      FROM identidade.contatos_email email
                     WHERE email.email_normalizado = :email
                     ORDER BY email.atualizado_em DESC
                     LIMIT 1
                   )
            UNION ALL
            SELECT atualizado_em,
                   locale_solicitante,
                   time_zone_solicitante,
                   tipo_produto_exibicao,
                   produto_exibicao,
                   canal_exibicao,
                   empresa_exibicao,
                   ambiente_exibicao
              FROM autenticacao.recuperacoes_senha
             WHERE email_id = (
                    SELECT email.id
                      FROM identidade.contatos_email email
                     WHERE email.email_normalizado = :email
                     ORDER BY email.atualizado_em DESC
                     LIMIT 1
                   )
             ORDER BY atualizado_em DESC
            """;

    private final NamedParameterJdbcTemplate jdbcTemplate;

    /**
     * @param jdbcTemplate executor das consultas nomeadas no banco canônico.
     */
    public LocalizadorHistoricoContextoFluxoPublicoJdbcAdaptador(
            final NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate é obrigatório");
    }

    /** {@inheritDoc} */
    @Override
    public List<ContextoFluxoPublicoHistorico> buscarPorEmail(final String emailNormalizado) {
        return jdbcTemplate.query(
                SQL_CONTEXTOS_MULTIAPP,
                new MapSqlParameterSource("email", emailNormalizado),
                this::mapear);
    }

    /**
     * Converte uma linha SQL em um contexto histórico independente de JDBC.
     *
     * @param resultado linha retornada pela consulta.
     * @param indiceLinha índice da linha retornada pelo Spring JDBC.
     * @return histórico de contexto da solicitação.
     * @throws SQLException quando a linha não puder ser lida.
     */
    private ContextoFluxoPublicoHistorico mapear(
            final ResultSet resultado, final int indiceLinha) throws SQLException {
        return new ContextoFluxoPublicoHistorico(
                resultado.getObject("atualizado_em", OffsetDateTime.class),
                new ContextoSolicitacaoFluxoPublico(
                        resultado.getString("locale_solicitante"),
                        resultado.getString("time_zone_solicitante"),
                        resultado.getString("tipo_produto_exibicao"),
                        resultado.getString("produto_exibicao"),
                        resultado.getString("canal_exibicao"),
                        resultado.getString("empresa_exibicao"),
                        resultado.getString("ambiente_exibicao")));
    }
}
