package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.ConviteOrganizacional;
import java.util.Optional;

/**
 * Define a persistência de convites organizacionais usados nos cadastros.
 */
public interface ConviteOrganizacionalPortaSaida {

    /** @param convite convite a persistir. @return convite após a gravação. */
    ConviteOrganizacional save(ConviteOrganizacional convite);

    /** @param codigo código do convite, sem distinção entre maiúsculas. @return convite encontrado, se existir. */
    Optional<ConviteOrganizacional> findByCodigoIgnoreCase(String codigo);
}
