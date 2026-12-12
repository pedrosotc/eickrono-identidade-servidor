package com.eickrono.api.identidade.aplicacao.resultado;

import java.time.OffsetDateTime;

/**
 * Representa um vínculo organizacional disponível para a camada de entrada.
 *
 * @param organizacaoId identificador da organização vinculada.
 * @param nomeOrganizacao nome de exibição da organização.
 * @param conviteCodigo código que originou o vínculo, quando houver.
 * @param emailConvidado e-mail associado ao convite, quando houver.
 * @param exigeContaSeparada indica se a organização exige credencial própria.
 * @param vinculadoEm instante em que o vínculo foi criado.
 */
public record VinculoOrganizacionalResultado(
        String organizacaoId,
        String nomeOrganizacao,
        String conviteCodigo,
        String emailConvidado,
        boolean exigeContaSeparada,
        OffsetDateTime vinculadoEm) {
}
