package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Identifica o dispositivo usado durante a abertura ou renovação de sessão.
 *
 * @param plataforma plataforma declarada pelo dispositivo.
 * @param aplicacaoId identificador opcional do aplicativo chamador.
 * @param identificadorInstalacao identificador local opcional da instalação.
 * @param modelo modelo físico ou lógico do dispositivo.
 * @param fabricante fabricante declarado pelo dispositivo.
 * @param sistemaOperacional nome do sistema operacional.
 * @param versaoSistema versão do sistema operacional.
 * @param versaoApp versão do aplicativo cliente.
 */
public record DispositivoSessaoComando(
        String plataforma,
        String aplicacaoId,
        String identificadorInstalacao,
        String modelo,
        String fabricante,
        String sistemaOperacional,
        String versaoSistema,
        String versaoApp) {
}
