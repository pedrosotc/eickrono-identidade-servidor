package com.eickrono.api.identidade.apresentacao.dto.cadastro;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Entrada da consulta interna que resolve um sujeito remoto para a pessoa.
 *
 * @param sub sujeito OIDC já validado pelo serviço consumidor.
 */
public record ResolverPessoaIdCentralInternoApiRequest(
        @NotBlank @Size(max = TAMANHO_MAXIMO_SUB) String sub
) {
    /** Comprimento máximo do `sub` aceito pelo contrato OIDC. */
    private static final int TAMANHO_MAXIMO_SUB = 255;
}
