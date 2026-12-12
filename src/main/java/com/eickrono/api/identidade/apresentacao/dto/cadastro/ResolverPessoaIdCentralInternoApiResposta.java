package com.eickrono.api.identidade.apresentacao.dto.cadastro;

/**
 * Resposta interna contendo apenas a referência canônica da pessoa.
 *
 * @param pessoaIdCentral identificador numérico canônico da pessoa ativa.
 */
public record ResolverPessoaIdCentralInternoApiResposta(
        Long pessoaIdCentral
) {
}
