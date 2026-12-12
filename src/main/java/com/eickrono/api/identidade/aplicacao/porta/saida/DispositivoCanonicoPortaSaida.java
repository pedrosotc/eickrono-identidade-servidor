package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.DispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.modelo.TokenDispositivoCanonico;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TipoEventoOfflineDispositivo;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Define o acesso ao modelo canônico de registros, dispositivos e tokens.
 *
 * <p>A aplicação utiliza valores de domínio e modelos internos neste contrato,
 * enquanto o adaptador responsável decide como persistir e consultar os dados.</p>
 */
public interface DispositivoCanonicoPortaSaida {

    /** @param registro agregado de registro de dispositivo a persistir. */
    void salvarRegistro(RegistroDispositivo registro);

    /** @param id identificador do registro. @return registro encontrado, se existir. */
    Optional<RegistroDispositivo> buscarRegistro(UUID id);

    /** @param agora instante de referência. @return registros pendentes já expirados. */
    List<RegistroDispositivo> listarRegistrosPendentesExpirados(OffsetDateTime agora);

    /**
     * Garante a existência do dispositivo confiável associado ao registro confirmado.
     *
     * @param usuarioSub subject do usuário dono do dispositivo.
     * @param pessoaIdPerfil identificador opcional da pessoa no perfil de sistema.
     * @param registro registro confirmado que origina o dispositivo.
     * @return representação canônica persistida do dispositivo.
     */
    DispositivoCanonico garantirDispositivo(
            String usuarioSub, Long pessoaIdPerfil, RegistroDispositivo registro);

    /**
     * @param usuarioSub subject do usuário.
     * @param fingerprint impressão do dispositivo.
     * @return dispositivo correspondente, se existir.
     */
    Optional<DispositivoCanonico> buscarDispositivoPorUsuarioEFingerprint(
            String usuarioSub, String fingerprint);

    /** @param id identificador do dispositivo. @return dispositivo correspondente, se existir. */
    Optional<DispositivoCanonico> buscarDispositivo(UUID id);

    /**
     * Revoga todos os tokens ativos de um usuário.
     *
     * @param usuarioSub subject do usuário.
     * @param motivo razão de revogação registrada.
     * @param agora instante da revogação.
     */
    void revogarTokensAtivos(String usuarioSub, MotivoRevogacaoToken motivo, OffsetDateTime agora);

    /**
     * Emite e persiste um token vinculado a um dispositivo confiável.
     *
     * @param registro registro que confirmou o dispositivo.
     * @param dispositivo dispositivo confiável destinatário.
     * @param tokenHash hash do segredo do token.
     * @param emitidoEm instante de emissão.
     * @param expiraEm instante de expiração.
     * @return token canônico gravado.
     */
    TokenDispositivoCanonico emitirToken(
            RegistroDispositivo registro,
            DispositivoCanonico dispositivo,
            String tokenHash,
            OffsetDateTime emitidoEm,
            OffsetDateTime expiraEm);

    /**
     * @param usuarioSub subject do usuário dono do token.
     * @param hash hash do token pesquisado.
     * @return token encontrado, se existir.
     */
    Optional<TokenDispositivoCanonico> buscarTokenPorUsuarioHash(String usuarioSub, String hash);

    /**
     * @param usuarioSub subject do usuário dono do token.
     * @param hash hash do token pesquisado.
     * @param status estado esperado, ou {@code null} para qualquer estado.
     * @return token encontrado, se existir.
     */
    Optional<TokenDispositivoCanonico> buscarTokenPorUsuarioHashEStatus(
            String usuarioSub, String hash, StatusTokenDispositivo status);

    /** @param hash hash do token pesquisado. @return token encontrado, se existir. */
    Optional<TokenDispositivoCanonico> buscarTokenPorHash(String hash);

    /**
     * @param token token a revogar.
     * @param motivo razão de revogação registrada.
     * @param agora instante da revogação.
     */
    void revogarToken(TokenDispositivoCanonico token, MotivoRevogacaoToken motivo, OffsetDateTime agora);

    /**
     * Persiste um evento aceito durante uma operação offline.
     *
     * @param usuarioSub subject do usuário responsável.
     * @param token token autenticador usado pela operação.
     * @param dispositivo dispositivo associado ao token.
     * @param tipo classificação do evento offline.
     * @param detalhes conteúdo textual complementar, quando houver.
     * @param ocorridoEm instante informado pelo dispositivo.
     * @param registradoEm instante em que o servidor registrou o evento.
     */
    void registrarEventoOffline(
            String usuarioSub,
            TokenDispositivoCanonico token,
            DispositivoCanonico dispositivo,
            TipoEventoOfflineDispositivo tipo,
            String detalhes,
            OffsetDateTime ocorridoEm,
            OffsetDateTime registradoEm);
}
