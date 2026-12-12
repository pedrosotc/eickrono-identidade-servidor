package com.eickrono.api.identidade.aplicacao.modelo;

/**
 * Expõe os identificadores de app esperados para correlacionar sinais de segurança.
 */
public interface PoliticaAtestacaoAplicativo {

    /**
     * Informa o package name Android esperado na correlação de segurança.
     *
     * @return package name configurado ou {@code null} quando não definido.
     */
    String packageNameAndroidEsperado();

    /**
     * Informa o bundle identifier iOS esperado na correlação de segurança.
     *
     * @return bundle identifier configurado ou {@code null} quando não definido.
     */
    String bundleIdentifierIosEsperado();

    /**
     * Informa o identificador da equipe Apple esperado na correlação de segurança.
     *
     * @return team identifier configurado ou {@code null} quando não definido.
     */
    String teamIdentifierIosEsperado();
}
