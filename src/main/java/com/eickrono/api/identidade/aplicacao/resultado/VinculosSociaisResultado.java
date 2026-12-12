package com.eickrono.api.identidade.aplicacao.resultado;

import java.util.List;

/**
 * Agrupa os vínculos sociais e a preferência de avatar do usuário.
 *
 * @param provedores estados dos provedores sociais suportados.
 * @param avatarPreferidoOrigem origem do avatar selecionado.
 * @param avatarPreferidoUrl URL do avatar selecionado, quando aplicável.
 */
public record VinculosSociaisResultado(
        List<VinculoSocialResultado> provedores,
        String avatarPreferidoOrigem,
        String avatarPreferidoUrl) {

    /**
     * Protege a lista de resultados contra alterações externas.
     */
    public VinculosSociaisResultado {
        provedores = provedores == null ? List.of() : List.copyOf(provedores);
    }
}
