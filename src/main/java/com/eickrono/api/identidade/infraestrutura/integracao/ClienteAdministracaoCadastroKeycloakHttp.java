package com.eickrono.api.identidade.infraestrutura.integracao;

import com.eickrono.api.identidade.aplicacao.modelo.CadastroKeycloakProvisionado;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.UsuarioCadastroKeycloakExistente;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoCadastroKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoVinculosSociaisKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAutenticacaoSessao;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Encaminha a administração da conta ao serviço central de autenticação. */
@Component
@Profile("!test")
public final class ClienteAdministracaoCadastroKeycloakHttp
        implements ClienteAdministracaoCadastroKeycloak, ClienteAdministracaoVinculosSociaisKeycloak {

    private final ClienteAutenticacaoSessao clienteAutenticacaoSessao;

    public ClienteAdministracaoCadastroKeycloakHttp(final ClienteAutenticacaoSessao clienteAutenticacaoSessao) {
        this.clienteAutenticacaoSessao = Objects.requireNonNull(
                clienteAutenticacaoSessao,
                "clienteAutenticacaoSessao é obrigatório"
        );
    }

    @Override
    public CadastroKeycloakProvisionado criarUsuarioPendente(final String nomeCompleto,
                                                             final String usuarioAutenticacao,
                                                             final String emailPrincipal,
                                                             final String senhaPura) {
        return clienteAutenticacaoSessao.criarUsuarioPendente(
                nomeCompleto,
                usuarioAutenticacao,
                emailPrincipal,
                senhaPura
        );
    }

    @Override
    public void confirmarEmailEAtivarUsuario(final String subjectRemoto,
                                             final String nomeCompleto,
                                             final LocalDate dataNascimento) {
        clienteAutenticacaoSessao.confirmarEmailEAtivarUsuario(subjectRemoto, nomeCompleto, dataNascimento);
    }

    @Override
    public void removerUsuarioPendente(final String subjectRemoto) {
        clienteAutenticacaoSessao.removerUsuarioPendente(subjectRemoto);
    }

    @Override
    public Optional<UsuarioCadastroKeycloakExistente> buscarUsuarioPorEmail(final String emailPrincipal) {
        String emailNormalizado = Objects.requireNonNull(emailPrincipal, "emailPrincipal é obrigatório").trim();
        return emailNormalizado.isBlank()
                ? Optional.empty()
                : clienteAutenticacaoSessao.buscarUsuarioPorEmail(emailNormalizado);
    }

    @Override
    public void vincularIdentidadeFederada(final String subjectRemoto,
                                           final IdentidadeFederadaKeycloak identidadeFederada) {
        clienteAutenticacaoSessao.vincularIdentidadeFederada(subjectRemoto, identidadeFederada);
    }

    @Override
    public void redefinirSenha(final String subjectRemoto, final String senhaPura) {
        clienteAutenticacaoSessao.redefinirSenha(subjectRemoto, senhaPura);
    }

    @Override
    public void encerrarSessoesUsuario(final String subjectRemoto) {
        clienteAutenticacaoSessao.encerrarSessoes(subjectRemoto);
    }

    @Override
    public List<IdentidadeFederadaKeycloak> listarIdentidadesFederadas(final String subjectRemoto) {
        return clienteAutenticacaoSessao.listarIdentidadesFederadas(subjectRemoto);
    }

    @Override
    public void removerIdentidadeFederada(final String subjectRemoto, final ProvedorVinculoSocial provedor) {
        clienteAutenticacaoSessao.removerIdentidadeFederada(subjectRemoto, provedor);
    }
}
