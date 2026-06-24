package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Agregado principal de identidade do usuário.
 */
public class Pessoa {

    private Long id;

    private String sub;

    private String email;

    private String nome;

    private Set<String> perfis;

    private Set<String> papeis;

    private OffsetDateTime atualizadoEm;

    protected Pessoa() {
        // Construtor protegido para serialização/frameworks.
    }

    public Pessoa(String sub, String email, String nome, Set<String> perfis, Set<String> papeis,
                  OffsetDateTime atualizadoEm) {
        this.sub = Objects.requireNonNull(sub, "sub é obrigatório");
        this.email = Objects.requireNonNull(email, "email é obrigatório");
        this.nome = Objects.requireNonNull(nome, "nome é obrigatório");
        this.perfis = new LinkedHashSet<>(perfis == null ? Set.of() : perfis);
        this.papeis = new LinkedHashSet<>(papeis == null ? Set.of() : papeis);
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public Long getId() {
        return id;
    }

    public String getSub() {
        return sub;
    }

    public String getEmail() {
        return email;
    }

    public String getNome() {
        return nome;
    }

    public Set<String> getPerfis() {
        return Set.copyOf(perfis);
    }

    public Set<String> getPapeis() {
        return Set.copyOf(papeis);
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void atualizar(String novoEmail, String novoNome, Set<String> novosPerfis,
                          Set<String> novosPapeis, OffsetDateTime novoAtualizadoEm) {
        this.email = Objects.requireNonNull(novoEmail, "email é obrigatório");
        this.nome = Objects.requireNonNull(novoNome, "nome é obrigatório");
        this.perfis = new LinkedHashSet<>(novosPerfis == null ? Set.of() : novosPerfis);
        this.papeis = new LinkedHashSet<>(novosPapeis == null ? Set.of() : novosPapeis);
        this.atualizadoEm = Objects.requireNonNull(novoAtualizadoEm, "atualizadoEm é obrigatório");
    }
}
