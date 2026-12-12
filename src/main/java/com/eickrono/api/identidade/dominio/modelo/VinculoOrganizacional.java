package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public class VinculoOrganizacional {
    private Long id;
    private UUID cadastroId;
    private Long pessoaIdPerfil;
    private String perfilSistemaId;
    private String organizacaoId;
    private String nomeOrganizacao;
    private String conviteCodigo;
    private String emailConvidado;
    private boolean exigeContaSeparada;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;

    protected VinculoOrganizacional() {
    }

    public VinculoOrganizacional(final UUID cadastroId,
                                 final Long pessoaIdPerfil,
                                 final String perfilSistemaId,
                                 final String organizacaoId,
                                 final String nomeOrganizacao,
                                 final String conviteCodigo,
                                 final String emailConvidado,
                                 final boolean exigeContaSeparada,
                                 final OffsetDateTime criadoEm) {
        this.cadastroId = Objects.requireNonNull(cadastroId, "cadastroId é obrigatório");
        this.pessoaIdPerfil = Objects.requireNonNull(pessoaIdPerfil, "pessoaIdPerfil é obrigatório");
        this.perfilSistemaId = Objects.requireNonNull(perfilSistemaId, "perfilSistemaId é obrigatório");
        this.organizacaoId = Objects.requireNonNull(organizacaoId, "organizacaoId é obrigatório");
        this.nomeOrganizacao = Objects.requireNonNull(nomeOrganizacao, "nomeOrganizacao é obrigatório");
        this.conviteCodigo = Objects.requireNonNull(conviteCodigo, "conviteCodigo é obrigatório");
        this.emailConvidado = emailConvidado;
        this.exigeContaSeparada = exigeContaSeparada;
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");
        this.atualizadoEm = criadoEm;
    }

    /**
     * Retorna o identificador persistido do vínculo.
     *
     * @return identificador persistido, ou {@code null} antes da persistência.
     */
    public Long getId() {
        return id;
    }

    /**
     * Retorna o instante da última alteração do vínculo.
     *
     * @return instante da última alteração do vínculo.
     */
    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public UUID getCadastroId() {
        return cadastroId;
    }

    public Long getPessoaIdPerfil() {
        return pessoaIdPerfil;
    }

    public String getPerfilSistemaId() {
        return perfilSistemaId;
    }

    public String getOrganizacaoId() {
        return organizacaoId;
    }

    public String getNomeOrganizacao() {
        return nomeOrganizacao;
    }

    public String getConviteCodigo() {
        return conviteCodigo;
    }

    public String getEmailConvidado() {
        return emailConvidado;
    }

    public boolean isExigeContaSeparada() {
        return exigeContaSeparada;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }
}
