package com.eickrono.api.identidade.aplicacao.resultado;

import java.time.OffsetDateTime;

/**
 * Descreve o estado de um provedor social para a camada de borda.
 *
 * @param provedor alias público do provedor.
 * @param suportado indica se o provedor é aceito.
 * @param vinculado indica se há vínculo ativo.
 * @param vinculadoEm instante de criação do vínculo, quando houver.
 * @param identificadorMascarado identificador externo com dados sensíveis ocultos.
 * @param nomeExibicaoExterno nome trazido pelo provedor.
 * @param urlAvatarExterno URL do avatar trazido pelo provedor.
 * @param avatarExternoAtualizadoEm instante de atualização do avatar externo.
 * @param avatarPrincipalNoProjeto indica se o avatar é o preferido no projeto.
 * @param statusAvatarSocial código de diagnóstico do avatar.
 * @param mensagemAvatarSocial descrição do diagnóstico do avatar.
 */
public record VinculoSocialResultado(
        String provedor,
        boolean suportado,
        boolean vinculado,
        OffsetDateTime vinculadoEm,
        String identificadorMascarado,
        String nomeExibicaoExterno,
        String urlAvatarExterno,
        OffsetDateTime avatarExternoAtualizadoEm,
        boolean avatarPrincipalNoProjeto,
        String statusAvatarSocial,
        String mensagemAvatarSocial) {
}
