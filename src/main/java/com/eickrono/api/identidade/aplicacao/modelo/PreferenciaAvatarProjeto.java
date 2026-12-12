package com.eickrono.api.identidade.aplicacao.modelo;

import java.time.OffsetDateTime;

/**
 * Representa o avatar preferido de um usuário dentro de um projeto do ecossistema.
 *
 * @param origem tipo de origem selecionada, como {@code SOCIAL}, {@code URL_EXTERNA}
 *     ou {@code NENHUM}; pode ser nulo quando não há vínculo com o projeto.
 * @param url endereço público da imagem, quando houver.
 * @param versao versão de armazenamento da imagem, quando houver.
 * @param atualizadoEm instante da última atualização, quando houver.
 * @param provedorSocial provedor da imagem social, quando aplicável.
 */
public record PreferenciaAvatarProjeto(
        String origem,
        String url,
        String versao,
        OffsetDateTime atualizadoEm,
        String provedorSocial
) {

    /**
     * Cria uma preferência sem versão nem instante de atualização.
     *
     * @param origem origem selecionada.
     * @param url endereço público da imagem, quando houver.
     * @param provedorSocial provedor da imagem social, quando aplicável.
     */
    public PreferenciaAvatarProjeto(
            final String origem, final String url, final String provedorSocial) {
        this(origem, url, null, null, provedorSocial);
    }

    /**
     * Informa que o usuário não possui vínculo disponível com o projeto consultado.
     *
     * @return preferência sem valores definidos.
     */
    public static PreferenciaAvatarProjeto vazia() {
        return new PreferenciaAvatarProjeto(null, null, null, null, null);
    }

    /**
     * Informa que o usuário possui vínculo com o projeto, mas não escolheu avatar.
     *
     * @return preferência explícita sem avatar.
     */
    public static PreferenciaAvatarProjeto nenhuma() {
        return new PreferenciaAvatarProjeto("NENHUM", null, null, null, null);
    }
}
