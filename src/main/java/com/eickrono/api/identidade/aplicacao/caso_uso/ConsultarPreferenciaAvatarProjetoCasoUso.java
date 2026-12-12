package com.eickrono.api.identidade.aplicacao.caso_uso;

import com.eickrono.api.identidade.aplicacao.modelo.PreferenciaAvatarProjeto;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConsultarPreferenciaAvatarProjetoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.AvatarSocialProjetoPortaSaida;
import java.util.Objects;

/**
 * Consulta de forma independente de tecnologia a preferência de avatar por projeto.
 */
public final class ConsultarPreferenciaAvatarProjetoCasoUso
        implements ConsultarPreferenciaAvatarProjetoPortaEntrada {

    private final AvatarSocialProjetoPortaSaida avatarSocialProjeto;

    /**
     * @param avatarSocialProjeto porta que localiza as preferências persistidas.
     */
    public ConsultarPreferenciaAvatarProjetoCasoUso(
            final AvatarSocialProjetoPortaSaida avatarSocialProjeto) {
        this.avatarSocialProjeto = Objects.requireNonNull(
                avatarSocialProjeto,
                "avatarSocialProjeto é obrigatório");
    }

    /**
     * @param subRemoto subject remoto do usuário consultado.
     * @param clienteEcossistemaId identificador do projeto consultado.
     * @return preferência encontrada ou resultado vazio quando não houver vínculo.
     */
    @Override
    public PreferenciaAvatarProjeto consultar(
            final String subRemoto, final Long clienteEcossistemaId) {
        return avatarSocialProjeto.buscarPreferencia(subRemoto, clienteEcossistemaId);
    }
}
