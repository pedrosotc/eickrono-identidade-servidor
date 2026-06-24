package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Forma de acesso vinculada à pessoa, como e-mail/senha ou login social.
 */
public class FormaAcesso {

    private Long id;

    private Pessoa pessoa;

    private TipoFormaAcesso tipo;

    private String provedor;

    private String identificador;

    private boolean principal;

    private OffsetDateTime criadoEm;

    private OffsetDateTime verificadoEm;

    private String nomeExibicaoExterno;

    private String urlAvatarExterno;

    private OffsetDateTime avatarExternoAtualizadoEm;

    protected FormaAcesso() {
        // Construtor protegido para serialização/frameworks.
    }

    public FormaAcesso(Pessoa pessoa, TipoFormaAcesso tipo, String provedor, String identificador,
                       boolean principal, OffsetDateTime criadoEm, OffsetDateTime verificadoEm) {
        this(pessoa, tipo, provedor, identificador, principal, criadoEm, verificadoEm, null, null, null);
    }

    public FormaAcesso(Pessoa pessoa, TipoFormaAcesso tipo, String provedor, String identificador,
                       boolean principal, OffsetDateTime criadoEm, OffsetDateTime verificadoEm,
                       String nomeExibicaoExterno, String urlAvatarExterno, OffsetDateTime avatarExternoAtualizadoEm) {
        this.pessoa = Objects.requireNonNull(pessoa, "pessoa é obrigatória");
        this.tipo = Objects.requireNonNull(tipo, "tipo é obrigatório");
        this.provedor = Objects.requireNonNull(provedor, "provedor é obrigatório");
        this.identificador = Objects.requireNonNull(identificador, "identificador é obrigatório");
        this.principal = principal;
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");
        this.verificadoEm = verificadoEm;
        this.nomeExibicaoExterno = nomeExibicaoExterno;
        this.urlAvatarExterno = urlAvatarExterno;
        this.avatarExternoAtualizadoEm = avatarExternoAtualizadoEm;
    }

    public Long getId() {
        return id;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public TipoFormaAcesso getTipo() {
        return tipo;
    }

    public String getProvedor() {
        return provedor;
    }

    public String getIdentificador() {
        return identificador;
    }

    public boolean isPrincipal() {
        return principal;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public OffsetDateTime getVerificadoEm() {
        return verificadoEm;
    }

    public String getNomeExibicaoExterno() {
        return nomeExibicaoExterno;
    }

    public String getUrlAvatarExterno() {
        return urlAvatarExterno;
    }

    public OffsetDateTime getAvatarExternoAtualizadoEm() {
        return avatarExternoAtualizadoEm;
    }

    public void atualizarIdentificador(String novoIdentificador, boolean novoPrincipal, OffsetDateTime novoVerificadoEm) {
        this.identificador = Objects.requireNonNull(novoIdentificador, "identificador é obrigatório");
        this.principal = novoPrincipal;
        this.verificadoEm = novoVerificadoEm;
    }

    public void atualizarDadosExternos(final String nomeExibicaoExterno,
                                       final String urlAvatarExterno,
                                       final OffsetDateTime atualizadoEm) {
        if (nomeExibicaoExterno != null && !nomeExibicaoExterno.isBlank()) {
            this.nomeExibicaoExterno = nomeExibicaoExterno.trim();
        }
        String urlNormalizada = normalizarOpcional(urlAvatarExterno);
        this.urlAvatarExterno = urlNormalizada;
        if (urlNormalizada != null) {
            this.avatarExternoAtualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
        }
    }

    private String normalizarOpcional(final String valor) {
        if (valor == null) {
            return null;
        }
        String texto = valor.trim();
        return texto.isEmpty() ? null : texto;
    }
}
