package com.eickrono.api.identidade.infraestrutura.configuracao;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configura clientes autorizados e segredo das integrações internas.
 */
@ConfigurationProperties(prefix = "integracao.interna")
public final class IntegracaoInternaProperties {

    /** Segredo compartilhado para chamadas internas autenticadas. */
    private String segredo;

    /** Cliente OAuth autorizado a confirmar cadastros canônicos. */
    private String clienteAutenticacao = "eickrono-autenticacao-interno";

    /** Cliente OAuth autorizado às operações internas do THIMISU. */
    private String clienteThimisu = "thimisu-backend";

    /** Cliente OAuth autorizado às operações internas de autorização. */
    private String clienteAutorizacao = "eickrono-keycloak";

    /** Cliente OAuth autorizado a resolver o ID canônico para Pagamentos. */
    private String clientePagamento = "eickrono-pagamento-servidor";

    /**
     * Obtém o segredo das chamadas internas.
     *
     * @return valor configurado para validar o cabeçalho interno.
     */
    public String getSegredo() {
        return segredo;
    }

    /**
     * Define o segredo das chamadas internas.
     *
     * @param segredoConfigurado valor esperado no cabeçalho interno.
     */
    public void setSegredo(final String segredoConfigurado) {
        this.segredo = segredoConfigurado;
    }

    /**
     * Obtém o cliente OAuth autorizado a confirmar cadastros.
     *
     * @return identificador do cliente de Autenticação.
     */
    public String getClienteAutenticacao() {
        return clienteAutenticacao;
    }

    /**
     * Define o cliente OAuth autorizado a confirmar cadastros.
     *
     * @param clienteAutenticacaoConfigurado identificador OAuth autorizado.
     */
    public void setClienteAutenticacao(
            final String clienteAutenticacaoConfigurado) {
        this.clienteAutenticacao = clienteAutenticacaoConfigurado;
    }

    /**
     * Obtém o cliente OAuth autorizado às operações do THIMISU.
     *
     * @return identificador do cliente do backend THIMISU.
     */
    public String getClienteThimisu() {
        return clienteThimisu;
    }

    /**
     * Define o cliente OAuth autorizado às operações do THIMISU.
     *
     * @param clienteThimisuConfigurado identificador do cliente autorizado.
     */
    public void setClienteThimisu(final String clienteThimisuConfigurado) {
        this.clienteThimisu = clienteThimisuConfigurado;
    }

    /**
     * Obtém o cliente OAuth autorizado às operações de autorização.
     *
     * @return identificador do cliente de autorização.
     */
    public String getClienteAutorizacao() {
        return clienteAutorizacao;
    }

    /**
     * Define o cliente OAuth autorizado às operações de autorização.
     *
     * @param clienteAutorizacaoConfigurado identificador OAuth autorizado.
     */
    public void setClienteAutorizacao(
            final String clienteAutorizacaoConfigurado) {
        this.clienteAutorizacao = clienteAutorizacaoConfigurado;
    }

    /**
     * Obtém o cliente OAuth autorizado a consultar a pessoa em Pagamentos.
     *
     * @return identificador do cliente de Pagamentos.
     */
    public String getClientePagamento() {
        return clientePagamento;
    }

    /**
     * Define o cliente OAuth autorizado a consultar a pessoa em Pagamentos.
     *
     * @param clientePagamentoConfigurado identificador do cliente autorizado.
     */
    public void setClientePagamento(final String clientePagamentoConfigurado) {
        this.clientePagamento = clientePagamentoConfigurado;
    }
}
