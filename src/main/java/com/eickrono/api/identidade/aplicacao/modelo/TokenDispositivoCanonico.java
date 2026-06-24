package com.eickrono.api.identidade.aplicacao.modelo;

import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public record TokenDispositivoCanonico(
        UUID id,
        UUID dispositivoId,
        UUID registroDispositivoId,
        UUID usuarioId,
        String usuarioSub,
        String tokenHash,
        StatusTokenDispositivo status,
        OffsetDateTime emitidoEm,
        OffsetDateTime expiraEm,
        OffsetDateTime revogadoEm,
        MotivoRevogacaoToken motivoRevogacao) {

    public boolean estaAtivo(final OffsetDateTime agora) {
        return status == StatusTokenDispositivo.ATIVO && expiraEm.isAfter(agora);
    }

    public Optional<OffsetDateTime> revogadoEmOpt() {
        return Optional.ofNullable(revogadoEm);
    }

    public Optional<MotivoRevogacaoToken> motivoRevogacaoOpt() {
        return Optional.ofNullable(motivoRevogacao);
    }
}
