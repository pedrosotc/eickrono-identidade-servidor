package com.eickrono.api.identidade.support;

import com.eickrono.api.identidade.aplicacao.modelo.DispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.modelo.TokenDispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.porta.saida.DispositivoCanonicoPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TipoEventoOfflineDispositivo;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementação neutra da porta canônica de dispositivos para testes unitários.
 *
 * <p>Subclasses substituem somente as operações relevantes ao cenário, evitando
 * herdar ou simular detalhes JDBC da implementação de produção.</p>
 */
public class DispositivoCanonicoPortaSaidaStub implements DispositivoCanonicoPortaSaida {

    /** @param registro registro ignorado pela implementação neutra. */
    @Override
    public void salvarRegistro(final RegistroDispositivo registro) {
        // Operação neutra para cenários que não exercitam persistência.
    }

    /** @param id identificador pesquisado. @return resultado vazio por padrão. */
    @Override
    public Optional<RegistroDispositivo> buscarRegistro(final UUID id) {
        return Optional.empty();
    }

    /** @param agora instante de referência. @return lista vazia por padrão. */
    @Override
    public List<RegistroDispositivo> listarRegistrosPendentesExpirados(final OffsetDateTime agora) {
        return List.of();
    }

    /**
     * @param usuarioSub subject do usuário.
     * @param pessoaIdPerfil identificador da pessoa.
     * @param registro registro confirmado.
     * @return nunca retorna; subclasses devem implementar quando necessário.
     */
    @Override
    public DispositivoCanonico garantirDispositivo(
            final String usuarioSub, final Long pessoaIdPerfil, final RegistroDispositivo registro) {
        throw new UnsupportedOperationException("garantirDispositivo não configurado no stub");
    }

    /** @return resultado vazio por padrão. */
    @Override
    public Optional<DispositivoCanonico> buscarDispositivoPorUsuarioEFingerprint(
            final String usuarioSub, final String fingerprint) {
        return Optional.empty();
    }

    /** @return resultado vazio por padrão. */
    @Override
    public Optional<DispositivoCanonico> buscarDispositivo(final UUID id) {
        return Optional.empty();
    }

    /** Operação neutra por padrão. */
    @Override
    public void revogarTokensAtivos(
            final String usuarioSub, final MotivoRevogacaoToken motivo, final OffsetDateTime agora) {
        // Operação neutra para cenários que não exercitam revogação em armazenamento.
    }

    /**
     * @return nunca retorna; subclasses devem implementar quando necessário.
     */
    @Override
    public TokenDispositivoCanonico emitirToken(
            final RegistroDispositivo registro,
            final DispositivoCanonico dispositivo,
            final String tokenHash,
            final OffsetDateTime emitidoEm,
            final OffsetDateTime expiraEm) {
        throw new UnsupportedOperationException("emitirToken não configurado no stub");
    }

    /** @return resultado vazio por padrão. */
    @Override
    public Optional<TokenDispositivoCanonico> buscarTokenPorUsuarioHash(
            final String usuarioSub, final String hash) {
        return Optional.empty();
    }

    /** @return resultado vazio por padrão. */
    @Override
    public Optional<TokenDispositivoCanonico> buscarTokenPorUsuarioHashEStatus(
            final String usuarioSub,
            final String hash,
            final StatusTokenDispositivo status) {
        return Optional.empty();
    }

    /** @return resultado vazio por padrão. */
    @Override
    public Optional<TokenDispositivoCanonico> buscarTokenPorHash(final String hash) {
        return Optional.empty();
    }

    /** Operação neutra por padrão. */
    @Override
    public void revogarToken(
            final TokenDispositivoCanonico token,
            final MotivoRevogacaoToken motivo,
            final OffsetDateTime agora) {
        // Operação neutra para cenários que não exercitam revogação em armazenamento.
    }

    /** Operação neutra por padrão. */
    @Override
    public void registrarEventoOffline(
            final String usuarioSub,
            final TokenDispositivoCanonico token,
            final DispositivoCanonico dispositivo,
            final TipoEventoOfflineDispositivo tipo,
            final String detalhes,
            final OffsetDateTime ocorridoEm,
            final OffsetDateTime registradoEm) {
        // Operação neutra para cenários que não exercitam persistência de eventos.
    }
}
