package com.eickrono.api.identidade.aplicacao.modelo;

/**
 * Expõe os limites e a identificação de armazenamento necessários aos fluxos
 * de avatar, sem revelar o provedor técnico utilizado.
 */
public interface PoliticaArmazenamentoAvatar {

    /**
     * Informa o tamanho máximo aceito para o conteúdo de um avatar.
     *
     * @return quantidade máxima de bytes permitida.
     */
    long maxBytes();

    /**
     * Informa o bucket lógico onde os avatares são mantidos.
     *
     * @return nome do bucket ou {@code null} quando o armazenamento não o utiliza.
     */
    String bucket();
}
