package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public class RecuperacaoSenha {
    private Long id;
    private UUID fluxoId;
    private String protocoloSuporte;
    private String subjectRemoto;
    private String emailPrincipal;
    private String codigoEmailHash;
    private OffsetDateTime codigoEmailGeradoEm;
    private OffsetDateTime codigoEmailExpiraEm;
    private int tentativasConfirmacaoEmail;
    private int reenviosEmail;
    private OffsetDateTime codigoConfirmadoEm;
    private OffsetDateTime senhaRedefinidaEm;
    private String localeSolicitante;
    private String timeZoneSolicitante;
    private String tipoProdutoExibicao;
    private String produtoExibicao;
    private String canalExibicao;
    private String empresaExibicao;
    private String ambienteExibicao;
    private Long clienteEcossistemaId;
    private boolean exigeValidacaoTelefoneSnapshot;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;

    protected RecuperacaoSenha() {
        // construtor do JPA
    }

    public RecuperacaoSenha(final UUID fluxoId,
                            final String subjectRemoto,
                            final String emailPrincipal,
                            final String codigoEmailHash,
                            final OffsetDateTime codigoEmailGeradoEm,
                            final OffsetDateTime codigoEmailExpiraEm,
                            final OffsetDateTime criadoEm,
                            final OffsetDateTime atualizadoEm) {
        this(
                fluxoId,
                subjectRemoto,
                emailPrincipal,
                codigoEmailHash,
                codigoEmailGeradoEm,
                codigoEmailExpiraEm,
                criadoEm,
                atualizadoEm,
                null
        );
    }

    public RecuperacaoSenha(final UUID fluxoId,
                            final String subjectRemoto,
                            final String emailPrincipal,
                            final String codigoEmailHash,
                            final OffsetDateTime codigoEmailGeradoEm,
                            final OffsetDateTime codigoEmailExpiraEm,
                            final OffsetDateTime criadoEm,
                            final OffsetDateTime atualizadoEm,
                            final ContextoSolicitacaoFluxoPublico contextoSolicitacao) {
        this.fluxoId = Objects.requireNonNull(fluxoId, "fluxoId é obrigatório");
        this.protocoloSuporte = ProtocoloSuporte.gerarRecuperacaoSenha();
        this.subjectRemoto = subjectRemoto;
        this.emailPrincipal = Objects.requireNonNull(emailPrincipal, "emailPrincipal é obrigatório");
        this.codigoEmailHash = Objects.requireNonNull(codigoEmailHash, "codigoEmailHash é obrigatório");
        this.codigoEmailGeradoEm = Objects.requireNonNull(codigoEmailGeradoEm, "codigoEmailGeradoEm é obrigatório");
        this.codigoEmailExpiraEm = Objects.requireNonNull(codigoEmailExpiraEm, "codigoEmailExpiraEm é obrigatório");
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
        this.tentativasConfirmacaoEmail = 0;
        this.reenviosEmail = 0;
        aplicarContextoSolicitacao(contextoSolicitacao);
    }

    public Long getId() {
        return id;
    }

    public UUID getFluxoId() {
        return fluxoId;
    }

    public String getSubjectRemoto() {
        return subjectRemoto;
    }

    public String getProtocoloSuporte() {
        return protocoloSuporte;
    }

    public String getEmailPrincipal() {
        return emailPrincipal;
    }

    public String getCodigoEmailHash() {
        return codigoEmailHash;
    }

    public OffsetDateTime getCodigoEmailGeradoEm() {
        return codigoEmailGeradoEm;
    }

    public OffsetDateTime getCodigoEmailExpiraEm() {
        return codigoEmailExpiraEm;
    }

    public int getTentativasConfirmacaoEmail() {
        return tentativasConfirmacaoEmail;
    }

    public int getReenviosEmail() {
        return reenviosEmail;
    }

    public OffsetDateTime getCodigoConfirmadoEm() {
        return codigoConfirmadoEm;
    }

    public OffsetDateTime getSenhaRedefinidaEm() {
        return senhaRedefinidaEm;
    }

    public String getLocaleSolicitante() {
        return localeSolicitante;
    }

    public String getTimeZoneSolicitante() {
        return timeZoneSolicitante;
    }

    public String getTipoProdutoExibicao() {
        return tipoProdutoExibicao;
    }

    public String getProdutoExibicao() {
        return produtoExibicao;
    }

    public String getCanalExibicao() {
        return canalExibicao;
    }

    public String getEmpresaExibicao() {
        return empresaExibicao;
    }

    public String getAmbienteExibicao() {
        return ambienteExibicao;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public Long getClienteEcossistemaId() {
        return clienteEcossistemaId;
    }

    public boolean getExigeValidacaoTelefoneSnapshot() {
        return exigeValidacaoTelefoneSnapshot;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public boolean codigoExpirado(final OffsetDateTime agora) {
        return codigoEmailExpiraEm != null && agora != null && agora.isAfter(codigoEmailExpiraEm);
    }

    public boolean codigoJaConfirmado() {
        return codigoConfirmadoEm != null;
    }

    public boolean senhaJaRedefinida() {
        return senhaRedefinidaEm != null;
    }

    public boolean ultrapassouReenviosEmail(final int reenviosMaximos) {
        return reenviosEmail >= reenviosMaximos;
    }

    public boolean possuiDestinoReal() {
        return subjectRemoto != null && !subjectRemoto.isBlank();
    }

    public void registrarTentativaConfirmacao(final OffsetDateTime atualizadoEm) {
        tentativasConfirmacaoEmail++;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void atualizarCodigoEmail(final String codigoEmailHash,
                                     final OffsetDateTime codigoEmailGeradoEm,
                                     final OffsetDateTime codigoEmailExpiraEm,
                                     final OffsetDateTime atualizadoEm) {
        this.codigoEmailHash = Objects.requireNonNull(codigoEmailHash, "codigoEmailHash é obrigatório");
        this.codigoEmailGeradoEm = Objects.requireNonNull(codigoEmailGeradoEm, "codigoEmailGeradoEm é obrigatório");
        this.codigoEmailExpiraEm = Objects.requireNonNull(codigoEmailExpiraEm, "codigoEmailExpiraEm é obrigatório");
        this.codigoConfirmadoEm = null;
        this.reenviosEmail++;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void marcarCodigoConfirmado(final OffsetDateTime atualizadoEm) {
        this.codigoConfirmadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
        this.atualizadoEm = atualizadoEm;
    }

    public void marcarSenhaRedefinida(final OffsetDateTime atualizadoEm) {
        this.senhaRedefinidaEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
        this.atualizadoEm = atualizadoEm;
    }

    public void registrarProjetoFluxoPublico(final Long clienteEcossistemaId,
                                             final boolean exigeValidacaoTelefoneSnapshot) {
        this.clienteEcossistemaId = Objects.requireNonNull(
                clienteEcossistemaId, "clienteEcossistemaId é obrigatório");
        this.exigeValidacaoTelefoneSnapshot = exigeValidacaoTelefoneSnapshot;
    }

    private void aplicarContextoSolicitacao(final ContextoSolicitacaoFluxoPublico contextoSolicitacao) {
        if (contextoSolicitacao == null) {
            return;
        }
        ContextoSolicitacaoFluxoPublico contexto = contextoSolicitacao.sanitizado();
        this.localeSolicitante = contexto.locale();
        this.timeZoneSolicitante = contexto.timeZone();
        this.tipoProdutoExibicao = contexto.tipoProdutoExibicao();
        this.produtoExibicao = contexto.produtoExibicao();
        this.canalExibicao = contexto.canalExibicao();
        this.empresaExibicao = contexto.empresaExibicao();
        this.ambienteExibicao = contexto.ambienteExibicao();
    }
}
