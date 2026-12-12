package com.eickrono.api.identidade.aplicacao.modelo;

/**
 * Define os limites de retenção e processamento de remoção de avatares.
 */
public interface PoliticaRemocaoAvatar {

    /** @return número de dias de retenção de uma pendência de remoção. */
    int pendenciaRetencaoDias();

    /** @return {@code true} quando o trabalhador agendado pode processar pendências. */
    boolean workerHabilitado();

    /** @return quantidade máxima de pendências processadas por lote. */
    int loteMaximo();

    /** @return quantidade máxima de tentativas antes de abandonar uma pendência. */
    int tentativasMaximas();
}
