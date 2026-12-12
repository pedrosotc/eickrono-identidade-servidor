package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.PreferenciaAvatarProjeto;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Declara as operações externas que sincronizam formas sociais e avatares por projeto.
 */
public interface AvatarSocialProjetoPortaSaida {

    /**
     * Sincroniza o usuário, seu vínculo de projeto e as identidades sociais recebidas.
     *
     * @param subRemoto subject remoto do usuário.
     * @param emailPrincipal e-mail principal do usuário.
     * @param clienteEcossistemaId identificador do projeto.
     * @param criadoEm instante de criação da informação.
     * @param atualizadoEm instante de atualização da informação.
     * @param identidadesFederadas identidades sociais ativas no provedor.
     */
    void sincronizar(
            String subRemoto,
            String emailPrincipal,
            Long clienteEcossistemaId,
            OffsetDateTime criadoEm,
            OffsetDateTime atualizadoEm,
            List<IdentidadeFederadaKeycloak> identidadesFederadas);

    /**
     * Sincroniza apenas as formas sociais de acesso de um usuário.
     *
     * @param subRemoto subject remoto do usuário.
     * @param emailPrincipal e-mail principal do usuário.
     * @param criadoEm instante de criação da informação.
     * @param atualizadoEm instante de atualização da informação.
     * @param identidadesFederadas identidades sociais ativas no provedor.
     */
    void sincronizarFormasAcessoSociais(
            String subRemoto,
            String emailPrincipal,
            OffsetDateTime criadoEm,
            OffsetDateTime atualizadoEm,
            List<IdentidadeFederadaKeycloak> identidadesFederadas);

    /**
     * Sincroniza identidades sociais e um identificador público opcional do projeto.
     *
     * @param subRemoto subject remoto do usuário.
     * @param emailPrincipal e-mail principal do usuário.
     * @param clienteEcossistemaId identificador do projeto.
     * @param criadoEm instante de criação da informação.
     * @param atualizadoEm instante de atualização da informação.
     * @param identificadorPublicoCliente identificador público do usuário no projeto, quando houver.
     * @param identidadesFederadas identidades sociais ativas no provedor.
     */
    void sincronizar(
            String subRemoto,
            String emailPrincipal,
            Long clienteEcossistemaId,
            OffsetDateTime criadoEm,
            OffsetDateTime atualizadoEm,
            String identificadorPublicoCliente,
            List<IdentidadeFederadaKeycloak> identidadesFederadas);

    /**
     * @param subRemoto subject remoto do usuário.
     * @param clienteEcossistemaId identificador do projeto.
     * @return preferência de avatar aplicável ao projeto.
     */
    PreferenciaAvatarProjeto buscarPreferencia(String subRemoto, Long clienteEcossistemaId);

    /**
     * Define um avatar oriundo de uma identidade social.
     *
     * @param subRemoto subject remoto do usuário.
     * @param clienteEcossistemaId identificador do projeto.
     * @param provedor provedor social escolhido.
     * @param atualizadoEm instante da alteração.
     */
    void definirAvatarSocial(
            String subRemoto,
            Long clienteEcossistemaId,
            ProvedorVinculoSocial provedor,
            OffsetDateTime atualizadoEm);

    /**
     * Define um avatar por URL externa.
     *
     * @param subRemoto subject remoto do usuário.
     * @param clienteEcossistemaId identificador do projeto.
     * @param url URL pública da imagem.
     * @param atualizadoEm instante da alteração.
     */
    void definirAvatarUrl(
            String subRemoto, Long clienteEcossistemaId, String url, OffsetDateTime atualizadoEm);

    /**
     * Remove a seleção de avatar do usuário no projeto.
     *
     * @param subRemoto subject remoto do usuário.
     * @param clienteEcossistemaId identificador do projeto.
     * @param atualizadoEm instante da alteração.
     */
    void limparAvatarPreferido(String subRemoto, Long clienteEcossistemaId, OffsetDateTime atualizadoEm);
}
