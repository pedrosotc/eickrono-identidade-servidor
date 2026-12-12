package com.eickrono.api.identidade.aplicacao.modelo;

/**
 * Define os parâmetros de emissão e validação de tokens de dispositivo.
 */
public interface PoliticaTokenDispositivo {

    /** @return segredo HMAC usado para assinar e conferir tokens. */
    String segredoHmacToken();

    /** @return quantidade de bytes aleatórios gerados antes da codificação. */
    int tamanhoTokenBytes();

    /** @return validade padrão do token em horas. */
    long validadeTokenHoras();
}
