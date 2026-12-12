package com.eickrono.api.identidade.dominio.repositorio;

import com.eickrono.api.identidade.dominio.modelo.AuditoriaEventoIdentidade;

/**
 * Persistência de auditoria para a API de Identidade.
 */
public interface AuditoriaEventoIdentidadeRepositorio
{

    /**
     * Armazena um evento de auditoria validado pelo domínio.
     *
     * @param evento evento que deve ser persistido.
     * @return evento após a gravação.
     */
    AuditoriaEventoIdentidade save(AuditoriaEventoIdentidade evento);
}
