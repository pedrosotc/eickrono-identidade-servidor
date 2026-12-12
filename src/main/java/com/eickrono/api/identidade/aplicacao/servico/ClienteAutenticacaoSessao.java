package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.CadastroKeycloakProvisionado;
import com.eickrono.api.identidade.aplicacao.modelo.ComprovanteAtestacaoAppEntrada;
import com.eickrono.api.identidade.aplicacao.modelo.DesafioAtestacaoGerado;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import com.eickrono.api.identidade.aplicacao.modelo.UsuarioCadastroKeycloakExistente;
import com.eickrono.api.identidade.aplicacao.modelo.ValidacaoAtestacaoAppConcluida;
import com.eickrono.api.identidade.dominio.modelo.OperacaoAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.PlataformaAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Acessa as operações centrais de autenticação e administração da conta. */
public interface ClienteAutenticacaoSessao {

    /** Emite o desafio no serviço dono da validação de atestação. */
    DesafioAtestacaoGerado gerarDesafioAtestacaoApp(
            OperacaoAtestacaoApp operacao,
            PlataformaAtestacaoApp plataforma,
            String usuarioSub,
            Long pessoaIdPerfil,
            UUID cadastroId,
            UUID registroDispositivoId,
            String ipSolicitante,
            String userAgentSolicitante
    );

    /** Valida o comprovante e consome o desafio no serviço dono da atestação. */
    ValidacaoAtestacaoAppConcluida validarAtestacaoApp(ComprovanteAtestacaoAppEntrada comprovante);

    /**
     * Cria uma sessão com as credenciais do usuário.
     *
     * @param login identificador informado pelo usuário.
     * @param senha senha recebida da API pública.
     * @return tokens da sessão autenticada.
     */
    SessaoInternaAutenticada autenticar(String login, String senha);

    /**
     * Renova uma sessão usando o refresh token.
     *
     * @param refreshToken token atual de renovação.
     * @param tokenDispositivo token opcional do dispositivo.
     * @return tokens da sessão renovada.
     */
    SessaoInternaAutenticada renovar(String refreshToken, String tokenDispositivo);

    /**
     * Troca uma credencial social validada por uma sessão.
     *
     * @param provedor provedor da credencial social.
     * @param tokenExterno token social recebido da API pública.
     * @return tokens da sessão autenticada.
     */
    SessaoInternaAutenticada autenticarSocial(String provedor, String tokenExterno);

    /** Confirma o e-mail e ativa a conta central após validar o cadastro. */
    void confirmarEmailEAtivarUsuario(String subjectRemoto, String nomeCompleto, LocalDate dataNascimento);

    /** Remove uma conta central que ainda não concluiu o cadastro. */
    void removerUsuarioPendente(String subjectRemoto);

    CadastroKeycloakProvisionado criarUsuarioPendente(
            String nomeCompleto,
            String usuarioAutenticacao,
            String emailPrincipal,
            String senhaPura
    );

    /**
     * Atualiza a senha de uma conta central.
     *
     * @param subjectRemoto identificador central da conta.
     * @param senha senha nova recebida pelo fluxo de recuperação.
     */
    void redefinirSenha(String subjectRemoto, String senha);

    /**
     * Encerra todas as sessões ativas da conta central.
     *
     * @param subjectRemoto identificador central da conta.
     */
    void encerrarSessoes(String subjectRemoto);

    /** Localiza uma conta central pelo e-mail. */
    Optional<UsuarioCadastroKeycloakExistente> buscarUsuarioPorEmail(String emailPrincipal);

    void vincularIdentidadeFederada(String subjectRemoto, IdentidadeFederadaKeycloak identidadeFederada);

    List<IdentidadeFederadaKeycloak> listarIdentidadesFederadas(String subjectRemoto);

    void removerIdentidadeFederada(String subjectRemoto, ProvedorVinculoSocial provedor);
}
