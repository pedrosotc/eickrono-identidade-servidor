package com.eickrono.api.identidade.aplicacao.comando;

import java.util.List;

/**
 * Agrupa os eventos que o caso de uso deve reconciliar para um dispositivo.
 *
 * @param eventos eventos de aplicação a persistir; uma lista nula é
 *     normalizada para vazia para preservar a validação do caso de uso.
 */
public record RegistrarEventosOfflineComando(List<EventoOfflineDispositivoComando> eventos) {

    /**
     * Cria o comando com uma coleção imutável de eventos.
     *
     * @param eventos eventos recebidos pelo adaptador de entrada.
     */
    public RegistrarEventosOfflineComando {
        eventos = eventos == null ? List.of() : List.copyOf(eventos);
    }
}
