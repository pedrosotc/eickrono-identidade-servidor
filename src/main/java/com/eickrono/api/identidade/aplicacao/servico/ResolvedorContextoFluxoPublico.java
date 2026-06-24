package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.ContextoSolicitacaoFluxoPublico;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ResolvedorContextoFluxoPublico {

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

    @Autowired
    public ResolvedorContextoFluxoPublico(final NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate e obrigatorio");
    }

    public ContextoSolicitacaoFluxoPublico resolver(final String emailPrincipal,
                                                    final ContextoSolicitacaoFluxoPublico contextoAtual) {
        ContextoSolicitacaoFluxoPublico resolvido = contextoAtual == null
                ? new ContextoSolicitacaoFluxoPublico(null, null, null, null, null, null, null)
                : contextoAtual.sanitizado();
        String emailNormalizado = normalizarEmail(emailPrincipal);
        if (emailNormalizado == null) {
            return resolvido;
        }

        List<ContextoPersistido> historicos = new ArrayList<>(buscarContextosMultiapp(emailNormalizado));
        historicos.sort(Comparator.comparing(ContextoPersistido::atualizadoEm).reversed());

        for (final ContextoPersistido contextoPersistido : historicos) {
            resolvido = resolvido.mesclarFaltantes(contextoPersistido.contexto());
        }
        return resolvido;
    }

    private List<ContextoPersistido> buscarContextosMultiapp(final String emailNormalizado) {
        return jdbcTemplate.query(
                SQL_CONTEXTOS_MULTIAPP,
                new MapSqlParameterSource("email", emailNormalizado),
                (rs, rowNum) -> deLinhaContexto(rs)
        );
    }

    private ContextoPersistido deLinhaContexto(final ResultSet rs) throws SQLException {
        return new ContextoPersistido(
                rs.getObject("atualizado_em", OffsetDateTime.class),
                new ContextoSolicitacaoFluxoPublico(
                        rs.getString("locale_solicitante"),
                        rs.getString("time_zone_solicitante"),
                        rs.getString("tipo_produto_exibicao"),
                        rs.getString("produto_exibicao"),
                        rs.getString("canal_exibicao"),
                        rs.getString("empresa_exibicao"),
                        rs.getString("ambiente_exibicao")
                )
        );
    }

    private String normalizarEmail(final String emailPrincipal) {
        if (emailPrincipal == null) {
            return null;
        }
        String valor = emailPrincipal.trim().toLowerCase(Locale.ROOT);
        return valor.isEmpty() ? null : valor;
    }

    private record ContextoPersistido(
            OffsetDateTime atualizadoEm,
            ContextoSolicitacaoFluxoPublico contexto
    ) {
    }
}
