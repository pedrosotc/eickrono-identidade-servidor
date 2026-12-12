package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Reúne as informações necessárias para iniciar o registro de um dispositivo.
 *
 * @param email endereço de e-mail que receberá a confirmação.
 * @param telefone telefone opcional para confirmação por SMS.
 * @param fingerprint identificador técnico do dispositivo.
 * @param plataforma sistema ou plataforma do aplicativo.
 * @param versaoAplicativo versão do aplicativo solicitante.
 * @param chavePublica chave pública opcional vinculada ao dispositivo.
 */
public record SolicitarRegistroDispositivoComando(
        String email,
        String telefone,
        String fingerprint,
        String plataforma,
        String versaoAplicativo,
        String chavePublica) {
}
