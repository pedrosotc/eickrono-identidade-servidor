package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.apresentacao.dto.PerfilDto;
import java.util.Optional;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Operações relacionadas ao perfil do usuário autenticado.
 */
@Service
public class PerfilService {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ProvisionamentoIdentidadeService provisionamentoIdentidadeService;

    public PerfilService(NamedParameterJdbcTemplate jdbcTemplate,
                         ProvisionamentoIdentidadeService provisionamentoIdentidadeService) {
        this.jdbcTemplate = jdbcTemplate;
        this.provisionamentoIdentidadeService = provisionamentoIdentidadeService;
    }

    @Transactional(readOnly = true)
    public Optional<PerfilDto> buscarPorSub(String sub) {
        if (sub == null || sub.isBlank()) {
            return Optional.empty();
        }
        return jdbcTemplate.query("""
                        SELECT u.sub_remoto,
                               ce.email_normalizado,
                               p.nome_completo,
                               p.atualizado_em
                        FROM autenticacao.usuarios u
                        JOIN identidade.pessoas p ON p.id = u.pessoa_id
                        LEFT JOIN identidade.contatos_email ce
                               ON ce.pessoa_id = p.id
                              AND ce.principal IS TRUE
                        WHERE u.sub_remoto = :sub
                        LIMIT 1
                        """,
                new MapSqlParameterSource("sub", sub.trim()),
                (rs, rowNum) -> new PerfilDto(
                        rs.getString("sub_remoto"),
                        rs.getString("email_normalizado"),
                        rs.getString("nome_completo"),
                        Set.of(),
                        Set.of(),
                        rs.getObject("atualizado_em", java.time.OffsetDateTime.class)))
                .stream()
                .findFirst();
    }

    @Transactional
    public PerfilDto buscarOuProvisionar(Jwt jwt) {
        provisionamentoIdentidadeService.provisionarOuAtualizar(jwt);
        return buscarPorSub(jwt.getSubject())
                .orElseThrow(() -> new IllegalStateException("Perfil não encontrado após provisionamento controlado"));
    }
}
