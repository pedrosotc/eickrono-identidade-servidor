package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class AutenticacaoSessaoInternaServico {

    private final ClienteAutenticacaoSessao clienteAutenticacaoSessao;

    public AutenticacaoSessaoInternaServico(final ClienteAutenticacaoSessao clienteAutenticacaoSessao) {
        this.clienteAutenticacaoSessao = Objects.requireNonNull(
                clienteAutenticacaoSessao,
                "clienteAutenticacaoSessao é obrigatório"
        );
    }

    public SessaoInternaAutenticada autenticar(final String login, final String senha) {
        return clienteAutenticacaoSessao.autenticar(
                Objects.requireNonNull(login, "login é obrigatório"),
                Objects.requireNonNull(senha, "senha é obrigatória")
        );
    }

    public SessaoInternaAutenticada renovar(final String refreshToken, final String tokenDispositivo) {
        return clienteAutenticacaoSessao.renovar(
                Objects.requireNonNull(refreshToken, "refreshToken é obrigatório"),
                tokenDispositivo
        );
    }

    public SessaoInternaAutenticada autenticarSocial(final String provedor, final String tokenExterno) {
        return clienteAutenticacaoSessao.autenticarSocial(
                Objects.requireNonNull(provedor, "provedor é obrigatório"),
                Objects.requireNonNull(tokenExterno, "tokenExterno é obrigatório")
        );
    }
}
