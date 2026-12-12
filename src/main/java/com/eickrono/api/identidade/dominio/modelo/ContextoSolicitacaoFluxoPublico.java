package com.eickrono.api.identidade.dominio.modelo;

/**
 * Representa informações de contexto que influenciam textos e regras do fluxo público.
 *
 * @param locale localidade preferida do solicitante.
 * @param timeZone fuso horário preferido do solicitante.
 * @param tipoProdutoExibicao tipo de produto exibido ao solicitante.
 * @param produtoExibicao nome de produto exibido ao solicitante.
 * @param canalExibicao canal de comunicação exibido ao solicitante.
 * @param empresaExibicao empresa exibida ao solicitante.
 * @param ambienteExibicao ambiente exibido ao solicitante.
 */
public record ContextoSolicitacaoFluxoPublico(
        String locale,
        String timeZone,
        String tipoProdutoExibicao,
        String produtoExibicao,
        String canalExibicao,
        String empresaExibicao,
        String ambienteExibicao
) {

    /**
     * Normaliza todos os valores do contexto, descartando textos vazios e longos.
     *
     * @return novo contexto com valores seguros para o domínio.
     */
    public ContextoSolicitacaoFluxoPublico sanitizado() {
        return new ContextoSolicitacaoFluxoPublico(
                normalizar(locale, 16),
                normalizar(timeZone, 64),
                normalizar(tipoProdutoExibicao, 32),
                normalizar(produtoExibicao, 128),
                normalizar(canalExibicao, 64),
                normalizar(empresaExibicao, 128),
                normalizar(ambienteExibicao, 32)
        );
    }

    /**
     * Completa valores ausentes usando outro contexto como reserva.
     *
     * @param fallback contexto usado somente para propriedades ausentes.
     * @return contexto normalizado com os valores disponíveis combinados.
     */
    public ContextoSolicitacaoFluxoPublico mesclarFaltantes(
            final ContextoSolicitacaoFluxoPublico fallback) {
        if (fallback == null) {
            return sanitizado();
        }
        ContextoSolicitacaoFluxoPublico atual = sanitizado();
        ContextoSolicitacaoFluxoPublico reserva = fallback.sanitizado();
        return new ContextoSolicitacaoFluxoPublico(
                escolher(atual.locale(), reserva.locale()),
                escolher(atual.timeZone(), reserva.timeZone()),
                escolher(atual.tipoProdutoExibicao(), reserva.tipoProdutoExibicao()),
                escolher(atual.produtoExibicao(), reserva.produtoExibicao()),
                escolher(atual.canalExibicao(), reserva.canalExibicao()),
                escolher(atual.empresaExibicao(), reserva.empresaExibicao()),
                escolher(atual.ambienteExibicao(), reserva.ambienteExibicao())
        );
    }

    /**
     * Informa se o contexto não possui nenhuma propriedade significativa.
     *
     * @return {@code true} quando todos os valores normalizados forem nulos.
     */
    public boolean vazio() {
        ContextoSolicitacaoFluxoPublico contexto = sanitizado();
        return contexto.locale() == null
                && contexto.timeZone() == null
                && contexto.tipoProdutoExibicao() == null
                && contexto.produtoExibicao() == null
                && contexto.canalExibicao() == null
                && contexto.empresaExibicao() == null
                && contexto.ambienteExibicao() == null;
    }

    /**
     * Mantém o valor prioritário quando existente, ou retorna o valor reserva.
     *
     * @param prioritario valor que deve prevalecer quando não nulo.
     * @param fallback valor usado quando o prioritário não existir.
     * @return valor selecionado entre prioridade e reserva.
     */
    private static String escolher(final String prioritario, final String fallback) {
        return prioritario != null ? prioritario : fallback;
    }

    /**
     * Remove espaços e limita um texto ao tamanho aceito pelo domínio.
     *
     * @param valor texto original, possivelmente nulo ou vazio.
     * @param tamanhoMaximo quantidade máxima de caracteres aceita.
     * @return texto normalizado, truncado ou {@code null} quando não significativo.
     */
    private static String normalizar(final String valor, final int tamanhoMaximo) {
        if (valor == null) {
            return null;
        }
        String texto = valor.trim();
        if (texto.isEmpty()) {
            return null;
        }
        if (texto.length() <= tamanhoMaximo) {
            return texto;
        }
        return texto.substring(0, tamanhoMaximo);
    }
}
