package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.dominio.modelo.FormaAcesso;
import com.eickrono.api.identidade.dominio.modelo.Pessoa;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import com.eickrono.api.identidade.dominio.modelo.TipoFormaAcesso;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provisiona a identidade raiz no modelo canônico.
 */
@Service
public class ProvisionamentoIdentidadeService {

    private static final String STATUS_IDENTIDADE_ATIVA = "ATIVA";
    private static final String STATUS_USUARIO_ATIVO = "ATIVO";
    private static final String PROVEDOR_EMAIL = "EMAIL";
    private static final String TIPO_FORMA_ACESSO_EMAIL_SENHA = "EMAIL_SENHA";
    private static final String TIPO_FORMA_ACESSO_SOCIAL = "SOCIAL";

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final HexFormat hexFormat = HexFormat.of();

    public ProvisionamentoIdentidadeService(final NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate é obrigatório");
    }

    @Transactional
    public Pessoa provisionarOuAtualizar(final Jwt jwt) {
        Objects.requireNonNull(jwt, "jwt é obrigatório");
        return provisionarOuAtualizar(
                jwt.getSubject(),
                extrairEmail(jwt),
                extrairNome(jwt),
                extrairColecao(jwt, "perfis"),
                extrairColecao(jwt, "papeis"),
                OffsetDateTime.now(),
                resolverEmailVerificado(jwt));
    }

    @Transactional
    public Pessoa provisionarOuAtualizar(final String sub,
                                         final String email,
                                         final String nome,
                                         final Set<String> perfis,
                                         final Set<String> papeis,
                                         final OffsetDateTime atualizadoEm) {
        return provisionarOuAtualizar(sub, email, nome, perfis, papeis, atualizadoEm, true);
    }

    @Transactional
    public Pessoa provisionarOuAtualizar(final String sub,
                                         final String email,
                                         final String nome,
                                         final Set<String> perfis,
                                         final Set<String> papeis,
                                         final OffsetDateTime atualizadoEm,
                                         final boolean emailVerificado) {
        return provisionarOuAtualizarInterno(sub, email, nome, perfis, papeis, atualizadoEm, emailVerificado);
    }

    @Transactional
    public Pessoa provisionarCadastroPendente(final String sub,
                                              final String email,
                                              final String nome,
                                              final OffsetDateTime atualizadoEm) {
        return provisionarOuAtualizarInterno(sub, email, nome, Set.of(), Set.of(), atualizadoEm, false);
    }

    @Transactional
    public Pessoa confirmarEmailCadastro(final String sub,
                                         final String email,
                                         final String nomeCompleto,
                                         final OffsetDateTime confirmadoEm) {
        return provisionarOuAtualizarInterno(sub, email, nomeCompleto, Set.of(), Set.of(), confirmadoEm, true);
    }

    @Transactional
    public FormaAcesso registrarFormaAcessoSocial(final Pessoa pessoa,
                                                  final String provedor,
                                                  final String identificador,
                                                  final OffsetDateTime vinculadoEm) {
        Pessoa pessoaObrigatoria = Objects.requireNonNull(pessoa, "pessoa é obrigatória");
        String subNormalizado = obrigatorio(pessoaObrigatoria.getSub(), "sub");
        String provedorNormalizado = obrigatorio(provedor, "provedor").toUpperCase(Locale.ROOT);
        String identificadorNormalizado = obrigatorio(identificador, "identificador");
        OffsetDateTime instante = Objects.requireNonNull(vinculadoEm, "vinculadoEm é obrigatório");
        UUID usuarioId = gerarUsuarioId(subNormalizado);

        Optional<UUID> usuarioExistente = buscarUsuarioIdFormaAcesso(
                TIPO_FORMA_ACESSO_SOCIAL,
                provedorNormalizado,
                identificadorNormalizado);
        if (usuarioExistente.isPresent() && !usuarioExistente.orElseThrow().equals(usuarioId)) {
            throw new IllegalStateException("Forma de acesso social já vinculada a outra pessoa");
        }

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", gerarFormaAcessoId(TIPO_FORMA_ACESSO_SOCIAL, provedorNormalizado, identificadorNormalizado))
                .addValue("usuarioId", usuarioId)
                .addValue("tipo", TIPO_FORMA_ACESSO_SOCIAL)
                .addValue("provedor", provedorNormalizado)
                .addValue("identificadorExterno", identificadorNormalizado)
                .addValue("vinculadoEm", instante);

        jdbcTemplate.update("""
                INSERT INTO autenticacao.usuarios_formas_acesso (
                    id,
                    usuario_id,
                    email_id,
                    tipo,
                    provedor,
                    identificador_externo,
                    principal,
                    verificado_em,
                    vinculado_em,
                    desvinculado_em
                )
                VALUES (
                    :id,
                    :usuarioId,
                    NULL,
                    :tipo,
                    :provedor,
                    :identificadorExterno,
                    FALSE,
                    NULL,
                    :vinculadoEm,
                    NULL
                )
                ON CONFLICT (tipo, provedor, identificador_externo) DO UPDATE
                SET usuario_id = EXCLUDED.usuario_id,
                    principal = FALSE,
                    desvinculado_em = NULL
                """, params);

        return new FormaAcesso(
                pessoaObrigatoria,
                TipoFormaAcesso.SOCIAL,
                provedorNormalizado,
                identificadorNormalizado,
                false,
                instante,
                null);
    }

    @Transactional(readOnly = true)
    public Optional<Pessoa> localizarPessoaPorSub(final String sub) {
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
                (rs, rowNum) -> new Pessoa(
                        rs.getString("sub_remoto"),
                        rs.getString("email_normalizado"),
                        rs.getString("nome_completo"),
                        Set.of(),
                        Set.of(),
                        rs.getObject("atualizado_em", OffsetDateTime.class)))
                .stream()
                .findFirst();
    }

    private Pessoa provisionarOuAtualizarInterno(final String sub,
                                                 final String email,
                                                 final String nome,
                                                 final Set<String> perfis,
                                                 final Set<String> papeis,
                                                 final OffsetDateTime atualizadoEm,
                                                 final boolean emailVerificado) {
        String subNormalizado = obrigatorio(sub, "sub");
        String emailNormalizado = obrigatorio(email, "email").toLowerCase(Locale.ROOT);
        String nomeNormalizado = normalizarNome(nome, emailNormalizado, subNormalizado);
        OffsetDateTime instante = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");

        UUID pessoaId = gerarPessoaId(subNormalizado);
        UUID emailId = gerarEmailId(emailNormalizado);
        UUID usuarioId = gerarUsuarioId(subNormalizado);

        assegurarEmailNaoPertenceAOutraPessoa(emailNormalizado, pessoaId);
        assegurarPessoa(pessoaId, nomeNormalizado, instante);
        assegurarEmail(emailId, pessoaId, emailNormalizado, instante, emailVerificado);
        assegurarUsuario(usuarioId, pessoaId, subNormalizado, instante);
        assegurarFormaEmail(usuarioId, emailId, emailNormalizado, instante, emailVerificado);

        return new Pessoa(
                subNormalizado,
                emailNormalizado,
                nomeNormalizado,
                perfis == null ? Set.of() : perfis,
                papeis == null ? Set.of() : papeis,
                instante);
    }

    private void assegurarPessoa(final UUID pessoaId, final String nomeCompleto, final OffsetDateTime agora) {
        jdbcTemplate.update("""
                INSERT INTO identidade.pessoas (
                    id,
                    nome_completo,
                    nome_exibicao,
                    tipo_pessoa,
                    status_identidade,
                    criado_em,
                    atualizado_em
                )
                VALUES (
                    :id,
                    :nomeCompleto,
                    :nomeExibicao,
                    'FISICA',
                    :statusIdentidade,
                    :agora,
                    :agora
                )
                ON CONFLICT (id) DO UPDATE
                SET nome_completo = EXCLUDED.nome_completo,
                    nome_exibicao = EXCLUDED.nome_exibicao,
                    status_identidade = EXCLUDED.status_identidade,
                    atualizado_em = EXCLUDED.atualizado_em
                """,
                new MapSqlParameterSource()
                        .addValue("id", pessoaId)
                        .addValue("nomeCompleto", nomeCompleto)
                        .addValue("nomeExibicao", nomeCompleto)
                        .addValue("statusIdentidade", STATUS_IDENTIDADE_ATIVA)
                        .addValue("agora", agora));
    }

    private void assegurarEmail(final UUID emailId,
                                final UUID pessoaId,
                                final String emailNormalizado,
                                final OffsetDateTime agora,
                                final boolean emailVerificado) {
        OffsetDateTime verificadoEm = emailVerificado ? agora : null;
        jdbcTemplate.update("""
                INSERT INTO identidade.contatos_email (
                    id,
                    pessoa_id,
                    email_normalizado,
                    principal,
                    verificado_em,
                    criado_em,
                    atualizado_em
                )
                VALUES (
                    :id,
                    :pessoaId,
                    :emailNormalizado,
                    TRUE,
                    :verificadoEm,
                    :agora,
                    :agora
                )
                ON CONFLICT (email_normalizado) DO UPDATE
                SET pessoa_id = EXCLUDED.pessoa_id,
                    principal = TRUE,
                    verificado_em = COALESCE(
                        identidade.contatos_email.verificado_em,
                        EXCLUDED.verificado_em
                    ),
                    atualizado_em = EXCLUDED.atualizado_em
                """,
                new MapSqlParameterSource()
                        .addValue("id", emailId)
                        .addValue("pessoaId", pessoaId)
                        .addValue("emailNormalizado", emailNormalizado)
                        .addValue("verificadoEm", verificadoEm)
                        .addValue("agora", agora));
    }

    private void assegurarUsuario(final UUID usuarioId,
                                  final UUID pessoaId,
                                  final String sub,
                                  final OffsetDateTime agora) {
        jdbcTemplate.update("""
                INSERT INTO autenticacao.usuarios (
                    id,
                    pessoa_id,
                    sub_remoto,
                    status_global,
                    credencial_local_habilitada,
                    ultimo_login_em,
                    criado_em,
                    atualizado_em
                )
                VALUES (
                    :id,
                    :pessoaId,
                    :sub,
                    :statusGlobal,
                    TRUE,
                    NULL,
                    :agora,
                    :agora
                )
                ON CONFLICT (sub_remoto) DO UPDATE
                SET pessoa_id = EXCLUDED.pessoa_id,
                    status_global = EXCLUDED.status_global,
                    credencial_local_habilitada = TRUE,
                    atualizado_em = EXCLUDED.atualizado_em
                """,
                new MapSqlParameterSource()
                        .addValue("id", usuarioId)
                        .addValue("pessoaId", pessoaId)
                        .addValue("sub", sub)
                        .addValue("statusGlobal", STATUS_USUARIO_ATIVO)
                        .addValue("agora", agora));
    }

    private void assegurarFormaEmail(final UUID usuarioId,
                                     final UUID emailId,
                                     final String emailNormalizado,
                                     final OffsetDateTime agora,
                                     final boolean emailVerificado) {
        Optional<UUID> usuarioExistente = buscarUsuarioIdFormaAcesso(
                TIPO_FORMA_ACESSO_EMAIL_SENHA,
                PROVEDOR_EMAIL,
                emailNormalizado);
        if (usuarioExistente.isPresent() && !usuarioExistente.orElseThrow().equals(usuarioId)) {
            throw new IllegalStateException("E-mail já vinculado a outra pessoa");
        }

        OffsetDateTime verificadoEm = emailVerificado ? agora : null;
        jdbcTemplate.update("""
                INSERT INTO autenticacao.usuarios_formas_acesso (
                    id,
                    usuario_id,
                    email_id,
                    tipo,
                    provedor,
                    identificador_externo,
                    principal,
                    verificado_em,
                    vinculado_em,
                    desvinculado_em
                )
                VALUES (
                    :id,
                    :usuarioId,
                    :emailId,
                    :tipo,
                    :provedor,
                    :identificadorExterno,
                    TRUE,
                    :verificadoEm,
                    :agora,
                    NULL
                )
                ON CONFLICT (tipo, provedor, identificador_externo) DO UPDATE
                SET usuario_id = EXCLUDED.usuario_id,
                    email_id = EXCLUDED.email_id,
                    principal = TRUE,
                    verificado_em = COALESCE(
                        autenticacao.usuarios_formas_acesso.verificado_em,
                        EXCLUDED.verificado_em
                    ),
                    desvinculado_em = NULL
                """,
                new MapSqlParameterSource()
                        .addValue("id", gerarFormaAcessoId(
                                TIPO_FORMA_ACESSO_EMAIL_SENHA,
                                PROVEDOR_EMAIL,
                                emailNormalizado))
                        .addValue("usuarioId", usuarioId)
                        .addValue("emailId", emailId)
                        .addValue("tipo", TIPO_FORMA_ACESSO_EMAIL_SENHA)
                        .addValue("provedor", PROVEDOR_EMAIL)
                        .addValue("identificadorExterno", emailNormalizado)
                        .addValue("verificadoEm", verificadoEm)
                        .addValue("agora", agora));
    }

    private void assegurarEmailNaoPertenceAOutraPessoa(final String emailNormalizado, final UUID pessoaId) {
        Optional<UUID> pessoaExistente = jdbcTemplate.query("""
                        SELECT pessoa_id
                        FROM identidade.contatos_email
                        WHERE email_normalizado = :email
                        LIMIT 1
                        """,
                new MapSqlParameterSource("email", emailNormalizado),
                (rs, rowNum) -> (UUID) rs.getObject("pessoa_id"))
                .stream()
                .findFirst();
        if (pessoaExistente.isPresent() && !pessoaExistente.orElseThrow().equals(pessoaId)) {
            throw new IllegalStateException("E-mail já vinculado a outra pessoa");
        }
    }

    private Optional<UUID> buscarUsuarioIdFormaAcesso(final String tipo,
                                                      final String provedor,
                                                      final String identificador) {
        return jdbcTemplate.query("""
                        SELECT usuario_id
                        FROM autenticacao.usuarios_formas_acesso
                        WHERE tipo = :tipo
                          AND provedor = :provedor
                          AND identificador_externo = :identificador
                          AND desvinculado_em IS NULL
                        LIMIT 1
                        """,
                new MapSqlParameterSource()
                        .addValue("tipo", tipo)
                        .addValue("provedor", provedor)
                        .addValue("identificador", identificador),
                (rs, rowNum) -> (UUID) rs.getObject("usuario_id"))
                .stream()
                .findFirst();
    }

    private String extrairEmail(final Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("JWT não contém e-mail para provisionamento");
        }
        return email;
    }

    private String extrairNome(final Jwt jwt) {
        String nome = jwt.getClaimAsString("name");
        if (nome != null && !nome.isBlank()) {
            return nome;
        }
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        if (preferredUsername != null && !preferredUsername.isBlank()) {
            return preferredUsername;
        }
        return extrairEmail(jwt);
    }

    private Set<String> extrairColecao(final Jwt jwt, final String claim) {
        Object valor = jwt.getClaims().get(claim);
        if (valor instanceof Collection<?> colecao) {
            return colecao.stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        }
        if (valor instanceof String texto && !texto.isBlank()) {
            return Set.of(texto);
        }
        return Set.of();
    }

    private boolean resolverEmailVerificado(final Jwt jwt) {
        Optional<Boolean> emailVerificado = extrairBooleano(jwt, "email_verified");
        if (emailVerificado.isPresent()) {
            return emailVerificado.get();
        }
        return extrairProvedorSocial(jwt)
                .map(ProvedorVinculoSocial::confiaEmailDoProvedor)
                .orElse(true);
    }

    private Optional<ProvedorVinculoSocial> extrairProvedorSocial(final Jwt jwt) {
        for (String claim : Set.of(
                "identity_provider",
                "identityProvider",
                "idp",
                "broker",
                "federated_identity_provider")) {
            Object valor = jwt.getClaims().get(claim);
            if (valor == null) {
                continue;
            }
            Optional<ProvedorVinculoSocial> provedor = ProvedorVinculoSocial.fromAlias(valor.toString());
            if (provedor.isPresent()) {
                return provedor;
            }
        }
        return Optional.empty();
    }

    private Optional<Boolean> extrairBooleano(final Jwt jwt, final String claim) {
        Object valor = jwt.getClaims().get(claim);
        if (valor instanceof Boolean booleano) {
            return Optional.of(booleano);
        }
        if (valor instanceof String texto && !texto.isBlank()) {
            return Optional.of(Boolean.valueOf(texto));
        }
        return Optional.empty();
    }

    private String normalizarNome(final String nome, final String email, final String sub) {
        if (nome != null && !nome.isBlank()) {
            return nome.trim();
        }
        if (email != null && !email.isBlank()) {
            return email.trim();
        }
        return sub.trim();
    }

    private String obrigatorio(final String valor, final String nomeCampo) {
        String texto = Objects.requireNonNull(valor, nomeCampo + " é obrigatório").trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nomeCampo + " é obrigatório");
        }
        return texto;
    }

    private UUID gerarUsuarioId(final String subRemoto) {
        return gerarUuidDeterministico("autenticacao.usuario:" + subRemoto);
    }

    private UUID gerarPessoaId(final String subRemoto) {
        return gerarUuidDeterministico("identidade.pessoa:" + subRemoto);
    }

    private UUID gerarEmailId(final String email) {
        return gerarUuidDeterministico("identidade.email:" + email.trim().toLowerCase(Locale.ROOT));
    }

    private UUID gerarFormaAcessoId(final String tipo, final String provedor, final String identificadorExterno) {
        return gerarUuidDeterministico("autenticacao.forma_acesso:" + tipo + ":" + provedor + ":" + identificadorExterno);
    }

    private UUID gerarUuidDeterministico(final String material) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            byte[] digest = messageDigest.digest(material.getBytes(StandardCharsets.UTF_8));
            String hex = hexFormat.formatHex(digest);
            return UUID.fromString(
                    hex.substring(0, 8) + "-"
                            + hex.substring(8, 12) + "-"
                            + hex.substring(12, 16) + "-"
                            + hex.substring(16, 20) + "-"
                            + hex.substring(20, 32)
            );
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Algoritmo MD5 não disponível para geração de UUID determinístico.", ex);
        }
    }
}
