package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.CadastroContaSessaoSocialResolvido;
import java.util.Optional;

/**
 * Declara a consulta de cadastro pendente ou confirmado associada a uma sessão social.
 */
public interface LocalizadorCadastroContaSessaoSocialPortaSaida {

    /**
     * Localiza o cadastro relacionado à conta identificada pelo subject remoto.
     *
     * @param subRemoto subject remoto da conta social.
     * @return cadastro encontrado e seu estado de confirmação de e-mail, ou vazio.
     */
    Optional<CadastroContaSessaoSocialResolvido> localizarPorSub(String subRemoto);
}
