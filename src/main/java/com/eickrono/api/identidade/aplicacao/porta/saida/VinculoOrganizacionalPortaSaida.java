package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.VinculoOrganizacional;
import java.util.List;
import java.util.Optional;

/**
 * Define a persistência de vínculos de perfis de sistema com organizações.
 */
public interface VinculoOrganizacionalPortaSaida {

    /** @param vinculo vínculo a persistir. @return vínculo após a gravação. */
    VinculoOrganizacional save(VinculoOrganizacional vinculo);

    /**
     * @param organizacaoId identificador da organização.
     * @param perfilSistemaId identificador do perfil de sistema.
     * @return vínculo correspondente, se existir.
     */
    Optional<VinculoOrganizacional> findByOrganizacaoIdAndPerfilSistemaId(
            String organizacaoId,
            String perfilSistemaId);

    /** @param perfilSistemaId perfil consultado. @return vínculos em ordem crescente de criação. */
    List<VinculoOrganizacional> findAllByPerfilSistemaIdOrderByCriadoEmAsc(String perfilSistemaId);
}
