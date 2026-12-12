package com.eickrono.api.identidade.aplicacao.modelo;

import com.eickrono.api.identidade.dominio.modelo.ContextoSolicitacaoFluxoPublico;
import java.time.OffsetDateTime;

/**
 * Representa um contexto de fluxo público previamente persistido para uma pessoa.
 *
 * @param atualizadoEm instante de atualização do registro histórico.
 * @param contexto valores do contexto sanitizados ou recuperados da persistência.
 */
public record ContextoFluxoPublicoHistorico(
        OffsetDateTime atualizadoEm,
        ContextoSolicitacaoFluxoPublico contexto) {
}
