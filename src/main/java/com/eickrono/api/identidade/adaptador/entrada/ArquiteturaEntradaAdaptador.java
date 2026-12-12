package com.eickrono.api.identidade.adaptador.entrada;

/**
 * Representa a fronteira de entrada do módulo durante a migração estrutural.
 *
 * <p>Os endpoints HTTP serão transferidos para adaptadores concretos deste
 * pacote, mantendo o protocolo desacoplado da camada de aplicação.</p>
 */
public final class ArquiteturaEntradaAdaptador {

    /**
     * Impede instanciação de um marcador exclusivamente estrutural.
     */
    private ArquiteturaEntradaAdaptador() {
        // Tipo utilitário sem estado e sem comportamento de execução.
    }
}
