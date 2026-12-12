package com.eickrono.api.identidade.aplicacao.resultado;

import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Expõe o resultado do início do registro de dispositivo à borda da aplicação.
 *
 * @param registroId identificador criado para o registro.
 * @param expiraEm instante limite para confirmar o registro.
 * @param status estado inicial persistido para o registro.
 * @param canaisConfirmacao canais pelos quais foram enviados códigos.
 */
public record RegistroDispositivoResultado(
        UUID registroId,
        OffsetDateTime expiraEm,
        StatusRegistroDispositivo status,
        List<CanalVerificacao> canaisConfirmacao) {

    /**
     * Protege a lista de canais contra alterações externas.
     */
    public RegistroDispositivoResultado {
        canaisConfirmacao = List.copyOf(canaisConfirmacao);
    }
}
