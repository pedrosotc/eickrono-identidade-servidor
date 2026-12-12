package com.eickrono.api.identidade.aplicacao.modelo;

import java.util.List;

/**
 * Define os limites usados pela aplicação para avaliar sinais de segurança
 * recebidos de um cliente móvel.
 */
public interface PoliticaSegurancaAplicativo {

    /**
     * Indica se a avaliação de segurança está ativa.
     *
     * @return {@code true} quando os sinais devem ser analisados.
     */
    boolean habilitado();

    /**
     * Indica se uma reprovação deve apenas ser observada, sem bloquear o fluxo.
     *
     * @return {@code true} quando a política opera em modo de observação.
     */
    boolean modoObservacao();

    /**
     * Informa o maior score de risco permitido antes do bloqueio.
     *
     * @return limite inteiro de risco aceito.
     */
    int scoreMaximoPermitido();

    /**
     * Retorna os identificadores de aplicativos autorizados.
     *
     * @return lista imutável ou vazia de identificadores aceitos.
     */
    List<String> aplicacoesPermitidas();
}
