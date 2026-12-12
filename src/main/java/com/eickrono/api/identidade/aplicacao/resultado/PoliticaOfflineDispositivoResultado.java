package com.eickrono.api.identidade.aplicacao.resultado;

import java.util.List;

/**
 * Expõe ao adaptador de entrada a política offline calculada pelo caso de uso.
 *
 * @param permitido indica se o uso offline está habilitado.
 * @param tempoMaximoMinutos limite de validade local, em minutos.
 * @param exigeReconciliacao indica se os eventos devem ser enviados ao servidor.
 * @param condicoesBloqueio causas que impedem o uso offline.
 */
public record PoliticaOfflineDispositivoResultado(
        boolean permitido,
        long tempoMaximoMinutos,
        boolean exigeReconciliacao,
        List<String> condicoesBloqueio) {

    /**
     * Cria o resultado preservando uma lista imutável de condições.
     *
     * @param condicoesBloqueio condições calculadas; uma lista nula vira vazia.
     */
    public PoliticaOfflineDispositivoResultado {
        condicoesBloqueio = condicoesBloqueio == null ? List.of() : List.copyOf(condicoesBloqueio);
    }
}
