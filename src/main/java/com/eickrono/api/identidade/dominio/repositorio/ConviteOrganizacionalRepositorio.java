package com.eickrono.api.identidade.dominio.repositorio;

import com.eickrono.api.identidade.dominio.modelo.ConviteOrganizacional;
import java.util.Optional;

/**
 * Abstrai o armazenamento de convites organizacionais sem expor JPA ao domínio.
 */
public interface ConviteOrganizacionalRepositorio {

    /** @param convite convite a gravar. @return convite persistido. */
    ConviteOrganizacional save(ConviteOrganizacional convite);

    Optional<ConviteOrganizacional> findByCodigoIgnoreCase(String codigo);
}
