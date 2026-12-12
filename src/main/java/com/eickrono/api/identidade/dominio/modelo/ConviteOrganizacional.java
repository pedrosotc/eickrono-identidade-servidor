package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Objects;

public class ConviteOrganizacional {
    private Long id;
    private String codigo;
    private String organizacaoId;
    private String nomeOrganizacao;
    private String emailConvidado;
    private String nomeConvidado;
    private boolean exigeContaSeparada;
    private StatusConviteOrganizacional status;
    private OffsetDateTime expiraEm;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;

    protected ConviteOrganizacional() {
    }

    public ConviteOrganizacional(final String codigo,
                                 final String organizacaoId,
                                 final String nomeOrganizacao,
                                 final String emailConvidado,
                                 final String nomeConvidado,
                                 final boolean exigeContaSeparada,
                                 final OffsetDateTime expiraEm) {
        this.codigo = normalizarCodigo(codigo);
        this.organizacaoId = normalizarObrigatorio(organizacaoId, "organizacaoId");
        this.nomeOrganizacao = normalizarObrigatorio(nomeOrganizacao, "nomeOrganizacao");
        this.emailConvidado = normalizarOpcional(emailConvidado);
        this.nomeConvidado = normalizarOpcional(nomeConvidado);
        this.exigeContaSeparada = exigeContaSeparada;
        this.status = StatusConviteOrganizacional.ATIVO;
        this.expiraEm = Objects.requireNonNull(expiraEm, "expiraEm e obrigatorio");
        this.criadoEm = OffsetDateTime.now();
        this.atualizadoEm = this.criadoEm;
    }

    /**
     * Retorna o identificador persistido do convite.
     *
     * @return identificador persistido, ou {@code null} antes da persistência.
     */
    public Long getId() {
        return id;
    }

    /**
     * Retorna o instante da última alteração do convite.
     *
     * @return instante da última alteração do convite.
     */
    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getOrganizacaoId() {
        return organizacaoId;
    }

    public String getNomeOrganizacao() {
        return nomeOrganizacao;
    }

    public String getEmailConvidado() {
        return emailConvidado;
    }

    public String getNomeConvidado() {
        return nomeConvidado;
    }

    public boolean isExigeContaSeparada() {
        return exigeContaSeparada;
    }

    public StatusConviteOrganizacional getStatus() {
        return status;
    }

    public OffsetDateTime getExpiraEm() {
        return expiraEm;
    }

    public boolean estaExpirado(final OffsetDateTime referencia) {
        return expiraEm.isBefore(Objects.requireNonNull(referencia, "referencia e obrigatoria"));
    }

    public boolean estaDisponivel(final OffsetDateTime referencia) {
        return status == StatusConviteOrganizacional.ATIVO && !estaExpirado(referencia);
    }

    public void atualizarStatus(final StatusConviteOrganizacional novoStatus) {
        this.status = Objects.requireNonNull(novoStatus, "novoStatus e obrigatorio");
        this.atualizadoEm = OffsetDateTime.now();
    }

    public void marcarConsumido() {
        atualizarStatus(StatusConviteOrganizacional.CONSUMIDO);
    }

    private static String normalizarCodigo(final String codigo) {
        String valor = normalizarObrigatorio(codigo, "codigo");
        return valor.toUpperCase(Locale.ROOT);
    }

    private static String normalizarObrigatorio(final String valor, final String campo) {
        String texto = Objects.requireNonNull(valor, campo + " e obrigatorio").trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(campo + " e obrigatorio");
        }
        return texto;
    }

    private static String normalizarOpcional(final String valor) {
        if (valor == null) {
            return null;
        }
        String texto = valor.trim();
        return texto.isEmpty() ? null : texto;
    }
}
