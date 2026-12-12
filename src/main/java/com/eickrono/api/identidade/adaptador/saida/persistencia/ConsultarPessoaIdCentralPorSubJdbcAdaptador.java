package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.aplicacao.porta.saida.ConsultarPessoaIdCentralPorSubPortaSaida;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Consulta somente o ID central da pessoa associado a um sujeito remoto ativo.
 */
@Component
public final class ConsultarPessoaIdCentralPorSubJdbcAdaptador
        implements ConsultarPessoaIdCentralPorSubPortaSaida {

    /** Executor das consultas nomeadas ao banco canônico. */
    private final NamedParameterJdbcTemplate jdbcTemplate;

    /**
     * Cria o adaptador JDBC da associação canônica.
     *
     * @param executorJdbc executor JDBC para consultas parametrizadas.
     */
    public ConsultarPessoaIdCentralPorSubJdbcAdaptador(
            final NamedParameterJdbcTemplate executorJdbc) {
        this.jdbcTemplate = Objects.requireNonNull(
                executorJdbc, "executorJdbc é obrigatório");
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Long> consultar(final String sub) {
        List<Long> ids = jdbcTemplate.query("""
                SELECT p.pessoa_id_central
                FROM autenticacao.usuarios u
                JOIN identidade.pessoas p ON p.id = u.pessoa_id
                WHERE u.sub_remoto = :sub
                  AND u.status_global = 'ATIVO'
                  AND p.status_identidade = 'ATIVA'
                LIMIT 2
                """, new MapSqlParameterSource("sub", sub),
                (rs, rowNum) -> rs.getLong("pessoa_id_central"));
        if (ids.size() > 1) {
            throw new IllegalStateException(
                    "O sujeito remoto possui mais de um vínculo canônico.");
        }
        return ids.stream().findFirst();
    }
}
