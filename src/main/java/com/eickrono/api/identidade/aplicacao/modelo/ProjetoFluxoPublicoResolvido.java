package com.eickrono.api.identidade.aplicacao.modelo;

import com.eickrono.api.identidade.dominio.modelo.ContextoSolicitacaoFluxoPublico;

public record ProjetoFluxoPublicoResolvido(
        Long clienteEcossistemaId,
        String codigoProjeto,
        String nomeProjeto,
        String tipoProdutoExibicao,
        String produtoExibicao,
        String canalExibicao,
        boolean exigeValidacaoTelefone
) {

    public ContextoSolicitacaoFluxoPublico comoContextoPadrao() {
        return new ContextoSolicitacaoFluxoPublico(
                null,
                null,
                tipoProdutoExibicao,
                produtoExibicao,
                canalExibicao,
                null,
                null
        ).sanitizado();
    }
}
