package com.eickrono.api.identidade.aplicacao.modelo;

/**
 * Define a política de emissão e confirmação de códigos associados a
 * dispositivos e fluxos de recuperação.
 */
public interface PoliticaCodigoDispositivo {

    /** @return segredo HMAC usado para proteger códigos emitidos. */
    String segredoHmacCodigo();

    /** @return quantidade de dígitos do código. */
    int tamanhoCodigo();

    /** @return máximo de confirmações inválidas aceitas. */
    int tentativasMaximasCodigo();

    /** @return máximo de reenvios aceitos para um código. */
    int reenviosMaximosCodigo();

    /** @return validade do código em horas. */
    long expiracaoCodigoHoras();

    /** @return identificador do fornecedor de SMS selecionado. */
    String fornecedorSms();

    /** @return indica se a confirmação por SMS está habilitada. */
    boolean smsHabilitado();
}
