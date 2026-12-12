package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.modelo.PreferenciaAvatarProjeto;

/**
 * Expõe a consulta do avatar preferido de um usuário em um projeto específico.
 */
public interface ConsultarPreferenciaAvatarProjetoPortaEntrada {

    /**
     * @param subRemoto subject remoto do usuário consultado.
     * @param clienteEcossistemaId identificador do projeto consultado.
     * @return preferência de avatar encontrada ou um resultado vazio.
     */
    PreferenciaAvatarProjeto consultar(String subRemoto, Long clienteEcossistemaId);
}
