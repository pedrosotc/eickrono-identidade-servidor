package com.eickrono.api.identidade.aplicacao.porta.entrada;

import java.util.Optional;

/**
 * Consulta o identificador central da pessoa vinculada a uma conta autenticada.
 */
public interface ResolverPessoaIdCentralPorSubPortaEntrada {

    /**
     * Localiza a pessoa canônica associada ao sujeito OIDC informado.
     *
     * @param sub sujeito OIDC validado pelo serviço consumidor.
     * @return ID central da pessoa ativa ou vazio quando não houver vínculo.
     */
    Optional<Long> resolver(String sub);
}
