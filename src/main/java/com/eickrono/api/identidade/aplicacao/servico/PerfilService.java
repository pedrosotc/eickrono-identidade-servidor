package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.PerfilIdentidadeResultado;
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
    /**
     * Localiza o perfil de identidade associado ao subject remoto informado.
     *
     * @param sub identificador remoto do usuário.
     * @return perfil puro quando encontrado; vazio para identificador ausente
     *         ou sem correspondência.
     */
    public Optional<PerfilIdentidadeResultado> buscarPorSub(String sub) {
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
                (rs, rowNum) -> new PerfilIdentidadeResultado(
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
    /**
     * Provisiona a identidade do JWT e devolve o perfil resultante.
     *
     * @param jwt token autenticado usado para provisionar e localizar o perfil.
     * @return dados puros do perfil provisionado.
     * @throws IllegalStateException quando o perfil não puder ser lido após o
     *         provisionamento concluído.
     */
    public PerfilIdentidadeResultado buscarOuProvisionar(Jwt jwt) {
        provisionamentoIdentidadeService.provisionarOuAtualizar(jwt);
        return buscarPorSub(jwt.getSubject())
                .orElseThrow(() -> new IllegalStateException("Perfil não encontrado após provisionamento controlado"));
    }
}
