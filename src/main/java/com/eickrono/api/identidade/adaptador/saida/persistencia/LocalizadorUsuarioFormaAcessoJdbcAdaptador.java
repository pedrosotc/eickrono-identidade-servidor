package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.aplicacao.modelo.FormaSocialCanonica;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorUsuarioFormaAcessoPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Consulta o modelo canônico de formas de acesso por meio de JDBC parametrizado.
 */
@Component
public final class LocalizadorUsuarioFormaAcessoJdbcAdaptador
        implements LocalizadorUsuarioFormaAcessoPortaSaida {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    /**
     * @param jdbcTemplate executor das consultas nomeadas no banco canônico.
     */
    public LocalizadorUsuarioFormaAcessoJdbcAdaptador(final NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate é obrigatório");
    }

    /** {@inheritDoc} */
    @Override
    public Optional<String> localizarSubPorFormaSocial(final String provedor, final String identificadorExterno) {
        if (!StringUtils.hasText(provedor) || !StringUtils.hasText(identificadorExterno)) {
            return Optional.empty();
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("provedor", provedor.trim().toUpperCase(Locale.ROOT))
                .addValue("identificadorExterno", identificadorExterno.trim());
        return jdbcTemplate.query("""
                SELECT u.sub_remoto
                FROM autenticacao.usuarios_formas_acesso ufa
                JOIN autenticacao.usuarios u
                  ON u.id = ufa.usuario_id
                WHERE ufa.tipo = 'SOCIAL'
                  AND ufa.provedor = :provedor
                  AND ufa.identificador_externo = :identificadorExterno
                  AND ufa.desvinculado_em IS NULL
                  AND u.sub_remoto IS NOT NULL
                  AND u.status_global <> 'EXCLUIDO'
                ORDER BY ufa.principal DESC,
                         ufa.vinculado_em DESC
                LIMIT 1
                """, params, (rs, rowNum) -> rs.getString("sub_remoto")).stream().findFirst();
    }

    /** {@inheritDoc} */
    @Override
    public List<FormaSocialCanonica> listarFormasSociaisPorSub(final String subRemoto) {
        if (!StringUtils.hasText(subRemoto)) {
            return List.of();
        }
        MapSqlParameterSource params = new MapSqlParameterSource("subRemoto", subRemoto.trim());
        return jdbcTemplate.query("""
                SELECT ufa.provedor,
                       ufa.identificador_externo,
                       ufa.nome_exibicao_externo,
                       ufa.url_avatar_externo,
                       ufa.vinculado_em,
                       ufa.avatar_externo_atualizado_em
                FROM autenticacao.usuarios_formas_acesso ufa
                JOIN autenticacao.usuarios u
                  ON u.id = ufa.usuario_id
                WHERE u.sub_remoto = :subRemoto
                  AND u.status_global <> 'EXCLUIDO'
                  AND ufa.tipo = 'SOCIAL'
                  AND ufa.desvinculado_em IS NULL
                ORDER BY ufa.vinculado_em DESC
                """, params, (rs, rowNum) -> {
                    String provedorValor = rs.getString("provedor");
                    String identificadorExterno = rs.getString("identificador_externo");
                    String nomeExibicaoExterno = rs.getString("nome_exibicao_externo");
                    String urlAvatarExterno = rs.getString("url_avatar_externo");
                    OffsetDateTime vinculadoEm = rs.getObject("vinculado_em", OffsetDateTime.class);
                    OffsetDateTime avatarExternoAtualizadoEm = rs.getObject(
                            "avatar_externo_atualizado_em",
                            OffsetDateTime.class);
                    return ProvedorVinculoSocial.fromAlias(provedorValor)
                            .map(provedor -> new FormaSocialCanonica(
                                    provedor,
                                    identificadorExterno,
                                    nomeExibicaoExterno,
                                    urlAvatarExterno,
                                    vinculadoEm,
                                    avatarExternoAtualizadoEm))
                            .orElse(null);
                }).stream().filter(Objects::nonNull).toList();
    }

    /** {@inheritDoc} */
    @Override
    public boolean possuiEmailSenhaPorSub(final String subRemoto) {
        if (!StringUtils.hasText(subRemoto)) {
            return false;
        }
        MapSqlParameterSource params = new MapSqlParameterSource("subRemoto", subRemoto.trim());
        Boolean resultado = jdbcTemplate.queryForObject("""
                SELECT EXISTS (
                    SELECT 1
                    FROM autenticacao.usuarios_formas_acesso ufa
                    JOIN autenticacao.usuarios u
                      ON u.id = ufa.usuario_id
                    WHERE u.sub_remoto = :subRemoto
                      AND u.status_global <> 'EXCLUIDO'
                      AND ufa.tipo = 'EMAIL_SENHA'
                      AND ufa.provedor = 'EMAIL'
                      AND ufa.desvinculado_em IS NULL
                )
                """, params, Boolean.class);
        return Boolean.TRUE.equals(resultado);
    }

    /** {@inheritDoc} */
    @Override
    public Optional<String> emailPrincipalPorSub(final String subRemoto) {
        if (!StringUtils.hasText(subRemoto)) {
            return Optional.empty();
        }
        MapSqlParameterSource params = new MapSqlParameterSource("subRemoto", subRemoto.trim());
        return jdbcTemplate.query("""
                SELECT ufa.identificador_externo
                FROM autenticacao.usuarios_formas_acesso ufa
                JOIN autenticacao.usuarios u
                  ON u.id = ufa.usuario_id
                WHERE u.sub_remoto = :subRemoto
                  AND u.status_global <> 'EXCLUIDO'
                  AND ufa.tipo = 'EMAIL_SENHA'
                  AND ufa.provedor = 'EMAIL'
                  AND ufa.desvinculado_em IS NULL
                  AND ufa.identificador_externo IS NOT NULL
                ORDER BY ufa.principal DESC,
                         ufa.verificado_em DESC NULLS LAST,
                         ufa.vinculado_em DESC
                LIMIT 1
                """, params, (rs, rowNum) -> rs.getString("identificador_externo")).stream().findFirst();
    }

    /** {@inheritDoc} */
    @Override
    public boolean emailPrincipalVerificadoPorSub(final String subRemoto) {
        if (!StringUtils.hasText(subRemoto)) {
            return true;
        }
        MapSqlParameterSource params = new MapSqlParameterSource("subRemoto", subRemoto.trim());
        Boolean resultado = jdbcTemplate.queryForObject("""
                SELECT CASE
                    WHEN NOT EXISTS (
                        SELECT 1
                        FROM autenticacao.usuarios u
                        WHERE u.sub_remoto = :subRemoto
                          AND u.status_global <> 'EXCLUIDO'
                    )
                    THEN TRUE
                    ELSE EXISTS (
                        SELECT 1
                        FROM autenticacao.usuarios_formas_acesso ufa
                        JOIN autenticacao.usuarios u
                          ON u.id = ufa.usuario_id
                        WHERE u.sub_remoto = :subRemoto
                          AND u.status_global <> 'EXCLUIDO'
                          AND ufa.tipo = 'EMAIL_SENHA'
                          AND ufa.provedor = 'EMAIL'
                          AND ufa.principal = TRUE
                          AND ufa.desvinculado_em IS NULL
                          AND ufa.verificado_em IS NOT NULL
                    )
                END
                """, params, Boolean.class);
        return Boolean.TRUE.equals(resultado);
    }

    /** {@inheritDoc} */
    @Override
    public boolean emailPrincipalVerificadoPorEmail(final String email) {
        if (!StringUtils.hasText(email)) {
            return true;
        }
        MapSqlParameterSource params = new MapSqlParameterSource(
                "email",
                email.trim().toLowerCase(Locale.ROOT)
        );
        Boolean resultado = jdbcTemplate.queryForObject("""
                SELECT CASE
                    WHEN NOT EXISTS (
                        SELECT 1
                        FROM autenticacao.usuarios_formas_acesso ufa
                        JOIN autenticacao.usuarios u
                          ON u.id = ufa.usuario_id
                        WHERE lower(ufa.identificador_externo) = :email
                          AND u.status_global <> 'EXCLUIDO'
                          AND ufa.tipo = 'EMAIL_SENHA'
                          AND ufa.provedor = 'EMAIL'
                          AND ufa.desvinculado_em IS NULL
                    )
                    THEN TRUE
                    ELSE EXISTS (
                        SELECT 1
                        FROM autenticacao.usuarios_formas_acesso ufa
                        JOIN autenticacao.usuarios u
                          ON u.id = ufa.usuario_id
                        WHERE lower(ufa.identificador_externo) = :email
                          AND u.status_global <> 'EXCLUIDO'
                          AND ufa.tipo = 'EMAIL_SENHA'
                          AND ufa.provedor = 'EMAIL'
                          AND ufa.principal = TRUE
                          AND ufa.desvinculado_em IS NULL
                          AND ufa.verificado_em IS NOT NULL
                    )
                END
                """, params, Boolean.class);
        return Boolean.TRUE.equals(resultado);
    }

}
