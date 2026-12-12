package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.PessoaCanonicaConfirmada;
import java.time.OffsetDateTime;

/**
 * Declara a confirmação persistida da pessoa canônica criada por um cadastro.
 */
public interface ConfirmadorPessoaCanonicaCadastroPortaSaida {

    /**
     * Confirma e materializa pessoa, e-mail, usuário e forma de acesso no modelo canônico.
     *
     * @param sub subject remoto que identifica a conta.
     * @param email e-mail principal confirmado.
     * @param nomeCompleto nome da pessoa, quando informado.
     * @param confirmadoEm instante em que a confirmação ocorreu.
     * @return pessoa canônica confirmada, inclusive com seu identificador central.
     */
    PessoaCanonicaConfirmada confirmarEmailCadastro(
            String sub, String email, String nomeCompleto, OffsetDateTime confirmadoEm);
}
