package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Define quais canais devem receber novo código de confirmação.
 *
 * @param reenviarSms indica se o SMS deve ser reenviado; {@code null} preserva
 *        o comportamento padrão de reenviar.
 * @param reenviarEmail indica se o e-mail deve ser reenviado; {@code null}
 *        preserva o comportamento padrão de reenviar.
 */
public record ReenviarCodigoDispositivoComando(Boolean reenviarSms, Boolean reenviarEmail) {

    /**
     * Informa se o canal SMS deve participar do reenvio.
     *
     * @return {@code true} para valor ausente ou verdadeiro.
     */
    public boolean deveReenviarSms() {
        return reenviarSms == null || Boolean.TRUE.equals(reenviarSms);
    }

    /**
     * Informa se o canal de e-mail deve participar do reenvio.
     *
     * @return {@code true} para valor ausente ou verdadeiro.
     */
    public boolean deveReenviarEmail() {
        return reenviarEmail == null || Boolean.TRUE.equals(reenviarEmail);
    }
}
