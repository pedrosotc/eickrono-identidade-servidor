package com.eickrono.api.identidade.arquitetura;

import com.eickrono.arquitetura.api.PerfilArquitetura;
import com.eickrono.arquitetura.junit.TesteArquiteturaEickrono;

/**
 * Verifica a conformidade estrita do servidor de identidade.
 *
 * <p>O teste herda da biblioteca compartilhada a importação do código de
 * produção, a validação estrutural e as regras ArchUnit. As violações
 * encontradas representam pontos objetivos para refatoração do projeto, e não
 * devem ser suprimidas no teste.</p>
 *
 * <p>O perfil {@link PerfilArquitetura#STRICT} executa as 63 regras
 * corporativas. As violações retornadas pelo ArchUnit devem ser corrigidas no
 * código de produção, sem reduzir o perfil ou suprimir regras.</p>
 */
public final class ArquiteturaTest extends TesteArquiteturaEickrono {

    /**
     * Informa o pacote raiz {@code com.eickrono.api.identidade} do código de
     * produção que será analisado pela política arquitetural.
     *
     * @return namespace base do servidor de identidade.
     */
    @Override
    protected String pacoteBase() {
        return "com.eickrono.api.identidade";
    }

    /**
     * Seleciona a política STRICT para validar toda a arquitetura corporativa.
     *
     * @return perfil {@link PerfilArquitetura#STRICT} com 63 regras ativas.
     */
    @Override
    protected PerfilArquitetura perfil() {
        return PerfilArquitetura.STRICT;
    }
}
