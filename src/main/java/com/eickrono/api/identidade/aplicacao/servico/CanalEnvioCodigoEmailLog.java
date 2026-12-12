package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementação selecionada quando o fornecedor de e-mail está configurado como log.
 */
public class CanalEnvioCodigoEmailLog implements CanalEnvioCodigo {

    private static final Logger LOGGER = LoggerFactory.getLogger(CanalEnvioCodigoEmailLog.class);

    @Override
    public CanalVerificacao canal() {
        return CanalVerificacao.EMAIL;
    }

    @Override
    public void enviar(RegistroDispositivo registro, String destino, String codigo) {
        LOGGER.info("Entrega de código por e-mail simulada pelo provedor de log; valor omitido.");
    }
}
