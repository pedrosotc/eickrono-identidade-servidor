package com.eickrono.api.identidade.aplicacao.comando;

import java.util.List;

/**
 * Solicita a criação de pendências para avatares que devem ser removidos.
 *
 * @param correlacaoId identificador que permite correlacionar a operação.
 * @param produto produto que originou a solicitação de remoção.
 * @param usuarioClienteIds identificadores textuais dos clientes afetados.
 */
public record MaterializarPendenciasRemocaoAvatarComando(
        String correlacaoId,
        String produto,
        List<String> usuarioClienteIds) {

    /**
     * Cria um comando com lista imutável para impedir alterações pelo adaptador.
     *
     * @param usuarioClienteIds identificadores recebidos pela entrada HTTP.
     */
    public MaterializarPendenciasRemocaoAvatarComando {
        usuarioClienteIds = usuarioClienteIds == null ? List.of() : List.copyOf(usuarioClienteIds);
    }
}
