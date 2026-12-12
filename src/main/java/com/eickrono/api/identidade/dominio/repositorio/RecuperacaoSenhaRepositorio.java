package com.eickrono.api.identidade.dominio.repositorio;

import com.eickrono.api.identidade.dominio.modelo.RecuperacaoSenha;
import java.util.Optional;
import java.util.UUID;

/**
 * Abstrai a persistência de fluxos de recuperação de senha.
 */
public interface RecuperacaoSenhaRepositorio {

    /** @param recuperacao fluxo a gravar. @return fluxo persistido. */
    RecuperacaoSenha save(RecuperacaoSenha recuperacao);

    Optional<RecuperacaoSenha> findByFluxoId(UUID fluxoId);

    Optional<RecuperacaoSenha> findTopByEmailPrincipalOrderByAtualizadoEmDesc(String emailPrincipal);
}
