package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Contém os códigos informados para confirmar um registro de dispositivo.
 *
 * @param codigoSms código enviado por SMS, quando o canal estiver habilitado.
 * @param codigoEmail código enviado por e-mail.
 */
public record ConfirmarRegistroDispositivoComando(String codigoSms, String codigoEmail) {
}
