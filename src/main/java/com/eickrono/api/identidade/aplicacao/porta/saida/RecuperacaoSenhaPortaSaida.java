package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.RecuperacaoSenha;
import java.util.Optional;
import java.util.UUID;

/**
 * Define a persistência dos fluxos de recuperação de senha.
 */
public interface RecuperacaoSenhaPortaSaida {

    /** @param recuperacao fluxo a persistir. @return fluxo após a gravação. */
    RecuperacaoSenha save(RecuperacaoSenha recuperacao);

    /** @param fluxoId identificador público do fluxo. @return fluxo encontrado, se existir. */
    Optional<RecuperacaoSenha> findByFluxoId(UUID fluxoId);

    /** @param emailPrincipal e-mail normalizado consultado. @return fluxo mais recente, se existir. */
    Optional<RecuperacaoSenha> findTopByEmailPrincipalOrderByAtualizadoEmDesc(String emailPrincipal);
}
