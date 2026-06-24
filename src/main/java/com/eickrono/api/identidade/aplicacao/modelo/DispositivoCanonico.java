package com.eickrono.api.identidade.aplicacao.modelo;

import com.eickrono.api.identidade.dominio.modelo.StatusDispositivoIdentidade;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public record DispositivoCanonico(
        UUID id,
        UUID usuarioId,
        String usuarioSub,
        Long clienteEcossistemaId,
        String fingerprint,
        String plataforma,
        String versaoAplicativo,
        String chavePublica,
        StatusDispositivoIdentidade status,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm,
        OffsetDateTime ultimoTokenEmitidoEm) {

    public boolean estaConfiavel() {
        return status == StatusDispositivoIdentidade.ATIVO;
    }

    public Optional<String> versaoAplicativoOpt() {
        return Optional.ofNullable(versaoAplicativo);
    }

    public Optional<String> chavePublicaOpt() {
        return Optional.ofNullable(chavePublica);
    }

    public Optional<OffsetDateTime> ultimoTokenEmitidoEmOpt() {
        return Optional.ofNullable(ultimoTokenEmitidoEm);
    }
}
