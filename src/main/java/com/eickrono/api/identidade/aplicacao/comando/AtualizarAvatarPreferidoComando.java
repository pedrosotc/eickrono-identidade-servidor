package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Identifica a nova origem do avatar preferido em um projeto.
 *
 * @param aplicacaoId identificador da aplicação ou projeto alvo.
 * @param origem origem selecionada: social, URL externa ou nenhuma.
 * @param provedor provedor social quando a origem for social.
 * @param url endereço externo quando a origem for URL externa.
 */
public record AtualizarAvatarPreferidoComando(
        String aplicacaoId,
        String origem,
        String provedor,
        String url) {
}
