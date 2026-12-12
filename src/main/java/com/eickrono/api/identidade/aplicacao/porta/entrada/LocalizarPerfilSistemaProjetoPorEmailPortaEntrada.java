package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.modelo.PerfilSistemaProjetoPorEmailResolvido;
import java.util.Optional;

/**
 * Expõe aos adaptadores de entrada a consulta de perfil de sistema por e-mail e projeto.
 */
public interface LocalizarPerfilSistemaProjetoPorEmailPortaEntrada {

    /**
     * Consulta o perfil de sistema ativo que corresponde ao e-mail no projeto informado.
     *
     * @param clienteEcossistemaId identificador {@link Long} do projeto no ecossistema.
     * @param emailInformado endereço {@link String} que identifica a conta procurada.
     * @return {@link Optional} com o perfil resolvido ou vazio quando não houver vínculo ativo.
     */
    Optional<PerfilSistemaProjetoPorEmailResolvido> localizar(
            Long clienteEcossistemaId, String emailInformado);
}
