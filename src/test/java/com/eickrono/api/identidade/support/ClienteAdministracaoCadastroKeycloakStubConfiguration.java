package com.eickrono.api.identidade.support;

import com.eickrono.api.identidade.aplicacao.modelo.CadastroKeycloakProvisionado;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.UsuarioCadastroKeycloakExistente;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoCadastroKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoVinculosSociaisKeycloak;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Primary
@Profile("test")
public class ClienteAdministracaoCadastroKeycloakStubConfiguration
        implements ClienteAdministracaoCadastroKeycloak, ClienteAdministracaoVinculosSociaisKeycloak {

    private final Map<String, AtomicBoolean> usuarios = new ConcurrentHashMap<>();
    private final Map<String, String> subPorEmail = new ConcurrentHashMap<>();
    private final Map<String, Map<ProvedorVinculoSocial, IdentidadeFederadaKeycloak>> identidadesFederadas =
            new ConcurrentHashMap<>();

    @Override
    public CadastroKeycloakProvisionado criarUsuarioPendente(final String nomeCompleto,
                                                             final String usuarioAutenticacao,
                                                             final String emailPrincipal,
                                                             final String senhaPura) {
        String sub = "keycloak-" + usuarioAutenticacao.toLowerCase();
        String emailNormalizado = emailPrincipal.toLowerCase();
        usuarios.putIfAbsent(sub, new AtomicBoolean(false));
        subPorEmail.put(emailNormalizado, sub);
        return new CadastroKeycloakProvisionado(sub, emailPrincipal, nomeCompleto);
    }

    @Override
    public void confirmarEmailEAtivarUsuario(final String subjectRemoto,
                                             final String nomeCompleto,
                                             final LocalDate dataNascimento) {
        AtomicBoolean status = usuarios.get(Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório"));
        if (status == null) {
            throw new IllegalStateException("Usuário pendente não encontrado no stub do Keycloak.");
        }
        status.set(true);
    }

    @Override
    public void removerUsuarioPendente(final String subjectRemoto) {
        String sub = Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório");
        usuarios.remove(sub);
        subPorEmail.entrySet().removeIf(entry -> entry.getValue().equals(sub));
    }

    @Override
    public Optional<UsuarioCadastroKeycloakExistente> buscarUsuarioPorEmail(final String emailPrincipal) {
        String emailNormalizado = Objects.requireNonNull(emailPrincipal, "emailPrincipal é obrigatório").trim().toLowerCase();
        String sub = subPorEmail.get(emailNormalizado);
        if (sub == null) {
            return Optional.empty();
        }
        AtomicBoolean status = usuarios.get(sub);
        if (status == null) {
            return Optional.empty();
        }
        return Optional.of(new UsuarioCadastroKeycloakExistente(
                sub,
                emailNormalizado,
                status.get(),
                status.get(),
                1L
        ));
    }

    @Override
    public void vincularIdentidadeFederada(final String subjectRemoto,
                                           final IdentidadeFederadaKeycloak identidadeFederada) {
        Objects.requireNonNull(identidadeFederada, "identidadeFederada é obrigatória");
        identidadesFederadas.computeIfAbsent(
                        Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório"),
                        ignored -> new ConcurrentHashMap<>())
                .put(identidadeFederada.provedor(), identidadeFederada);
    }

    @Override
    public void redefinirSenha(final String subjectRemoto, final String senhaPura) {
        AtomicBoolean status = usuarios.get(Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório"));
        if (status == null) {
            throw new IllegalStateException("Usuário não encontrado para redefinição de senha no stub do Keycloak.");
        }
    }

    @Override
    public void encerrarSessoesUsuario(final String subjectRemoto) {
        if (!usuarios.containsKey(Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório"))) {
            throw new IllegalStateException("Usuário não encontrado para encerramento de sessão no stub do Keycloak.");
        }
    }

    @Override
    public List<IdentidadeFederadaKeycloak> listarIdentidadesFederadas(final String subjectRemoto) {
        return new ArrayList<>(identidadesFederadas.getOrDefault(
                Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório"),
                Map.of()).values());
    }

    @Override
    public void removerIdentidadeFederada(final String subjectRemoto, final ProvedorVinculoSocial provedor) {
        identidadesFederadas.computeIfAbsent(
                        Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório"),
                        ignored -> new ConcurrentHashMap<>())
                .remove(Objects.requireNonNull(provedor, "provedor é obrigatório"));
    }

    public void definirIdentidadesFederadas(final String subjectRemoto,
                                            final List<IdentidadeFederadaKeycloak> identidades) {
        Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório");
        Map<ProvedorVinculoSocial, IdentidadeFederadaKeycloak> porProvedor = new LinkedHashMap<>();
        for (IdentidadeFederadaKeycloak identidade : Objects.requireNonNull(identidades, "identidades são obrigatórias")) {
            porProvedor.put(identidade.provedor(), identidade);
        }
        identidadesFederadas.put(subjectRemoto, new ConcurrentHashMap<>(porProvedor));
    }

    public void limparIdentidadesFederadas() {
        identidadesFederadas.clear();
    }
}
