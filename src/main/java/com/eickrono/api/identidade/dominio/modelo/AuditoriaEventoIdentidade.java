package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;

/**
 * Registro de auditoria para eventos sensíveis da API de Identidade.
 */
public class AuditoriaEventoIdentidade {

    private Long id;
    private String tipoEvento;
    private String sujeito;
    private OffsetDateTime registradoEm;
    private String detalhes;

    protected AuditoriaEventoIdentidade() {
    }

    public AuditoriaEventoIdentidade(String tipoEvento, String sujeito, OffsetDateTime registradoEm, String detalhes) {
        this.tipoEvento = tipoEvento;
        this.sujeito = sujeito;
        this.registradoEm = registradoEm;
        this.detalhes = detalhes;
    }

    public Long getId() {
        return id;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public String getSujeito() {
        return sujeito;
    }

    public OffsetDateTime getRegistradoEm() {
        return registradoEm;
    }

    public String getDetalhes() {
        return detalhes;
    }
}
