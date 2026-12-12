package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.ContextoFluxoPublicoHistorico;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorHistoricoContextoFluxoPublicoPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.ContextoSolicitacaoFluxoPublico;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Mescla o contexto da solicitação aos valores históricos sem conhecer sua persistência.
 */
public final class ResolvedorContextoFluxoPublico {

    private final LocalizadorHistoricoContextoFluxoPublicoPortaSaida localizadorHistoricoContextoFluxoPublico;

    /**
     * @param localizadorHistoricoContextoFluxoPublico porta que fornece contextos persistidos.
     */
    public ResolvedorContextoFluxoPublico(
            final LocalizadorHistoricoContextoFluxoPublicoPortaSaida localizadorHistoricoContextoFluxoPublico) {
        this.localizadorHistoricoContextoFluxoPublico = Objects.requireNonNull(
                localizadorHistoricoContextoFluxoPublico,
                "localizadorHistoricoContextoFluxoPublico é obrigatório");
    }

    /**
     * Completa o contexto atual com os valores mais recentes conhecidos para o e-mail.
     *
     * @param emailPrincipal e-mail da pessoa solicitante, podendo ser nulo ou vazio.
     * @param contextoAtual contexto entregue pelo chamador, podendo ser nulo.
     * @return contexto sanitizado e enriquecido apenas nos campos ausentes.
     */
    public ContextoSolicitacaoFluxoPublico resolver(final String emailPrincipal,
                                                    final ContextoSolicitacaoFluxoPublico contextoAtual) {
        ContextoSolicitacaoFluxoPublico resolvido = contextoAtual == null
                ? new ContextoSolicitacaoFluxoPublico(null, null, null, null, null, null, null)
                : contextoAtual.sanitizado();
        String emailNormalizado = normalizarEmail(emailPrincipal);
        if (emailNormalizado == null) {
            return resolvido;
        }

        List<ContextoFluxoPublicoHistorico> historicos = new ArrayList<>(
                localizadorHistoricoContextoFluxoPublico.buscarPorEmail(emailNormalizado));
        historicos.sort(Comparator.comparing(ContextoFluxoPublicoHistorico::atualizadoEm).reversed());

        for (final ContextoFluxoPublicoHistorico contextoPersistido : historicos) {
            resolvido = resolvido.mesclarFaltantes(contextoPersistido.contexto());
        }
        return resolvido;
    }

    private String normalizarEmail(final String emailPrincipal) {
        if (emailPrincipal == null) {
            return null;
        }
        String valor = emailPrincipal.trim().toLowerCase(Locale.ROOT);
        return valor.isEmpty() ? null : valor;
    }

}
