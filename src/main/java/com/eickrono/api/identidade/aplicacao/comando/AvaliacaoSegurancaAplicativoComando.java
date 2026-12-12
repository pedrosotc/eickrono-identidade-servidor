package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Contextualiza a avaliação de segurança executada antes de um fluxo público.
 *
 * @param operacao nome da operação protegida.
 * @param aplicacaoId identificador do aplicativo chamador.
 * @param plataformaEsperada plataforma configurada para a operação.
 * @param seguranca sinais de integridade informados pelo aplicativo.
 * @param sujeitoAuditoria identificador mascarável usado na auditoria.
 */
public record AvaliacaoSegurancaAplicativoComando(
        String operacao,
        String aplicacaoId,
        String plataformaEsperada,
        SegurancaAplicativoComando seguranca,
        String sujeitoAuditoria) {
}
