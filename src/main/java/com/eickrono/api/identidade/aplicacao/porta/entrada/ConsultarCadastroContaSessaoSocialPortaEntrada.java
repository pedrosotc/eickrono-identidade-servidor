package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.modelo.CadastroContaSessaoSocialResolvido;
import java.util.Optional;

/**
 * Expõe a consulta de um cadastro relacionado à autenticação social.
 */
public interface ConsultarCadastroContaSessaoSocialPortaEntrada {

    /**
     * @param subRemoto subject remoto da conta social.
     * @return cadastro correlato, quando houver.
     */
    Optional<CadastroContaSessaoSocialResolvido> localizarPorSub(String subRemoto);
}
