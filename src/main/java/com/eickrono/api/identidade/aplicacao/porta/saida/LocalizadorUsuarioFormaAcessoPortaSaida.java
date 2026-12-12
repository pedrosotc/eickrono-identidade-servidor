package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.FormaSocialCanonica;
import java.util.List;
import java.util.Optional;

/**
 * Declara consultas ao modelo canônico de formas de acesso de usuários.
 */
public interface LocalizadorUsuarioFormaAcessoPortaSaida {

    /**
     * Localiza a conta associada a uma identidade social ativa.
     *
     * @param provedor alias do provedor social.
     * @param identificadorExterno identificador da pessoa no provedor.
     * @return subject remoto encontrado, ou vazio quando não houver vínculo ativo.
     */
    Optional<String> localizarSubPorFormaSocial(String provedor, String identificadorExterno);

    /**
     * Lista as formas sociais de acesso ativas de uma conta.
     *
     * @param subRemoto subject remoto da conta.
     * @return lista de formas sociais normalizadas, possivelmente vazia.
     */
    List<FormaSocialCanonica> listarFormasSociaisPorSub(String subRemoto);

    /**
     * Indica se a conta possui uma forma de acesso local por e-mail e senha.
     *
     * @param subRemoto subject remoto da conta.
     * @return {@code true} quando existe uma forma local ativa.
     */
    boolean possuiEmailSenhaPorSub(String subRemoto);

    /**
     * Consulta o e-mail principal ativo de uma conta.
     *
     * @param subRemoto subject remoto da conta.
     * @return e-mail principal quando houver.
     */
    Optional<String> emailPrincipalPorSub(String subRemoto);

    /**
     * Verifica a confirmação do e-mail principal da conta.
     *
     * @param subRemoto subject remoto da conta.
     * @return {@code true} quando não houver pendência de confirmação.
     */
    boolean emailPrincipalVerificadoPorSub(String subRemoto);

    /**
     * Verifica a confirmação do e-mail principal associado a um endereço.
     *
     * @param email endereço de e-mail consultado.
     * @return {@code true} quando o endereço não tiver pendência de confirmação.
     */
    boolean emailPrincipalVerificadoPorEmail(String email);
}
