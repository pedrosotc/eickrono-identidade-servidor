package com.eickrono.api.identidade.aplicacao.caso_uso;

import com.eickrono.api.identidade.aplicacao.modelo.PessoaCanonicaConfirmada;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConfirmarPessoaCanonicaCadastroPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.ConfirmadorPessoaCanonicaCadastroPortaSaida;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Orquestra, sem dependência tecnológica, a confirmação da pessoa de cadastro.
 */
public final class ConfirmarPessoaCanonicaCadastroCasoUso
        implements ConfirmarPessoaCanonicaCadastroPortaEntrada {

    private final ConfirmadorPessoaCanonicaCadastroPortaSaida confirmadorPessoaCanonicaCadastro;

    /**
     * @param confirmadorPessoaCanonicaCadastro porta de saída que persiste a confirmação canônica.
     */
    public ConfirmarPessoaCanonicaCadastroCasoUso(
            final ConfirmadorPessoaCanonicaCadastroPortaSaida confirmadorPessoaCanonicaCadastro) {
        this.confirmadorPessoaCanonicaCadastro = Objects.requireNonNull(
                confirmadorPessoaCanonicaCadastro,
                "confirmadorPessoaCanonicaCadastro é obrigatório");
    }

    /**
     * @param sub subject remoto da conta confirmada.
     * @param email e-mail principal confirmado.
     * @param nomeCompleto nome completo opcional da pessoa.
     * @param confirmadoEm instante da confirmação.
     * @return pessoa canônica persistida e confirmada.
     */
    @Override
    public PessoaCanonicaConfirmada confirmarEmailCadastro(
            final String sub,
            final String email,
            final String nomeCompleto,
            final OffsetDateTime confirmadoEm) {
        return confirmadorPessoaCanonicaCadastro.confirmarEmailCadastro(
                sub, email, nomeCompleto, confirmadoEm);
    }
}
