package com.eickrono.api.identidade.aplicacao.caso_uso;

import com.eickrono.api.identidade.aplicacao.modelo.CadastroContaSessaoSocialResolvido;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConsultarCadastroContaSessaoSocialPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorCadastroContaSessaoSocialPortaSaida;
import java.util.Objects;
import java.util.Optional;

/**
 * Consulta cadastros associados a sessões sociais sem conhecer a tecnologia de persistência.
 */
public final class ConsultarCadastroContaSessaoSocialCasoUso
        implements ConsultarCadastroContaSessaoSocialPortaEntrada {

    private final LocalizadorCadastroContaSessaoSocialPortaSaida localizadorCadastroContaSessaoSocial;

    /**
     * @param localizadorCadastroContaSessaoSocial porta de saída para o modelo persistido.
     */
    public ConsultarCadastroContaSessaoSocialCasoUso(
            final LocalizadorCadastroContaSessaoSocialPortaSaida localizadorCadastroContaSessaoSocial) {
        this.localizadorCadastroContaSessaoSocial = Objects.requireNonNull(
                localizadorCadastroContaSessaoSocial,
                "localizadorCadastroContaSessaoSocial é obrigatório");
    }

    /** {@inheritDoc} */
    @Override
    public Optional<CadastroContaSessaoSocialResolvido> localizarPorSub(final String subRemoto) {
        return localizadorCadastroContaSessaoSocial.localizarPorSub(subRemoto);
    }
}
