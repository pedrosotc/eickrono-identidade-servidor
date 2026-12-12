package com.eickrono.api.identidade.dominio.repositorio;

import com.eickrono.api.identidade.dominio.modelo.VinculoOrganizacional;
import java.util.List;
import java.util.Optional;

/**
 * Abstrai a persistência dos vínculos organizacionais do domínio.
 */
public interface VinculoOrganizacionalRepositorio {

    /** @param vinculo vínculo a gravar. @return vínculo persistido. */
    VinculoOrganizacional save(VinculoOrganizacional vinculo);

    Optional<VinculoOrganizacional> findByOrganizacaoIdAndPerfilSistemaId(String organizacaoId, String perfilSistemaId);

    List<VinculoOrganizacional> findAllByPerfilSistemaIdOrderByCriadoEmAsc(String perfilSistemaId);
}
