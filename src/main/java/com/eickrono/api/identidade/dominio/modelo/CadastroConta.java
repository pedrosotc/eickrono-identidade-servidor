package com.eickrono.api.identidade.dominio.modelo;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public class CadastroConta {
    private Long id;
    private UUID cadastroId;
    private String protocoloSuporte;
    private String subjectRemoto;
    private Long pessoaIdPerfil;
    private String perfilSistemaId;
    private String nomeCompleto;
    private TipoPessoaCadastro tipoPessoa;
    private String nomeFantasia;
    private String usuario;
    private SexoPessoaCadastro sexo;
    private String paisNascimento;
    private LocalDate dataNascimento;
    private String emailPrincipal;
    private String telefonePrincipal;
    private CanalValidacaoTelefoneCadastro canalValidacaoTelefone;
    private StatusCadastroConta status;
    private String codigoEmailHash;
    private OffsetDateTime codigoEmailGeradoEm;
    private OffsetDateTime codigoEmailExpiraEm;
    private int tentativasConfirmacaoEmail;
    private int reenviosEmail;
    private OffsetDateTime emailConfirmadoEm;
    private String codigoTelefoneHash;
    private OffsetDateTime codigoTelefoneGeradoEm;
    private OffsetDateTime codigoTelefoneExpiraEm;
    private OffsetDateTime telefoneConfirmadoEm;
    private String sistemaSolicitante;
    private String ipSolicitante;
    private String userAgentSolicitante;
    private Long clienteEcossistemaId;
    private String localeSolicitante;
    private String timeZoneSolicitante;
    private String tipoProdutoExibicao;
    private String produtoExibicao;
    private String canalExibicao;
    private String empresaExibicao;
    private String ambienteExibicao;
    private boolean exigeValidacaoTelefoneSnapshot;
    private String conviteOrganizacionalCodigo;
    private String conviteOrganizacionalOrganizacaoId;
    private String conviteOrganizacionalNomeOrganizacao;
    private String conviteOrganizacionalEmailConvidado;
    private Boolean conviteOrganizacionalExigeContaSeparada;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;

    protected CadastroConta() {
        // construtor do JPA
    }

    public CadastroConta(final UUID cadastroId,
                         final String subjectRemoto,
                         final TipoPessoaCadastro tipoPessoa,
                         final String nomeCompleto,
                         final String nomeFantasia,
                         final String usuario,
                         final SexoPessoaCadastro sexo,
                         final String paisNascimento,
                         final LocalDate dataNascimento,
                         final String emailPrincipal,
                         final String telefonePrincipal,
                         final CanalValidacaoTelefoneCadastro canalValidacaoTelefone,
                         final String codigoEmailHash,
                         final OffsetDateTime codigoEmailGeradoEm,
                         final OffsetDateTime codigoEmailExpiraEm,
                         final String sistemaSolicitante,
                         final String ipSolicitante,
                         final String userAgentSolicitante,
                         final OffsetDateTime criadoEm,
                         final OffsetDateTime atualizadoEm) {
        this(
                cadastroId,
                subjectRemoto,
                tipoPessoa,
                nomeCompleto,
                nomeFantasia,
                usuario,
                sexo,
                paisNascimento,
                dataNascimento,
                emailPrincipal,
                telefonePrincipal,
                canalValidacaoTelefone,
                codigoEmailHash,
                codigoEmailGeradoEm,
                codigoEmailExpiraEm,
                sistemaSolicitante,
                ipSolicitante,
                userAgentSolicitante,
                criadoEm,
                atualizadoEm,
                null
        );
    }

    public CadastroConta(final UUID cadastroId,
                         final String subjectRemoto,
                         final TipoPessoaCadastro tipoPessoa,
                         final String nomeCompleto,
                         final String nomeFantasia,
                         final String usuario,
                         final SexoPessoaCadastro sexo,
                         final String paisNascimento,
                         final LocalDate dataNascimento,
                         final String emailPrincipal,
                         final String telefonePrincipal,
                         final CanalValidacaoTelefoneCadastro canalValidacaoTelefone,
                         final String codigoEmailHash,
                         final OffsetDateTime codigoEmailGeradoEm,
                         final OffsetDateTime codigoEmailExpiraEm,
                         final String sistemaSolicitante,
                         final String ipSolicitante,
                         final String userAgentSolicitante,
                         final OffsetDateTime criadoEm,
                         final OffsetDateTime atualizadoEm,
                         final ContextoSolicitacaoFluxoPublico contextoSolicitacao) {
        this.cadastroId = Objects.requireNonNull(cadastroId, "cadastroId é obrigatório");
        this.protocoloSuporte = ProtocoloSuporte.gerarCadastro();
        this.subjectRemoto = Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório");
        this.tipoPessoa = Objects.requireNonNull(tipoPessoa, "tipoPessoa é obrigatório");
        this.nomeCompleto = Objects.requireNonNull(nomeCompleto, "nomeCompleto é obrigatório");
        this.nomeFantasia = nomeFantasia;
        this.usuario = Objects.requireNonNull(usuario, "usuario é obrigatório");
        this.sexo = sexo;
        this.paisNascimento = paisNascimento;
        this.dataNascimento = dataNascimento;
        this.emailPrincipal = Objects.requireNonNull(emailPrincipal, "emailPrincipal é obrigatório");
        this.telefonePrincipal = telefonePrincipal;
        this.canalValidacaoTelefone = canalValidacaoTelefone;
        this.status = StatusCadastroConta.PENDENTE_EMAIL;
        this.codigoEmailHash = Objects.requireNonNull(codigoEmailHash, "codigoEmailHash é obrigatório");
        this.codigoEmailGeradoEm = Objects.requireNonNull(codigoEmailGeradoEm, "codigoEmailGeradoEm é obrigatório");
        this.codigoEmailExpiraEm = Objects.requireNonNull(codigoEmailExpiraEm, "codigoEmailExpiraEm é obrigatório");
        this.tentativasConfirmacaoEmail = 0;
        this.reenviosEmail = 0;
        this.sistemaSolicitante = Objects.requireNonNull(sistemaSolicitante, "sistemaSolicitante é obrigatório");
        this.ipSolicitante = ipSolicitante;
        this.userAgentSolicitante = userAgentSolicitante;
        aplicarContextoSolicitacao(contextoSolicitacao);
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public Long getId() {
        return id;
    }

    public UUID getCadastroId() {
        return cadastroId;
    }

    public String getProtocoloSuporte() {
        return protocoloSuporte;
    }

    public String getSubjectRemoto() {
        return subjectRemoto;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public Long getPessoaIdPerfil() {
        return pessoaIdPerfil;
    }

    public String getPerfilSistemaId() {
        return perfilSistemaId;
    }

    public String getEmailPrincipal() {
        return emailPrincipal;
    }

    public TipoPessoaCadastro getTipoPessoa() {
        return tipoPessoa;
    }

    public String getNomeFantasia() {
        return nomeFantasia;
    }

    public String getUsuario() {
        return usuario;
    }

    public SexoPessoaCadastro getSexo() {
        return sexo;
    }

    public String getPaisNascimento() {
        return paisNascimento;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public String getTelefonePrincipal() {
        return telefonePrincipal;
    }

    public CanalValidacaoTelefoneCadastro getCanalValidacaoTelefone() {
        return canalValidacaoTelefone;
    }

    public StatusCadastroConta getStatus() {
        return status;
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

    public OffsetDateTime getEmailConfirmadoEm() {
        return emailConfirmadoEm;
    }

    public String getCodigoTelefoneHash() {
        return codigoTelefoneHash;
    }

    public OffsetDateTime getCodigoTelefoneGeradoEm() {
        return codigoTelefoneGeradoEm;
    }

    public OffsetDateTime getCodigoTelefoneExpiraEm() {
        return codigoTelefoneExpiraEm;
    }

    public OffsetDateTime getTelefoneConfirmadoEm() {
        return telefoneConfirmadoEm;
    }

    public String getSistemaSolicitante() {
        return sistemaSolicitante;
    }

    public String getIpSolicitante() {
        return ipSolicitante;
    }

    public String getUserAgentSolicitante() {
        return userAgentSolicitante;
    }

    public Long getClienteEcossistemaId() {
        return clienteEcossistemaId;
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

    public boolean getExigeValidacaoTelefoneSnapshot() {
        return exigeValidacaoTelefoneSnapshot;
    }

    public String getConviteOrganizacionalCodigo() {
        return conviteOrganizacionalCodigo;
    }

    public String getConviteOrganizacionalOrganizacaoId() {
        return conviteOrganizacionalOrganizacaoId;
    }

    public String getConviteOrganizacionalNomeOrganizacao() {
        return conviteOrganizacionalNomeOrganizacao;
    }

    public String getConviteOrganizacionalEmailConvidado() {
        return conviteOrganizacionalEmailConvidado;
    }

    public boolean isConviteOrganizacionalExigeContaSeparada() {
        return Boolean.TRUE.equals(conviteOrganizacionalExigeContaSeparada);
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public boolean emailJaConfirmado() {
        return emailConfirmadoEm != null;
    }

    public boolean possuiTelefoneParaValidacao() {
        return exigeValidacaoTelefoneSnapshot && telefonePrincipal != null && !telefonePrincipal.isBlank();
    }

    public boolean telefoneJaConfirmado() {
        return telefoneConfirmadoEm != null;
    }

    public boolean etapaTelefoneConcluida() {
        return !possuiTelefoneParaValidacao() || telefoneJaConfirmado();
    }

    public boolean codigoEmailExpirado(final OffsetDateTime instante) {
        return codigoEmailExpiraEm.isBefore(Objects.requireNonNull(instante, "instante é obrigatório"));
    }

    public void registrarTentativaConfirmacao(final OffsetDateTime atualizadoEm) {
        this.tentativasConfirmacaoEmail += 1;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void marcarEmailConfirmado(final OffsetDateTime confirmadoEm) {
        OffsetDateTime instante = Objects.requireNonNull(confirmadoEm, "confirmadoEm é obrigatório");
        this.status = StatusCadastroConta.EMAIL_CONFIRMADO;
        this.emailConfirmadoEm = instante;
        this.atualizadoEm = instante;
    }

    public boolean codigoTelefoneExpirado(final OffsetDateTime instante) {
        if (!possuiTelefoneParaValidacao() || codigoTelefoneExpiraEm == null) {
            return false;
        }
        return codigoTelefoneExpiraEm.isBefore(Objects.requireNonNull(instante, "instante é obrigatório"));
    }

    public boolean ultrapassouReenviosEmail(final int reenviosMaximos) {
        return reenviosEmail >= reenviosMaximos;
    }

    public void atualizarCodigoEmail(final String codigoEmailHash,
                                     final OffsetDateTime codigoEmailGeradoEm,
                                     final OffsetDateTime codigoEmailExpiraEm,
                                     final OffsetDateTime atualizadoEm) {
        this.codigoEmailHash = Objects.requireNonNull(codigoEmailHash, "codigoEmailHash é obrigatório");
        this.codigoEmailGeradoEm = Objects.requireNonNull(
                codigoEmailGeradoEm, "codigoEmailGeradoEm é obrigatório");
        this.codigoEmailExpiraEm = Objects.requireNonNull(
                codigoEmailExpiraEm, "codigoEmailExpiraEm é obrigatório");
        this.reenviosEmail += 1;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void definirCodigoTelefone(final String codigoTelefoneHash,
                                      final OffsetDateTime codigoTelefoneGeradoEm,
                                      final OffsetDateTime codigoTelefoneExpiraEm,
                                      final OffsetDateTime atualizadoEm) {
        this.codigoTelefoneHash = Objects.requireNonNull(codigoTelefoneHash, "codigoTelefoneHash é obrigatório");
        this.codigoTelefoneGeradoEm = Objects.requireNonNull(
                codigoTelefoneGeradoEm, "codigoTelefoneGeradoEm é obrigatório");
        this.codigoTelefoneExpiraEm = Objects.requireNonNull(
                codigoTelefoneExpiraEm, "codigoTelefoneExpiraEm é obrigatório");
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void marcarContatosConfirmados(final OffsetDateTime confirmadoEm) {
        OffsetDateTime instante = Objects.requireNonNull(confirmadoEm, "confirmadoEm é obrigatório");
        this.status = StatusCadastroConta.EMAIL_CONFIRMADO;
        this.emailConfirmadoEm = instante;
        if (possuiTelefoneParaValidacao()) {
            this.telefoneConfirmadoEm = instante;
        }
        this.atualizadoEm = instante;
    }

    public void definirPessoaIdPerfil(final Long pessoaIdPerfil, final OffsetDateTime atualizadoEm) {
        this.pessoaIdPerfil = pessoaIdPerfil;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void definirProvisionamentoPerfil(final Long pessoaIdPerfil,
                                             final String perfilSistemaId,
                                             final OffsetDateTime atualizadoEm) {
        this.pessoaIdPerfil = pessoaIdPerfil;
        this.perfilSistemaId = perfilSistemaId;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void definirConviteOrganizacionalPendente(final String codigo,
                                                     final String organizacaoId,
                                                     final String nomeOrganizacao,
                                                     final String emailConvidado,
                                                     final boolean exigeContaSeparada,
                                                     final OffsetDateTime atualizadoEm) {
        this.conviteOrganizacionalCodigo = Objects.requireNonNull(codigo, "codigo é obrigatório");
        this.conviteOrganizacionalOrganizacaoId = Objects.requireNonNull(
                organizacaoId, "organizacaoId é obrigatório");
        this.conviteOrganizacionalNomeOrganizacao = Objects.requireNonNull(
                nomeOrganizacao, "nomeOrganizacao é obrigatório");
        this.conviteOrganizacionalEmailConvidado = emailConvidado;
        this.conviteOrganizacionalExigeContaSeparada = exigeContaSeparada;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void registrarProjetoFluxoPublico(final Long clienteEcossistemaId,
                                             final boolean exigeValidacaoTelefoneSnapshot,
                                             final OffsetDateTime atualizadoEm) {
        this.clienteEcossistemaId = clienteEcossistemaId;
        this.exigeValidacaoTelefoneSnapshot = exigeValidacaoTelefoneSnapshot;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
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
