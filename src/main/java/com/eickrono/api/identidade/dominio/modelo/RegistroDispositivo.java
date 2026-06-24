package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Entidade responsável por acompanhar o ciclo de vida do registro de um dispositivo móvel.
 */
public class RegistroDispositivo {

    private UUID id;

    private String usuarioSub;

    private Long pessoaIdPerfil;

    private String email;

    private String telefone;

    private String fingerprint;

    private String plataforma;

    private String versaoAplicativo;

    private String chavePublica;

    private StatusRegistroDispositivo status;

    private OffsetDateTime criadoEm;

    private OffsetDateTime expiraEm;

    private OffsetDateTime confirmadoEm;

    private OffsetDateTime canceladoEm;

    private int reenvios;

    private Set<CodigoVerificacao> codigos = new HashSet<>();

    protected RegistroDispositivo() {
        // Construtor protegido para serialização/frameworks.
    }

    public RegistroDispositivo(UUID id,
                               String usuarioSub,
                               Long pessoaIdPerfil,
                               String email,
                               String telefone,
                               String fingerprint,
                               String plataforma,
                               String versaoAplicativo,
                               String chavePublica,
                               StatusRegistroDispositivo status,
                               OffsetDateTime criadoEm,
                               OffsetDateTime expiraEm) {
        this(
                id,
                usuarioSub,
                pessoaIdPerfil,
                email,
                telefone,
                fingerprint,
                plataforma,
                versaoAplicativo,
                chavePublica,
                status,
                criadoEm,
                expiraEm,
                null,
                null,
                0
        );
    }

    public RegistroDispositivo(UUID id,
                               String usuarioSub,
                               Long pessoaIdPerfil,
                               String email,
                               String telefone,
                               String fingerprint,
                               String plataforma,
                               String versaoAplicativo,
                               String chavePublica,
                               StatusRegistroDispositivo status,
                               OffsetDateTime criadoEm,
                               OffsetDateTime expiraEm,
                               OffsetDateTime confirmadoEm,
                               OffsetDateTime canceladoEm,
                               int reenvios) {
        this.id = Objects.requireNonNull(id, "id é obrigatório");
        this.usuarioSub = usuarioSub;
        this.pessoaIdPerfil = pessoaIdPerfil;
        this.email = Objects.requireNonNull(email, "email é obrigatório");
        this.telefone = telefone;
        this.fingerprint = Objects.requireNonNull(fingerprint, "fingerprint é obrigatório");
        this.plataforma = Objects.requireNonNull(plataforma, "plataforma é obrigatória");
        this.versaoAplicativo = versaoAplicativo;
        this.chavePublica = chavePublica;
        this.status = Objects.requireNonNull(status, "status é obrigatório");
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");
        this.expiraEm = Objects.requireNonNull(expiraEm, "expiraEm é obrigatório");
        this.confirmadoEm = confirmadoEm;
        this.canceladoEm = canceladoEm;
        this.reenvios = reenvios;
    }

    public RegistroDispositivo(final UUID id,
                               final String usuarioSub,
                               final String email,
                               final String telefone,
                               final String fingerprint,
                               final String plataforma,
                               final String versaoAplicativo,
                               final String chavePublica,
                               final StatusRegistroDispositivo status,
                               final OffsetDateTime criadoEm,
                               final OffsetDateTime expiraEm) {
        this(
                id,
                usuarioSub,
                null,
                email,
                telefone,
                fingerprint,
                plataforma,
                versaoAplicativo,
                chavePublica,
                status,
                criadoEm,
                expiraEm
        );
    }

    public UUID getId() {
        return id;
    }

    public Optional<String> getUsuarioSub() {
        return Optional.ofNullable(usuarioSub);
    }

    public void definirUsuarioSub(String novoUsuarioSub) {
        this.usuarioSub = novoUsuarioSub;
    }

    public Optional<Long> getPessoaIdPerfil() {
        return Optional.ofNullable(pessoaIdPerfil);
    }

    public void definirPessoaIdPerfil(final Long novoPessoaIdPerfil) {
        this.pessoaIdPerfil = novoPessoaIdPerfil;
    }

    public String getEmail() {
        return email;
    }

    public Optional<String> getTelefone() {
        return Optional.ofNullable(telefone);
    }

    public String getFingerprint() {
        return fingerprint;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public Optional<String> getVersaoAplicativo() {
        return Optional.ofNullable(versaoAplicativo);
    }

    public Optional<String> getChavePublica() {
        return Optional.ofNullable(chavePublica);
    }

    public StatusRegistroDispositivo getStatus() {
        return status;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public OffsetDateTime getExpiraEm() {
        return expiraEm;
    }

    public Optional<OffsetDateTime> getConfirmadoEm() {
        return Optional.ofNullable(confirmadoEm);
    }

    public Optional<OffsetDateTime> getCanceladoEm() {
        return Optional.ofNullable(canceladoEm);
    }

    public int getReenvios() {
        return reenvios;
    }

    public Set<CodigoVerificacao> getCodigos() {
        return Collections.unmodifiableSet(codigos);
    }

    public void adicionarCodigo(CodigoVerificacao codigo) {
        codigos.add(codigo);
        codigo.definirRegistro(this);
    }

    public Optional<CodigoVerificacao> codigoPorCanal(CanalVerificacao canal) {
        return codigos.stream()
                .filter(codigo -> codigo.getCanal() == canal)
                .findFirst();
    }

    public Map<CanalVerificacao, CodigoVerificacao> codigosPorCanal() {
        Map<CanalVerificacao, CodigoVerificacao> mapa = new EnumMap<>(CanalVerificacao.class);
        for (CodigoVerificacao codigo : codigos) {
            mapa.put(codigo.getCanal(), codigo);
        }
        return Collections.unmodifiableMap(mapa);
    }

    public void definirStatus(StatusRegistroDispositivo novoStatus, OffsetDateTime momento) {
        this.status = Objects.requireNonNull(novoStatus, "novoStatus é obrigatório");
        if (novoStatus == StatusRegistroDispositivo.CONFIRMADO) {
            this.confirmadoEm = momento;
        } else if (novoStatus == StatusRegistroDispositivo.EXPIRADO
                || novoStatus == StatusRegistroDispositivo.BLOQUEADO
                || novoStatus == StatusRegistroDispositivo.CANCELADO) {
            this.canceladoEm = momento;
        }
    }

    public void atualizarExpiracao(OffsetDateTime novaData) {
        this.expiraEm = Objects.requireNonNull(novaData, "novaData é obrigatória");
    }

    public void incrementarReenvios() {
        this.reenvios += 1;
    }
}
