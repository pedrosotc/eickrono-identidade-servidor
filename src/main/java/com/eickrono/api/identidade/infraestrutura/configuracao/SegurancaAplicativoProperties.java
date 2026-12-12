package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.modelo.PoliticaSegurancaAplicativo;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propriedades para correlação de sinais locais de segurança do app.
 */
@ConfigurationProperties(prefix = "identidade.seguranca.app")
public class SegurancaAplicativoProperties implements PoliticaSegurancaAplicativo {

    private boolean habilitado = true;
    private boolean modoObservacao = true;
    private int scoreMaximoPermitido = 69;
    private List<String> aplicacoesPermitidas = new ArrayList<>();

    public boolean isHabilitado() {
        return habilitado;
    }

    public void setHabilitado(final boolean habilitado) {
        this.habilitado = habilitado;
    }

    public boolean isModoObservacao() {
        return modoObservacao;
    }

    public void setModoObservacao(final boolean modoObservacao) {
        this.modoObservacao = modoObservacao;
    }

    public int getScoreMaximoPermitido() {
        return scoreMaximoPermitido;
    }

    public void setScoreMaximoPermitido(final int scoreMaximoPermitido) {
        this.scoreMaximoPermitido = scoreMaximoPermitido;
    }

    public List<String> getAplicacoesPermitidas() {
        return List.copyOf(aplicacoesPermitidas);
    }

    public void setAplicacoesPermitidas(final List<String> aplicacoesPermitidas) {
        this.aplicacoesPermitidas = aplicacoesPermitidas == null ? new ArrayList<>() : new ArrayList<>(aplicacoesPermitidas);
    }

    /**
     * Expõe a ativação da política à camada de aplicação.
     *
     * @return {@code true} quando a análise está habilitada.
     */
    @Override
    public boolean habilitado() {
        return isHabilitado();
    }

    /**
     * Expõe o modo de observação à camada de aplicação.
     *
     * @return {@code true} quando reprovações não bloqueiam o fluxo.
     */
    @Override
    public boolean modoObservacao() {
        return isModoObservacao();
    }

    /**
     * Expõe o limite de score pela abstração interna.
     *
     * @return score máximo permitido.
     */
    @Override
    public int scoreMaximoPermitido() {
        return getScoreMaximoPermitido();
    }

    /**
     * Expõe cópia imutável dos aplicativos autorizados.
     *
     * @return identificadores permitidos pela política.
     */
    @Override
    public List<String> aplicacoesPermitidas() {
        return getAplicacoesPermitidas();
    }
}
