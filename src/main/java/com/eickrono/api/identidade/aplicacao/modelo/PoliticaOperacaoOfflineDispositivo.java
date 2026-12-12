package com.eickrono.api.identidade.aplicacao.modelo;

/**
 * Define as regras de negócio para uso e reconciliação offline do dispositivo.
 * A infraestrutura a cria a partir das propriedades do ambiente.
 *
 * @param permitido indica se o modo offline é aceito pelo backend.
 * @param tempoMaximoMinutos limite de permanência offline em minutos.
 * @param exigeReconciliacao indica se os eventos devem ser reconciliados.
 * @param bloquearQuandoTokenRevogado indica bloqueio para token revogado.
 * @param bloquearQuandoTokenExpirado indica bloqueio para token expirado.
 * @param bloquearQuandoDispositivoSemConfianca indica bloqueio para dispositivo
 *        sem confiança.
 */
public record PoliticaOperacaoOfflineDispositivo(
        boolean permitido,
        long tempoMaximoMinutos,
        boolean exigeReconciliacao,
        boolean bloquearQuandoTokenRevogado,
        boolean bloquearQuandoTokenExpirado,
        boolean bloquearQuandoDispositivoSemConfianca) {
}
