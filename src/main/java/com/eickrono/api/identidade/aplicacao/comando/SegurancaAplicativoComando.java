package com.eickrono.api.identidade.aplicacao.comando;

import java.util.List;

/**
 * Reúne os sinais declarados pelo aplicativo para avaliação de segurança.
 *
 * @param plataforma plataforma declarada pelo cliente.
 * @param provedorAtestacao provedor da atestação apresentada.
 * @param rootOuJailbreak informa comprometimento do sistema operacional.
 * @param debuggerDetectado informa depuração detectada pelo cliente.
 * @param hookingSuspeito informa indício de instrumentação.
 * @param tamperSuspeito informa indício de adulteração do aplicativo.
 * @param riscoCapturaTela informa risco de captura de tela.
 * @param assinaturaValida informa validade da assinatura do aplicativo.
 * @param identidadeAplicativoValida informa validade da identidade do pacote.
 * @param sinaisRisco sinais adicionais informados pelo cliente.
 * @param scoreRiscoLocal pontuação local informativa.
 * @param packageName pacote Android declarado.
 * @param bundleIdentifier bundle iOS declarado.
 * @param teamIdentifier equipe iOS declarada.
 * @param assinaturaSha256 assinatura SHA-256 declarada.
 */
public record SegurancaAplicativoComando(
        String plataforma,
        String provedorAtestacao,
        boolean rootOuJailbreak,
        boolean debuggerDetectado,
        boolean hookingSuspeito,
        boolean tamperSuspeito,
        boolean riscoCapturaTela,
        boolean assinaturaValida,
        boolean identidadeAplicativoValida,
        List<String> sinaisRisco,
        int scoreRiscoLocal,
        String packageName,
        String bundleIdentifier,
        String teamIdentifier,
        String assinaturaSha256) {

    /**
     * Cria o comando mantendo os sinais recebidos imutáveis.
     *
     * @param sinaisRisco lista opcional de sinais do cliente.
     */
    public SegurancaAplicativoComando {
        sinaisRisco = sinaisRisco == null ? null : List.copyOf(sinaisRisco);
    }

    /**
     * Devolve cópia imutável dos sinais para impedir alteração entre camadas.
     *
     * @return sinais recebidos, ou {@code null} quando não foram informados.
     */
    @Override
    public List<String> sinaisRisco() {
        return sinaisRisco == null ? null : List.copyOf(sinaisRisco);
    }
}
