package com.eickrono.api.identidade.aplicacao.modelo;

/**
 * Define os parâmetros de negócio usados ao registrar e confirmar dispositivos.
 * A infraestrutura materializa esta política a partir da configuração do ambiente.
 *
 * @param segredoHashCodigo segredo HMAC empregado no hash dos códigos.
 * @param tamanhoCodigo quantidade de dígitos do código emitido.
 * @param tentativasMaximas limite de tentativas inválidas por código.
 * @param reenviosMaximos limite de reenvios por código.
 * @param expiracaoCodigoHoras duração do código de confirmação em horas.
 * @param smsHabilitado define se o canal SMS deve ser exigido e utilizado.
 */
public record PoliticaRegistroDispositivo(
        String segredoHashCodigo,
        int tamanhoCodigo,
        int tentativasMaximas,
        int reenviosMaximos,
        long expiracaoCodigoHoras,
        boolean smsHabilitado) {
}
