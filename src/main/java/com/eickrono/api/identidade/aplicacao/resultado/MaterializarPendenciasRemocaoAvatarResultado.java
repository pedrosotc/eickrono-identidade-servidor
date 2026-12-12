package com.eickrono.api.identidade.aplicacao.resultado;

import java.util.List;

/**
 * Detalha as pendências de remoção de avatar materializadas pelo caso de uso.
 *
 * @param correlacaoId identificador da solicitação processada.
 * @param produto produto normalizado no processamento.
 * @param pendenciasMaterializadas quantidade de registros inseridos.
 * @param avatarIds identificadores dos avatares encontrados.
 * @param storageKeys chaves de armazenamento correspondentes aos avatares.
 */
public record MaterializarPendenciasRemocaoAvatarResultado(
        String correlacaoId,
        String produto,
        int pendenciasMaterializadas,
        List<String> avatarIds,
        List<String> storageKeys) {

    /**
     * Cria um resultado com coleções imutáveis para o adaptador de entrada.
     *
     * @param avatarIds identificadores de avatar encontrados.
     * @param storageKeys chaves de armazenamento encontradas.
     */
    public MaterializarPendenciasRemocaoAvatarResultado {
        avatarIds = avatarIds == null ? List.of() : List.copyOf(avatarIds);
        storageKeys = storageKeys == null ? List.of() : List.copyOf(storageKeys);
    }
}
