package com.eickrono.api.identidade.apresentacao.dto.cadastro;

import com.eickrono.api.identidade.aplicacao.modelo.PessoaCanonicaConfirmada;

public record ConfirmacaoPessoaCadastroInternoApiResposta(
        Long pessoaId,
        String sub,
        String emailPrincipal
) {

    public static ConfirmacaoPessoaCadastroInternoApiResposta de(final PessoaCanonicaConfirmada pessoa) {
        return new ConfirmacaoPessoaCadastroInternoApiResposta(
                pessoa.pessoaId(),
                pessoa.sub(),
                pessoa.emailPrincipal()
        );
    }
}
