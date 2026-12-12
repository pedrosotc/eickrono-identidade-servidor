package com.eickrono.api.identidade.aplicacao.resultado;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Representa o token emitido após a confirmação de um dispositivo.
 *
 * @param tokenDispositivo token opaco destinado ao aplicativo cliente.
 * @param tokenExpiraEm instante de expiração do token.
 * @param registroId identificador do registro confirmado.
 * @param emitidoEm instante de emissão do token.
 */
public record ConfirmacaoRegistroDispositivoResultado(
        String tokenDispositivo,
        OffsetDateTime tokenExpiraEm,
        UUID registroId,
        OffsetDateTime emitidoEm) {
}
