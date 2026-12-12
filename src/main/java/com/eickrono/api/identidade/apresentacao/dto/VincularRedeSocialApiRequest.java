package com.eickrono.api.identidade.apresentacao.dto;

import jakarta.validation.constraints.NotBlank;

public record VincularRedeSocialApiRequest(
        @NotBlank String tokenExterno,
        String nonceEsperado,
        String aplicacaoId,
        String nomeExibicaoExterno,
        String urlAvatarExterno,
        Boolean avatarPreferido
) {
}
