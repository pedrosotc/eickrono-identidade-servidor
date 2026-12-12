package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.AuditoriaEventoIdentidade;

/**
 * Define a persistência necessária para registrar eventos de auditoria da
 * identidade.
 */
public interface AuditoriaEventoIdentidadePortaSaida {

    /**
     * Persiste um evento de auditoria já validado pelo caso de uso.
     *
     * @param evento agregado de auditoria a ser armazenado.
     * @return agregado persistido, incluindo o identificador técnico quando houver.
     */
    AuditoriaEventoIdentidade save(AuditoriaEventoIdentidade evento);
}
