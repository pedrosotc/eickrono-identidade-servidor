package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.ContextoFluxoPublicoHistorico;
import java.util.List;

/**
 * Declara a consulta de contextos históricos de fluxos públicos por e-mail.
 */
public interface LocalizadorHistoricoContextoFluxoPublicoPortaSaida {

    /**
     * Busca os contextos já associados ao e-mail informado.
     *
     * @param emailNormalizado e-mail em formato normalizado de consulta.
     * @return históricos encontrados, sem pressupor ordenação.
     */
    List<ContextoFluxoPublicoHistorico> buscarPorEmail(String emailNormalizado);
}
