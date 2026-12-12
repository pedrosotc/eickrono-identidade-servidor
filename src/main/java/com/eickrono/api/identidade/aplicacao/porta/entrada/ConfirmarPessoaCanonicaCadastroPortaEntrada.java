package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.modelo.PessoaCanonicaConfirmada;
import java.time.OffsetDateTime;

/**
 * Expõe o caso de uso de confirmação da pessoa canônica por um chamador de entrada.
 */
public interface ConfirmarPessoaCanonicaCadastroPortaEntrada {

    /**
     * Confirma a identidade canônica relacionada a um cadastro validado.
     *
     * @param sub subject remoto da conta.
     * @param email e-mail principal confirmado.
     * @param nomeCompleto nome completo opcional da pessoa.
     * @param confirmadoEm instante da confirmação.
     * @return pessoa canônica resultante da confirmação.
     */
    PessoaCanonicaConfirmada confirmarEmailCadastro(
            String sub, String email, String nomeCompleto, OffsetDateTime confirmadoEm);
}
