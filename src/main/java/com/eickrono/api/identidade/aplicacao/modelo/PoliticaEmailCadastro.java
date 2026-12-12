package com.eickrono.api.identidade.aplicacao.modelo;

/**
 * Expõe os textos e remetentes necessários aos fluxos de correio eletrônico
 * de cadastro, recuperação de senha e notificações.
 */
public interface PoliticaEmailCadastro {

    /** @return endereço usado como remetente das mensagens. */
    String remetente();

    /** @return endereço opcional de resposta das mensagens. */
    String responderPara();

    /** @return assunto da confirmação de cadastro. */
    String assuntoCadastro();

    /** @return assunto da recuperação de senha. */
    String assuntoRecuperacaoSenha();

    /** @return assunto do aviso de tentativa de cadastro já existente. */
    String assuntoTentativaCadastroEmailExistente();

    /** @return nome de exibição da aplicação nas mensagens. */
    String nomeAplicacao();
}
