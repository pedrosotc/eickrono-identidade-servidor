package com.eickrono.api.identidade.aplicacao.caso_uso;

import com.eickrono.api.identidade.aplicacao.modelo.PerfilSistemaProjetoPorEmailResolvido;
import com.eickrono.api.identidade.aplicacao.porta.entrada.LocalizarPerfilSistemaProjetoPorEmailPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorPerfilSistemaProjetoPorEmailPortaSaida;
import java.util.Objects;
import java.util.Optional;

/**
 * Executa a consulta de perfil de sistema sem acoplar os adaptadores de entrada à persistência.
 */
public final class LocalizarPerfilSistemaProjetoPorEmailCasoUso
        implements LocalizarPerfilSistemaProjetoPorEmailPortaEntrada {

    private final LocalizadorPerfilSistemaProjetoPorEmailPortaSaida localizadorPerfilSistemaProjetoPorEmail;

    /**
     * Cria o caso de uso com a porta que consulta o vínculo persistido.
     *
     * @param localizadorPerfilSistemaProjetoPorEmail porta de saída usada para localizar o perfil.
     */
    public LocalizarPerfilSistemaProjetoPorEmailCasoUso(
            final LocalizadorPerfilSistemaProjetoPorEmailPortaSaida localizadorPerfilSistemaProjetoPorEmail) {
        this.localizadorPerfilSistemaProjetoPorEmail = Objects.requireNonNull(
                localizadorPerfilSistemaProjetoPorEmail,
                "localizadorPerfilSistemaProjetoPorEmail é obrigatório");
    }

    /** {@inheritDoc} */
    @Override
    public Optional<PerfilSistemaProjetoPorEmailResolvido> localizar(
            final Long clienteEcossistemaId, final String emailInformado) {
        return localizadorPerfilSistemaProjetoPorEmail.localizar(clienteEcossistemaId, emailInformado);
    }
}
