package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.aplicacao.modelo.DispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.modelo.TokenDispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.porta.saida.DispositivoCanonicoPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import com.eickrono.api.identidade.dominio.modelo.CodigoVerificacao;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusCodigoVerificacao;
import com.eickrono.api.identidade.dominio.modelo.StatusDispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TipoEventoOfflineDispositivo;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Implementa a porta do modelo canônico de dispositivos com JDBC
 * parametrizado.
 *
 * <p>As estruturas físicas de usuários, dispositivos e tokens pertencem a este
 * adaptador, mantendo a aplicação independente do banco de dados.</p>
 */
@Component
public final class DispositivoCanonicoJdbcAdaptador implements DispositivoCanonicoPortaSaida {

    private static final String CLIENTE_PADRAO_CODIGO = "eickrono-thimisu-app";
    private static final String CLIENTE_PADRAO_NOME = "Eickrono Thimisu App";
    private static final String CLIENTE_PADRAO_TIPO = "APP_MOVEL";
    private static final String STATUS_USUARIO_ATIVO = "ATIVO";
    private static final String STATUS_VINCULO_ATIVO = "ATIVO";
    private static final String TIPO_FORMA_ACESSO_EMAIL_SENHA = "EMAIL_SENHA";
    private static final String PROVEDOR_EMAIL = "EMAIL";

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final HexFormat hexFormat = HexFormat.of();

    /**
     * Cria o adaptador com o executor JDBC da infraestrutura.
     *
     * @param jdbcTemplate executor de consultas e comandos parametrizados.
     */
    public DispositivoCanonicoJdbcAdaptador(final NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate é obrigatório");
    }

    @Override
    public void salvarRegistro(final RegistroDispositivo registro) {
        Objects.requireNonNull(registro, "registro é obrigatório");
        Long clienteEcossistemaId = assegurarClientePadrao(registro.getCriadoEm());
        UUID usuarioId = registro.getUsuarioSub()
                .map(sub -> assegurarUsuarioAtivo(
                        sub,
                        registro.getEmail(),
                        registro.getCriadoEm(),
                        registro.getConfirmadoEm().orElse(registro.getCriadoEm()),
                        clienteEcossistemaId,
                        null,
                        registro.getConfirmadoEm().orElse(null)))
                .orElse(null);
        UUID pessoaId = registro.getUsuarioSub().map(this::gerarPessoaId).orElse(null);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", registro.getId())
                .addValue("usuarioId", usuarioId)
                .addValue("pessoaId", pessoaId)
                .addValue("clienteEcossistemaId", clienteEcossistemaId)
                .addValue("sistemaOrigemId", null)
                .addValue("cadastroId", null)
                .addValue("emailId", gerarEmailId(registro.getEmail()))
                .addValue("telefoneId", registro.getTelefone().flatMap(this::gerarTelefoneId).orElse(null))
                .addValue("emailNormalizado", registro.getEmail())
                .addValue("telefoneNormalizado", registro.getTelefone().orElse(null))
                .addValue("fingerprint", registro.getFingerprint())
                .addValue("plataforma", registro.getPlataforma())
                .addValue("versaoApp", registro.getVersaoAplicativo().orElse(null))
                .addValue("chavePublica", registro.getChavePublica().orElse(null))
                .addValue("status", registro.getStatus().name())
                .addValue("criadoEm", registro.getCriadoEm())
                .addValue("expiraEm", registro.getExpiraEm())
                .addValue("confirmadoEm", registro.getConfirmadoEm().orElse(null))
                .addValue("encerradoEm", registro.getCanceladoEm().orElse(null))
                .addValue("reenvios", registro.getReenvios());

        jdbcTemplate.update("""
                INSERT INTO dispositivos.registros_dispositivo (
                    id,
                    usuario_id,
                    pessoa_id,
                    cliente_ecossistema_id,
                    sistema_origem_id,
                    cadastro_id,
                    email_id,
                    telefone_id,
                    email_normalizado,
                    telefone_normalizado,
                    fingerprint,
                    plataforma,
                    versao_app,
                    chave_publica,
                    status,
                    criado_em,
                    expira_em,
                    confirmado_em,
                    encerrado_em,
                    reenvios
                )
                VALUES (
                    :id,
                    :usuarioId,
                    :pessoaId,
                    :clienteEcossistemaId,
                    :sistemaOrigemId,
                    :cadastroId,
                    :emailId,
                    :telefoneId,
                    :emailNormalizado,
                    :telefoneNormalizado,
                    :fingerprint,
                    :plataforma,
                    :versaoApp,
                    :chavePublica,
                    :status,
                    :criadoEm,
                    :expiraEm,
                    :confirmadoEm,
                    :encerradoEm,
                    :reenvios
                )
                ON CONFLICT (id) DO UPDATE
                SET usuario_id = EXCLUDED.usuario_id,
                    pessoa_id = EXCLUDED.pessoa_id,
                    cliente_ecossistema_id = EXCLUDED.cliente_ecossistema_id,
                    sistema_origem_id = EXCLUDED.sistema_origem_id,
                    cadastro_id = EXCLUDED.cadastro_id,
                    email_id = EXCLUDED.email_id,
                    telefone_id = EXCLUDED.telefone_id,
                    email_normalizado = EXCLUDED.email_normalizado,
                    telefone_normalizado = EXCLUDED.telefone_normalizado,
                    fingerprint = EXCLUDED.fingerprint,
                    plataforma = EXCLUDED.plataforma,
                    versao_app = EXCLUDED.versao_app,
                    chave_publica = EXCLUDED.chave_publica,
                    status = EXCLUDED.status,
                    expira_em = EXCLUDED.expira_em,
                    confirmado_em = EXCLUDED.confirmado_em,
                    encerrado_em = EXCLUDED.encerrado_em,
                    reenvios = EXCLUDED.reenvios
                """, params);

        registro.getCodigos().forEach(codigo -> salvarCodigo(registro, codigo));
    }

    @Override
    public Optional<RegistroDispositivo> buscarRegistro(final UUID id) {
        if (id == null) {
            return Optional.empty();
        }
        MapSqlParameterSource params = new MapSqlParameterSource("id", id);
        Optional<RegistroDispositivo> registro = jdbcTemplate.query("""
                SELECT rd.id,
                       u.sub_remoto,
                       COALESCE(p.pessoa_id_central, pu.pessoa_id_central) AS pessoa_id_perfil,
                       COALESCE(rd.email_normalizado, ce.email_normalizado) AS email,
                       COALESCE(rd.telefone_normalizado, ct.telefone_normalizado) AS telefone,
                       rd.fingerprint,
                       rd.plataforma,
                       rd.versao_app,
                       rd.chave_publica,
                       rd.status,
                       rd.criado_em,
                       rd.expira_em,
                       rd.confirmado_em,
                       rd.encerrado_em,
                       rd.reenvios
                FROM dispositivos.registros_dispositivo rd
                LEFT JOIN autenticacao.usuarios u
                  ON u.id = rd.usuario_id
                LEFT JOIN identidade.pessoas p
                  ON p.id = rd.pessoa_id
                LEFT JOIN identidade.pessoas pu
                  ON pu.id = u.pessoa_id
                LEFT JOIN identidade.contatos_email ce
                  ON ce.id = rd.email_id
                LEFT JOIN identidade.contatos_telefone ct
                  ON ct.id = rd.telefone_id
                WHERE rd.id = :id
                """, params, (rs, rowNum) -> new RegistroDispositivo(
                        rs.getObject("id", UUID.class),
                        rs.getString("sub_remoto"),
                        rs.getObject("pessoa_id_perfil", Long.class),
                        rs.getString("email"),
                        rs.getString("telefone"),
                        rs.getString("fingerprint"),
                        rs.getString("plataforma"),
                        rs.getString("versao_app"),
                        rs.getString("chave_publica"),
                        StatusRegistroDispositivo.valueOf(rs.getString("status")),
                        rs.getObject("criado_em", OffsetDateTime.class),
                        rs.getObject("expira_em", OffsetDateTime.class),
                        rs.getObject("confirmado_em", OffsetDateTime.class),
                        rs.getObject("encerrado_em", OffsetDateTime.class),
                        rs.getInt("reenvios")
                )).stream().findFirst();

        registro.ifPresent(registroDispositivo -> listarCodigos(id, registroDispositivo)
                .forEach(registroDispositivo::adicionarCodigo));
        return registro;
    }

    @Override
    public List<RegistroDispositivo> listarRegistrosPendentesExpirados(final OffsetDateTime agora) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("status", StatusRegistroDispositivo.PENDENTE.name())
                .addValue("agora", agora);
        return jdbcTemplate.query("""
                SELECT id
                FROM dispositivos.registros_dispositivo
                WHERE status = :status
                  AND expira_em < :agora
                """, params, (rs, rowNum) -> rs.getObject("id", UUID.class))
                .stream()
                .map(this::buscarRegistro)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public DispositivoCanonico garantirDispositivo(final String usuarioSub,
                                                   final Long pessoaIdPerfil,
                                                   final RegistroDispositivo registro) {
        String subObrigatorio = Objects.requireNonNull(usuarioSub, "usuarioSub é obrigatório");
        RegistroDispositivo registroObrigatorio = Objects.requireNonNull(registro, "registro é obrigatório");
        OffsetDateTime atualizadoEm = registroObrigatorio.getConfirmadoEm().orElse(registroObrigatorio.getCriadoEm());
        Long clienteEcossistemaId = assegurarClientePadrao(atualizadoEm);
        UUID usuarioId = assegurarUsuarioAtivo(
                subObrigatorio,
                registroObrigatorio.getEmail(),
                registroObrigatorio.getCriadoEm(),
                atualizadoEm,
                clienteEcossistemaId,
                null,
                atualizadoEm);
        UUID dispositivoId = gerarDispositivoConfiavelId(subObrigatorio, clienteEcossistemaId, registroObrigatorio.getFingerprint());

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", dispositivoId)
                .addValue("usuarioId", usuarioId)
                .addValue("clienteEcossistemaId", clienteEcossistemaId)
                .addValue("fingerprint", registroObrigatorio.getFingerprint())
                .addValue("plataforma", registroObrigatorio.getPlataforma())
                .addValue("versaoAppAtual", registroObrigatorio.getVersaoAplicativo().orElse(null))
                .addValue("chavePublicaAtual", registroObrigatorio.getChavePublica().orElse(null))
                .addValue("status", StatusDispositivoIdentidade.ATIVO.name())
                .addValue("criadoEm", registroObrigatorio.getCriadoEm())
                .addValue("atualizadoEm", atualizadoEm)
                .addValue("ultimoTokenEmitidoEm", null);

        jdbcTemplate.update("""
                INSERT INTO dispositivos.dispositivos_confiaveis (
                    id,
                    usuario_id,
                    cliente_ecossistema_id,
                    fingerprint,
                    plataforma,
                    versao_app_atual,
                    chave_publica_atual,
                    status,
                    criado_em,
                    atualizado_em,
                    ultimo_token_emitido_em
                )
                VALUES (
                    :id,
                    :usuarioId,
                    :clienteEcossistemaId,
                    :fingerprint,
                    :plataforma,
                    :versaoAppAtual,
                    :chavePublicaAtual,
                    :status,
                    :criadoEm,
                    :atualizadoEm,
                    :ultimoTokenEmitidoEm
                )
                ON CONFLICT (usuario_id, cliente_ecossistema_id, fingerprint) DO UPDATE
                SET plataforma = EXCLUDED.plataforma,
                    versao_app_atual = EXCLUDED.versao_app_atual,
                    chave_publica_atual = EXCLUDED.chave_publica_atual,
                    status = EXCLUDED.status,
                    atualizado_em = EXCLUDED.atualizado_em
                """, params);

        return buscarDispositivoPorUsuarioEFingerprint(subObrigatorio, registroObrigatorio.getFingerprint())
                .orElseThrow(() -> new IllegalStateException("Dispositivo canônico não encontrado após persistência."));
    }

    @Override
    public Optional<DispositivoCanonico> buscarDispositivoPorUsuarioEFingerprint(final String usuarioSub,
                                                                                 final String fingerprint) {
        if (usuarioSub == null || usuarioSub.isBlank() || fingerprint == null || fingerprint.isBlank()) {
            return Optional.empty();
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("usuarioSub", usuarioSub.trim())
                .addValue("fingerprint", fingerprint.trim());
        return jdbcTemplate.query("""
                SELECT dc.id,
                       dc.usuario_id,
                       u.sub_remoto,
                       dc.cliente_ecossistema_id,
                       dc.fingerprint,
                       dc.plataforma,
                       dc.versao_app_atual,
                       dc.chave_publica_atual,
                       dc.status,
                       dc.criado_em,
                       dc.atualizado_em,
                       dc.ultimo_token_emitido_em
                FROM dispositivos.dispositivos_confiaveis dc
                JOIN autenticacao.usuarios u
                  ON u.id = dc.usuario_id
                WHERE u.sub_remoto = :usuarioSub
                  AND dc.fingerprint = :fingerprint
                ORDER BY dc.atualizado_em DESC
                LIMIT 1
                """, params, (rs, rowNum) -> mapearDispositivo(rs)).stream().findFirst();
    }

    @Override
    public Optional<DispositivoCanonico> buscarDispositivo(final UUID id) {
        if (id == null) {
            return Optional.empty();
        }
        MapSqlParameterSource params = new MapSqlParameterSource("id", id);
        return jdbcTemplate.query("""
                SELECT dc.id,
                       dc.usuario_id,
                       u.sub_remoto,
                       dc.cliente_ecossistema_id,
                       dc.fingerprint,
                       dc.plataforma,
                       dc.versao_app_atual,
                       dc.chave_publica_atual,
                       dc.status,
                       dc.criado_em,
                       dc.atualizado_em,
                       dc.ultimo_token_emitido_em
                FROM dispositivos.dispositivos_confiaveis dc
                JOIN autenticacao.usuarios u
                  ON u.id = dc.usuario_id
                WHERE dc.id = :id
                """, params, (rs, rowNum) -> mapearDispositivo(rs)).stream().findFirst();
    }

    @Override
    public void revogarTokensAtivos(final String usuarioSub,
                                    final MotivoRevogacaoToken motivo,
                                    final OffsetDateTime agora) {
        if (usuarioSub == null || usuarioSub.isBlank()) {
            return;
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("usuarioSub", usuarioSub.trim())
                .addValue("statusAtivo", StatusTokenDispositivo.ATIVO.name())
                .addValue("statusRevogado", StatusTokenDispositivo.REVOGADO.name())
                .addValue("motivo", motivo.name())
                .addValue("agora", agora);
        jdbcTemplate.update("""
                UPDATE dispositivos.tokens_dispositivo td
                SET status = :statusRevogado,
                    revogado_em = :agora,
                    motivo_revogacao = :motivo
                FROM dispositivos.dispositivos_confiaveis dc
                JOIN autenticacao.usuarios u
                  ON u.id = dc.usuario_id
                WHERE td.dispositivo_id = dc.id
                  AND u.sub_remoto = :usuarioSub
                  AND td.status = :statusAtivo
                """, params);
    }

    @Override
    public TokenDispositivoCanonico emitirToken(final RegistroDispositivo registro,
                                                final DispositivoCanonico dispositivo,
                                                final String tokenHash,
                                                final OffsetDateTime emitidoEm,
                                                final OffsetDateTime expiraEm) {
        Objects.requireNonNull(registro, "registro é obrigatório");
        Objects.requireNonNull(dispositivo, "dispositivo é obrigatório");
        UUID tokenId = UUID.randomUUID();
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", tokenId)
                .addValue("dispositivoId", dispositivo.id())
                .addValue("registroDispositivoId", registro.getId())
                .addValue("tokenHash", tokenHash)
                .addValue("status", StatusTokenDispositivo.ATIVO.name())
                .addValue("emitidoEm", emitidoEm)
                .addValue("expiraEm", expiraEm)
                .addValue("revogadoEm", null)
                .addValue("motivoRevogacao", null);
        jdbcTemplate.update("""
                INSERT INTO dispositivos.tokens_dispositivo (
                    id,
                    dispositivo_id,
                    registro_dispositivo_id,
                    token_hash,
                    status,
                    emitido_em,
                    expira_em,
                    revogado_em,
                    motivo_revogacao
                )
                VALUES (
                    :id,
                    :dispositivoId,
                    :registroDispositivoId,
                    :tokenHash,
                    :status,
                    :emitidoEm,
                    :expiraEm,
                    :revogadoEm,
                    :motivoRevogacao
                )
                """, params);
        registrarTokenEmitido(dispositivo.id(), emitidoEm);
        return buscarTokenPorId(tokenId)
                .orElseThrow(() -> new IllegalStateException("Token canônico não encontrado após persistência."));
    }

    @Override
    public Optional<TokenDispositivoCanonico> buscarTokenPorUsuarioHash(final String usuarioSub, final String hash) {
        if (usuarioSub == null || usuarioSub.isBlank() || hash == null || hash.isBlank()) {
            return Optional.empty();
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("usuarioSub", usuarioSub.trim())
                .addValue("hash", hash);
        return jdbcTemplate.query(sqlToken("""
                WHERE u.sub_remoto = :usuarioSub
                  AND td.token_hash = :hash
                """), params, (rs, rowNum) -> mapearToken(rs)).stream().findFirst();
    }

    @Override
    public Optional<TokenDispositivoCanonico> buscarTokenPorUsuarioHashEStatus(final String usuarioSub,
                                                                                final String hash,
                                                                                final StatusTokenDispositivo status) {
        if (status == null) {
            return buscarTokenPorUsuarioHash(usuarioSub, hash);
        }
        if (usuarioSub == null || usuarioSub.isBlank() || hash == null || hash.isBlank()) {
            return Optional.empty();
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("usuarioSub", usuarioSub.trim())
                .addValue("hash", hash)
                .addValue("status", status.name());
        return jdbcTemplate.query(sqlToken("""
                WHERE u.sub_remoto = :usuarioSub
                  AND td.token_hash = :hash
                  AND td.status = :status
                """), params, (rs, rowNum) -> mapearToken(rs)).stream().findFirst();
    }

    @Override
    public Optional<TokenDispositivoCanonico> buscarTokenPorHash(final String hash) {
        if (hash == null || hash.isBlank()) {
            return Optional.empty();
        }
        MapSqlParameterSource params = new MapSqlParameterSource("hash", hash);
        return jdbcTemplate.query(sqlToken("""
                WHERE td.token_hash = :hash
                """), params, (rs, rowNum) -> mapearToken(rs)).stream().findFirst();
    }

    @Override
    public void revogarToken(final TokenDispositivoCanonico token,
                             final MotivoRevogacaoToken motivo,
                             final OffsetDateTime agora) {
        Objects.requireNonNull(token, "token é obrigatório");
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", token.id())
                .addValue("status", StatusTokenDispositivo.REVOGADO.name())
                .addValue("motivo", motivo.name())
                .addValue("agora", agora);
        jdbcTemplate.update("""
                UPDATE dispositivos.tokens_dispositivo
                SET status = :status,
                    revogado_em = :agora,
                    motivo_revogacao = :motivo
                WHERE id = :id
                """, params);
    }

    @Override
    public void registrarEventoOffline(final String usuarioSub,
                                       final TokenDispositivoCanonico token,
                                       final DispositivoCanonico dispositivo,
                                       final TipoEventoOfflineDispositivo tipo,
                                       final String detalhes,
                                       final OffsetDateTime ocorridoEm,
                                       final OffsetDateTime registradoEm) {
        Objects.requireNonNull(usuarioSub, "usuarioSub é obrigatório");
        Objects.requireNonNull(token, "token é obrigatório");
        Objects.requireNonNull(dispositivo, "dispositivo é obrigatório");
        Objects.requireNonNull(tipo, "tipo é obrigatório");
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", UUID.randomUUID())
                .addValue("dispositivoId", dispositivo.id())
                .addValue("tokenDispositivoId", token.id())
                .addValue("usuarioId", token.usuarioId())
                .addValue("clienteEcossistemaId", dispositivo.clienteEcossistemaId())
                .addValue("tipoEvento", tipo.name())
                .addValue("detalhes", detalhes)
                .addValue("ocorridoEm", ocorridoEm)
                .addValue("registradoEm", registradoEm);
        jdbcTemplate.update("""
                INSERT INTO dispositivos.eventos_offline_dispositivo (
                    id,
                    dispositivo_id,
                    token_dispositivo_id,
                    usuario_id,
                    cliente_ecossistema_id,
                    tipo_evento,
                    detalhes,
                    ocorrido_em,
                    registrado_em
                )
                VALUES (
                    :id,
                    :dispositivoId,
                    :tokenDispositivoId,
                    :usuarioId,
                    :clienteEcossistemaId,
                    :tipoEvento,
                    :detalhes,
                    :ocorridoEm,
                    :registradoEm
                )
                """, params);
    }

    private List<CodigoVerificacao> listarCodigos(final UUID registroId, final RegistroDispositivo registro) {
        MapSqlParameterSource params = new MapSqlParameterSource("registroId", registroId);
        return jdbcTemplate.query("""
                SELECT cvd.id,
                       cvd.canal,
                       COALESCE(cvd.destino, ce.email_normalizado, ct.telefone_normalizado) AS destino,
                       cvd.codigo_hash,
                       cvd.tentativas,
                       cvd.tentativas_maximas,
                       cvd.reenvios,
                       cvd.reenvios_maximos,
                       cvd.status,
                       cvd.enviado_em,
                       cvd.confirmado_em,
                       cvd.expira_em
                FROM dispositivos.codigos_verificacao_dispositivo cvd
                LEFT JOIN identidade.contatos_email ce
                  ON ce.id = cvd.email_id
                LEFT JOIN identidade.contatos_telefone ct
                  ON ct.id = cvd.telefone_id
                WHERE cvd.registro_dispositivo_id = :registroId
                """, params, (rs, rowNum) -> new CodigoVerificacao(
                        rs.getObject("id", UUID.class),
                        CanalVerificacao.valueOf(rs.getString("canal")),
                        rs.getString("destino"),
                        rs.getString("codigo_hash"),
                        rs.getInt("tentativas"),
                        rs.getInt("tentativas_maximas"),
                        rs.getInt("reenvios"),
                        rs.getInt("reenvios_maximos"),
                        StatusCodigoVerificacao.valueOf(rs.getString("status")),
                        rs.getObject("enviado_em", OffsetDateTime.class),
                        rs.getObject("confirmado_em", OffsetDateTime.class),
                        rs.getObject("expira_em", OffsetDateTime.class)
                ));
    }

    private void salvarCodigo(final RegistroDispositivo registro, final CodigoVerificacao codigo) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", codigo.getId())
                .addValue("registroDispositivoId", registro.getId())
                .addValue("canal", codigo.getCanal().name())
                .addValue("emailId", codigo.getCanal() == CanalVerificacao.EMAIL
                        ? gerarEmailId(codigo.getDestino())
                        : null)
                .addValue("telefoneId", codigo.getCanal() == CanalVerificacao.SMS
                        ? gerarTelefoneId(codigo.getDestino()).orElse(null)
                        : null)
                .addValue("destino", codigo.getDestino())
                .addValue("codigoHash", codigo.getCodigoHash())
                .addValue("tentativas", codigo.getTentativas())
                .addValue("tentativasMaximas", codigo.getTentativasMaximas())
                .addValue("reenvios", codigo.getReenvios())
                .addValue("reenviosMaximos", codigo.getReenviosMaximos())
                .addValue("status", codigo.getStatus().name())
                .addValue("enviadoEm", codigo.getEnviadoEm().orElse(null))
                .addValue("confirmadoEm", codigo.getConfirmadoEm().orElse(null))
                .addValue("expiraEm", codigo.getExpiraEm());
        jdbcTemplate.update("""
                INSERT INTO dispositivos.codigos_verificacao_dispositivo (
                    id,
                    registro_dispositivo_id,
                    canal,
                    email_id,
                    telefone_id,
                    destino,
                    codigo_hash,
                    tentativas,
                    tentativas_maximas,
                    reenvios,
                    reenvios_maximos,
                    status,
                    enviado_em,
                    confirmado_em,
                    expira_em
                )
                VALUES (
                    :id,
                    :registroDispositivoId,
                    :canal,
                    :emailId,
                    :telefoneId,
                    :destino,
                    :codigoHash,
                    :tentativas,
                    :tentativasMaximas,
                    :reenvios,
                    :reenviosMaximos,
                    :status,
                    :enviadoEm,
                    :confirmadoEm,
                    :expiraEm
                )
                ON CONFLICT (id) DO UPDATE
                SET email_id = EXCLUDED.email_id,
                    telefone_id = EXCLUDED.telefone_id,
                    destino = EXCLUDED.destino,
                    codigo_hash = EXCLUDED.codigo_hash,
                    tentativas = EXCLUDED.tentativas,
                    tentativas_maximas = EXCLUDED.tentativas_maximas,
                    reenvios = EXCLUDED.reenvios,
                    reenvios_maximos = EXCLUDED.reenvios_maximos,
                    status = EXCLUDED.status,
                    enviado_em = EXCLUDED.enviado_em,
                    confirmado_em = EXCLUDED.confirmado_em,
                    expira_em = EXCLUDED.expira_em
                """, params);
    }

    private void registrarTokenEmitido(final UUID dispositivoId, final OffsetDateTime momento) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", dispositivoId)
                .addValue("momento", momento);
        jdbcTemplate.update("""
                UPDATE dispositivos.dispositivos_confiaveis
                SET ultimo_token_emitido_em = :momento,
                    atualizado_em = :momento
                WHERE id = :id
                """, params);
    }

    private Optional<TokenDispositivoCanonico> buscarTokenPorId(final UUID id) {
        MapSqlParameterSource params = new MapSqlParameterSource("id", id);
        return jdbcTemplate.query(sqlToken("""
                WHERE td.id = :id
                """), params, (rs, rowNum) -> mapearToken(rs)).stream().findFirst();
    }

    private String sqlToken(final String filtro) {
        return """
                SELECT td.id,
                       td.dispositivo_id,
                       td.registro_dispositivo_id,
                       dc.usuario_id,
                       u.sub_remoto,
                       td.token_hash,
                       td.status,
                       td.emitido_em,
                       td.expira_em,
                       td.revogado_em,
                       td.motivo_revogacao
                FROM dispositivos.tokens_dispositivo td
                JOIN dispositivos.dispositivos_confiaveis dc
                  ON dc.id = td.dispositivo_id
                JOIN autenticacao.usuarios u
                  ON u.id = dc.usuario_id
                """ + filtro;
    }

    private DispositivoCanonico mapearDispositivo(final java.sql.ResultSet rs) throws java.sql.SQLException {
        return new DispositivoCanonico(
                rs.getObject("id", UUID.class),
                rs.getObject("usuario_id", UUID.class),
                rs.getString("sub_remoto"),
                rs.getLong("cliente_ecossistema_id"),
                rs.getString("fingerprint"),
                rs.getString("plataforma"),
                rs.getString("versao_app_atual"),
                rs.getString("chave_publica_atual"),
                StatusDispositivoIdentidade.valueOf(rs.getString("status")),
                rs.getObject("criado_em", OffsetDateTime.class),
                rs.getObject("atualizado_em", OffsetDateTime.class),
                rs.getObject("ultimo_token_emitido_em", OffsetDateTime.class)
        );
    }

    private TokenDispositivoCanonico mapearToken(final java.sql.ResultSet rs) throws java.sql.SQLException {
        String motivo = rs.getString("motivo_revogacao");
        return new TokenDispositivoCanonico(
                rs.getObject("id", UUID.class),
                rs.getObject("dispositivo_id", UUID.class),
                rs.getObject("registro_dispositivo_id", UUID.class),
                rs.getObject("usuario_id", UUID.class),
                rs.getString("sub_remoto"),
                rs.getString("token_hash"),
                StatusTokenDispositivo.valueOf(rs.getString("status")),
                rs.getObject("emitido_em", OffsetDateTime.class),
                rs.getObject("expira_em", OffsetDateTime.class),
                rs.getObject("revogado_em", OffsetDateTime.class),
                motivo == null ? null : MotivoRevogacaoToken.valueOf(motivo)
        );
    }

    private Long assegurarClientePadrao(final OffsetDateTime momento) {
        OffsetDateTime instante = Objects.requireNonNullElseGet(momento, OffsetDateTime::now);
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("codigo", CLIENTE_PADRAO_CODIGO)
                .addValue("nome", CLIENTE_PADRAO_NOME)
                .addValue("tipo", CLIENTE_PADRAO_TIPO)
                .addValue("agora", instante);
        jdbcTemplate.update("""
                INSERT INTO catalogo.clientes_ecossistema (
                    codigo,
                    nome,
                    tipo,
                    client_id_oidc,
                    ativo,
                    criado_em,
                    atualizado_em
                )
                VALUES (
                    :codigo,
                    :nome,
                    :tipo,
                    NULL,
                    TRUE,
                    :agora,
                    :agora
                )
                ON CONFLICT (codigo) DO UPDATE
                SET nome = EXCLUDED.nome,
                    tipo = EXCLUDED.tipo,
                    ativo = TRUE,
                    atualizado_em = EXCLUDED.atualizado_em
                """, params);
        return jdbcTemplate.query("""
                SELECT id
                FROM catalogo.clientes_ecossistema
                WHERE codigo = :codigo
                """, params, rs -> rs.next() ? rs.getLong("id") : null);
    }

    private UUID assegurarUsuarioAtivo(final String subRemoto,
                                       final String emailPrincipal,
                                       final OffsetDateTime criadoEm,
                                       final OffsetDateTime atualizadoEm,
                                       final Long clienteEcossistemaId,
                                       final OffsetDateTime emailVerificadoEm,
                                       final OffsetDateTime ultimoAcessoEm) {
        if (subRemoto == null || subRemoto.isBlank()) {
            return null;
        }
        UUID usuarioId = gerarUsuarioId(subRemoto);
        UUID pessoaId = gerarPessoaId(subRemoto);
        assegurarPessoaCanonica(pessoaId, emailPrincipal, subRemoto, criadoEm, atualizadoEm);
        if (emailPrincipal != null && !emailPrincipal.isBlank()) {
            assegurarEmailCanonico(pessoaId, emailPrincipal, criadoEm, atualizadoEm, emailVerificadoEm);
        }

        MapSqlParameterSource paramsUsuario = new MapSqlParameterSource()
                .addValue("id", usuarioId)
                .addValue("pessoaId", pessoaId)
                .addValue("subRemoto", subRemoto)
                .addValue("statusGlobal", STATUS_USUARIO_ATIVO)
                .addValue("credencialLocalHabilitada", true)
                .addValue("ultimoLoginEm", null)
                .addValue("criadoEm", criadoEm)
                .addValue("atualizadoEm", atualizadoEm);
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
                    :subRemoto,
                    :statusGlobal,
                    :credencialLocalHabilitada,
                    :ultimoLoginEm,
                    :criadoEm,
                    :atualizadoEm
                )
                ON CONFLICT (sub_remoto) DO UPDATE
                SET pessoa_id = EXCLUDED.pessoa_id,
                    status_global = EXCLUDED.status_global,
                    credencial_local_habilitada = EXCLUDED.credencial_local_habilitada,
                    atualizado_em = EXCLUDED.atualizado_em
                """, paramsUsuario);

        assegurarVinculoUsuario(usuarioId, clienteEcossistemaId, criadoEm, atualizadoEm, ultimoAcessoEm, subRemoto);
        if (emailPrincipal != null && !emailPrincipal.isBlank()) {
            assegurarFormaAcessoEmail(usuarioId, emailPrincipal, criadoEm, emailVerificadoEm);
        }
        return usuarioId;
    }

    private void assegurarPessoaCanonica(final UUID pessoaId,
                                         final String emailPrincipal,
                                         final String subRemoto,
                                         final OffsetDateTime criadoEm,
                                         final OffsetDateTime atualizadoEm) {
        String nomeBase = emailPrincipal == null || emailPrincipal.isBlank()
                ? subRemoto
                : emailPrincipal.trim().toLowerCase(Locale.ROOT);
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", pessoaId)
                .addValue("nomeCompleto", nomeBase)
                .addValue("nomeExibicao", nomeBase)
                .addValue("statusIdentidade", "ATIVA")
                .addValue("criadoEm", criadoEm)
                .addValue("atualizadoEm", atualizadoEm);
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
                    :criadoEm,
                    :atualizadoEm
                )
                ON CONFLICT (id) DO UPDATE
                SET nome_completo = COALESCE(identidade.pessoas.nome_completo, EXCLUDED.nome_completo),
                    nome_exibicao = COALESCE(identidade.pessoas.nome_exibicao, EXCLUDED.nome_exibicao),
                    status_identidade = EXCLUDED.status_identidade,
                    atualizado_em = EXCLUDED.atualizado_em
                """, params);
    }

    private void assegurarEmailCanonico(final UUID pessoaId,
                                        final String emailPrincipal,
                                        final OffsetDateTime criadoEm,
                                        final OffsetDateTime atualizadoEm,
                                        final OffsetDateTime verificadoEm) {
        String emailNormalizado = emailPrincipal.trim().toLowerCase(Locale.ROOT);
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", gerarEmailId(emailNormalizado))
                .addValue("pessoaId", pessoaId)
                .addValue("emailNormalizado", emailNormalizado)
                .addValue("principal", true)
                .addValue("verificadoEm", verificadoEm)
                .addValue("criadoEm", criadoEm)
                .addValue("atualizadoEm", atualizadoEm);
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
                    :principal,
                    :verificadoEm,
                    :criadoEm,
                    :atualizadoEm
                )
                ON CONFLICT (email_normalizado) DO UPDATE
                SET pessoa_id = EXCLUDED.pessoa_id,
                    principal = EXCLUDED.principal,
                    verificado_em = COALESCE(
                        EXCLUDED.verificado_em,
                        identidade.contatos_email.verificado_em
                    ),
                    atualizado_em = EXCLUDED.atualizado_em
                """, params);
    }

    private void assegurarVinculoUsuario(final UUID usuarioId,
                                         final Long clienteEcossistemaId,
                                         final OffsetDateTime criadoEm,
                                         final OffsetDateTime atualizadoEm,
                                         final OffsetDateTime ultimoAcessoEm,
                                         final String subRemoto) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", gerarVinculoClienteId(subRemoto))
                .addValue("usuarioId", usuarioId)
                .addValue("clienteEcossistemaId", clienteEcossistemaId)
                .addValue("statusVinculo", STATUS_VINCULO_ATIVO)
                .addValue("identificadorPublicoCliente", null)
                .addValue("ultimoAcessoEm", ultimoAcessoEm)
                .addValue("vinculadoEm", criadoEm)
                .addValue("atualizadoEm", atualizadoEm)
                .addValue("revogadoEm", null)
                .addValue("motivoRevogacao", null);
        jdbcTemplate.update("""
                INSERT INTO autenticacao.usuarios_clientes_ecossistema (
                    id,
                    usuario_id,
                    cliente_ecossistema_id,
                    status_vinculo,
                    identificador_publico_cliente,
                    ultimo_acesso_em,
                    vinculado_em,
                    atualizado_em,
                    revogado_em,
                    motivo_revogacao
                )
                VALUES (
                    :id,
                    :usuarioId,
                    :clienteEcossistemaId,
                    :statusVinculo,
                    :identificadorPublicoCliente,
                    :ultimoAcessoEm,
                    :vinculadoEm,
                    :atualizadoEm,
                    :revogadoEm,
                    :motivoRevogacao
                )
                ON CONFLICT (usuario_id, cliente_ecossistema_id) DO UPDATE
                SET status_vinculo = EXCLUDED.status_vinculo,
                    ultimo_acesso_em = COALESCE(EXCLUDED.ultimo_acesso_em,
                                                autenticacao.usuarios_clientes_ecossistema.ultimo_acesso_em),
                    atualizado_em = EXCLUDED.atualizado_em,
                    revogado_em = NULL,
                    motivo_revogacao = NULL
                """, params);
    }

    private void assegurarFormaAcessoEmail(final UUID usuarioId,
                                           final String emailPrincipal,
                                           final OffsetDateTime criadoEm,
                                           final OffsetDateTime verificadoEm) {
        String emailNormalizado = emailPrincipal.trim().toLowerCase(Locale.ROOT);
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", gerarFormaAcessoId(TIPO_FORMA_ACESSO_EMAIL_SENHA, PROVEDOR_EMAIL, emailNormalizado))
                .addValue("usuarioId", usuarioId)
                .addValue("emailId", gerarEmailId(emailNormalizado))
                .addValue("tipo", TIPO_FORMA_ACESSO_EMAIL_SENHA)
                .addValue("provedor", PROVEDOR_EMAIL)
                .addValue("identificadorExterno", emailNormalizado)
                .addValue("principal", true)
                .addValue("verificadoEm", verificadoEm)
                .addValue("vinculadoEm", criadoEm)
                .addValue("desvinculadoEm", null);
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
                    :principal,
                    :verificadoEm,
                    :vinculadoEm,
                    :desvinculadoEm
                )
                ON CONFLICT (tipo, provedor, identificador_externo) DO UPDATE
                SET usuario_id = EXCLUDED.usuario_id,
                    email_id = EXCLUDED.email_id,
                    principal = EXCLUDED.principal,
                    verificado_em = COALESCE(
                        EXCLUDED.verificado_em,
                        autenticacao.usuarios_formas_acesso.verificado_em
                    ),
                    desvinculado_em = NULL
                """, params);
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

    private Optional<UUID> gerarTelefoneId(final String telefone) {
        if (telefone == null || telefone.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(gerarUuidDeterministico("identidade.telefone:" + telefone.trim()));
    }

    private UUID gerarVinculoClienteId(final String subRemoto) {
        return gerarUuidDeterministico("autenticacao.vinculo_cliente:" + subRemoto + ":" + CLIENTE_PADRAO_CODIGO);
    }

    private UUID gerarFormaAcessoId(final String tipo, final String provedor, final String identificadorExterno) {
        return gerarUuidDeterministico("autenticacao.forma_acesso:" + tipo + ":" + provedor + ":" + identificadorExterno);
    }

    private UUID gerarDispositivoConfiavelId(final String subRemoto,
                                             final Long clienteEcossistemaId,
                                             final String fingerprint) {
        return gerarUuidDeterministico(
                "dispositivos.confiavel:" + subRemoto + ":" + clienteEcossistemaId + ":" + fingerprint);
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
