package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.modelo.FormaSocialCanonica;
import java.util.List;
import java.util.Optional;

/**
 * Expõe consultas de formas de acesso para adaptadores de entrada.
 */
public interface ConsultarFormasAcessoUsuarioPortaEntrada {

    /**
     * @param provedor alias do provedor social.
     * @param identificadorExterno identificador no provedor.
     * @return subject remoto associado, quando houver vínculo ativo.
     */
    Optional<String> localizarSubPorFormaSocial(String provedor, String identificadorExterno);

    /**
     * @param subRemoto subject remoto da conta.
     * @return formas sociais ativas da conta.
     */
    List<FormaSocialCanonica> listarFormasSociaisPorSub(String subRemoto);

    /**
     * @param subRemoto subject remoto da conta.
     * @return se existe uma forma local de e-mail e senha ativa.
     */
    boolean possuiEmailSenhaPorSub(String subRemoto);

    /**
     * @param subRemoto subject remoto da conta.
     * @return e-mail principal ativo, quando houver.
     */
    Optional<String> emailPrincipalPorSub(String subRemoto);

    /**
     * @param subRemoto subject remoto da conta.
     * @return se o e-mail principal está verificado.
     */
    boolean emailPrincipalVerificadoPorSub(String subRemoto);

    /**
     * @param email endereço a consultar.
     * @return se o e-mail principal correspondente está verificado.
     */
    boolean emailPrincipalVerificadoPorEmail(String email);
}
