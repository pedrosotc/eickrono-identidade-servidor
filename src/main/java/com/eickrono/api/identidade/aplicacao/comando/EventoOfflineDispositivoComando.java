package com.eickrono.api.identidade.aplicacao.comando;

import com.eickrono.api.identidade.dominio.modelo.TipoEventoOfflineDispositivo;
import java.time.OffsetDateTime;

/**
 * Representa um evento offline recebido pelo caso de uso de reconciliação.
 *
 * @param tipoEvento categoria de domínio do evento ocorrido no dispositivo.
 * @param ocorridoEm instante em que o evento ocorreu; pode ser nulo quando o
 *     cliente não o informou.
 * @param detalhes informação complementar opcional fornecida pelo cliente.
 */
public record EventoOfflineDispositivoComando(
        TipoEventoOfflineDispositivo tipoEvento,
        OffsetDateTime ocorridoEm,
        String detalhes) {
}
