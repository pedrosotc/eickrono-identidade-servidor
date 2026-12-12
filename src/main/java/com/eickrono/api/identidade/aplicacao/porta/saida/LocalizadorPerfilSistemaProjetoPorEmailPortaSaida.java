package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.PerfilSistemaProjetoPorEmailResolvido;
import java.util.Optional;

/**
 * Declara a consulta do perfil de sistema ativo de um projeto por endereço de e-mail.
 */
public interface LocalizadorPerfilSistemaProjetoPorEmailPortaSaida {

    /**
     * Localiza o perfil de sistema ainda ativo no projeto informado.
     *
     * @param clienteEcossistemaId identificador {@link Long} do projeto no ecossistema.
     * @param emailInformado endereço {@link String} que identifica a conta procurada.
     * @return {@link Optional} com o perfil resolvido ou vazio quando não houver vínculo ativo.
     */
    Optional<PerfilSistemaProjetoPorEmailResolvido> localizar(
            Long clienteEcossistemaId, String emailInformado);
}
