package com.eickrono.api.identidade.aplicacao.porta.saida;

import java.util.Optional;

/**
 * Declara a consulta persistente do ID central pela identidade remota.
 */
public interface ConsultarPessoaIdCentralPorSubPortaSaida {

    /**
     * Consulta a associação canônica sem carregar atributos pessoais.
     *
     * @param sub sujeito OIDC cuja conta foi autenticada.
     * @return ID central ativo ou vazio quando não existe associação.
     */
    Optional<Long> consultar(String sub);
}
