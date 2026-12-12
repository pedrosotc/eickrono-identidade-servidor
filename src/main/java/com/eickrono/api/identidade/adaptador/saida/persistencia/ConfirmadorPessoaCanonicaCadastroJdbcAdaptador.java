package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.aplicacao.modelo.PessoaCanonicaConfirmada;
import com.eickrono.api.identidade.aplicacao.porta.saida.ConfirmadorPessoaCanonicaCadastroPortaSaida;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Confirma o cadastro no modelo canônico por meio de comandos JDBC parametrizados.
 */
@Component
public final class ConfirmadorPessoaCanonicaCadastroJdbcAdaptador
        implements ConfirmadorPessoaCanonicaCadastroPortaSaida {

    private static final String STATUS_IDENTIDADE_ATIVA = "ATIVA";
    private static final String STATUS_USUARIO_ATIVO = "ATIVO";
    private static final String TIPO_FORMA_ACESSO_EMAIL_SENHA = "EMAIL_SENHA";
    private static final String PROVEDOR_EMAIL = "EMAIL";

    private final NamedParameterJdbcTemplate jdbcTemplate;
    /** Mantém pessoa, usuário e e-mail principal em uma única transação. */
    private final TransactionTemplate transacao;
    private final HexFormat hexFormat = HexFormat.of();

    /**
     * @param executorJdbc executor de consultas e comandos SQL nomeados.
     * @param transactionManager gerenciador da transação canônica de cadastro.
     */
    public ConfirmadorPessoaCanonicaCadastroJdbcAdaptador(
            final NamedParameterJdbcTemplate executorJdbc,
            final PlatformTransactionManager transactionManager) {
        this.jdbcTemplate = Objects.requireNonNull(
                executorJdbc, "executorJdbc é obrigatório");
        this.transacao = new TransactionTemplate(
                Objects.requireNonNull(
                        transactionManager, "transactionManager obrigatório"));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PessoaCanonicaConfirmada confirmarEmailCadastro(
            final String sub,
            final String email,
            final String nomeCompleto,
            final OffsetDateTime confirmadoEm) {
        return transacao.execute(status -> confirmarEmailCadastroNaTransacao(
                sub, email, nomeCompleto, confirmadoEm));
    }

    /**
     * Persiste o cadastro e seu endereço principal de e-mail na mesma
     * transação.
     *
     * @param sub subject remoto da conta confirmada.
     * @param email endereço principal confirmado.
     * @param nomeCompleto nome completo informado, quando disponível.
     * @param confirmadoEm instante da confirmação.
     * @return pessoa canônica com a referência central.
     */
    private PessoaCanonicaConfirmada confirmarEmailCadastroNaTransacao(
            final String sub,
            final String email,
            final String nomeCompleto,
            final OffsetDateTime confirmadoEm) {
        String subNormalizado = obrigatorio(sub, "sub");
        String emailNormalizado = obrigatorio(email, "email")
                .toLowerCase(Locale.ROOT);
        OffsetDateTime agora = Objects.requireNonNull(
                confirmadoEm, "confirmadoEm é obrigatório");
        String nomeNormalizado = normalizarNome(
                nomeCompleto, emailNormalizado, subNormalizado);

        UUID pessoaId = gerarPessoaId(subNormalizado);
        UUID emailId = gerarEmailId(emailNormalizado);
        UUID usuarioId = gerarUsuarioId(subNormalizado);

        assegurarPessoa(pessoaId, nomeNormalizado, agora);
        assegurarEmail(emailId, pessoaId, emailNormalizado, agora);
        assegurarUsuario(usuarioId, pessoaId, subNormalizado, agora);
        assegurarFormaEmail(usuarioId, emailId, emailNormalizado, agora);

        Long pessoaIdCentral = buscarPessoaIdCentral(pessoaId);
        return new PessoaCanonicaConfirmada(
                pessoaIdCentral, subNormalizado, emailNormalizado);
    }

    private void assegurarPessoa(final UUID pessoaId, final String nomeCompleto, final OffsetDateTime agora) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", pessoaId)
                .addValue("nomeCompleto", nomeCompleto)
                .addValue("nomeExibicao", nomeCompleto)
                .addValue("statusIdentidade", STATUS_IDENTIDADE_ATIVA)
                .addValue("agora", agora);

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
                """, params);
    }

    private void assegurarEmail(final UUID emailId,
                                final UUID pessoaId,
                                final String emailNormalizado,
                                final OffsetDateTime confirmadoEm) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", emailId)
                .addValue("pessoaId", pessoaId)
                .addValue("emailNormalizado", emailNormalizado)
                .addValue("confirmadoEm", confirmadoEm);

        jdbcTemplate.update("""
                UPDATE identidade.contatos_email
                SET principal = FALSE, atualizado_em = :confirmadoEm
                WHERE pessoa_id = :pessoaId
                  AND principal IS TRUE
                  AND email_normalizado <> :emailNormalizado
                """, params);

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
                    :confirmadoEm,
                    :confirmadoEm,
                    :confirmadoEm
                )
                ON CONFLICT (email_normalizado) DO UPDATE
                SET pessoa_id = EXCLUDED.pessoa_id,
                    principal = TRUE,
                    verificado_em = COALESCE(
                        identidade.contatos_email.verificado_em,
                        EXCLUDED.verificado_em
                    ),
                    atualizado_em = EXCLUDED.atualizado_em
                """, params);
    }

    private void assegurarUsuario(final UUID usuarioId,
                                  final UUID pessoaId,
                                  final String sub,
                                  final OffsetDateTime confirmadoEm) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", usuarioId)
                .addValue("pessoaId", pessoaId)
                .addValue("sub", sub)
                .addValue("statusGlobal", STATUS_USUARIO_ATIVO)
                .addValue("confirmadoEm", confirmadoEm);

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
                    :confirmadoEm,
                    :confirmadoEm
                )
                ON CONFLICT (sub_remoto) DO UPDATE
                SET pessoa_id = EXCLUDED.pessoa_id,
                    status_global = EXCLUDED.status_global,
                    credencial_local_habilitada = TRUE,
                    atualizado_em = EXCLUDED.atualizado_em
                """, params);
    }

    private void assegurarFormaEmail(final UUID usuarioId,
                                     final UUID emailId,
                                     final String emailNormalizado,
                                     final OffsetDateTime confirmadoEm) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", gerarFormaAcessoId(TIPO_FORMA_ACESSO_EMAIL_SENHA, PROVEDOR_EMAIL, emailNormalizado))
                .addValue("usuarioId", usuarioId)
                .addValue("emailId", emailId)
                .addValue("tipo", TIPO_FORMA_ACESSO_EMAIL_SENHA)
                .addValue("provedor", PROVEDOR_EMAIL)
                .addValue("identificadorExterno", emailNormalizado)
                .addValue("confirmadoEm", confirmadoEm);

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
                    :confirmadoEm,
                    :confirmadoEm,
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
                """, params);
    }

    private Long buscarPessoaIdCentral(final UUID pessoaId) {
        return jdbcTemplate.queryForObject("""
                SELECT pessoa_id_central
                FROM identidade.pessoas
                WHERE id = :pessoaId
                """, new MapSqlParameterSource("pessoaId", pessoaId), Long.class);
    }

    private String normalizarNome(final String nomeCompleto, final String email, final String sub) {
        if (nomeCompleto != null && !nomeCompleto.isBlank()) {
            return nomeCompleto.trim();
        }
        if (email != null && !email.isBlank()) {
            return email.trim();
        }
        return sub.trim();
    }

    private String obrigatorio(final String valor, final String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório");
        }
        return valor.trim();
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
