package com.eickrono.api.identidade.apresentacao.dto.fluxo;

import jakarta.validation.constraints.NotBlank;

public record VinculoSocialConfirmadoApiRequest(
        @NotBlank String provedor,
        @NotBlank String tokenExterno,
        String nonceEsperado,
        String nomeUsuarioExterno,
        String nomeCompleto,
        String urlAvatarExterno,
        Boolean avatarPreferido
) {
}
