package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("!hml & !stg & !prod")
@Component
public class CanalEnvioCodigoCadastroTelefoneLog implements CanalEnvioCodigoCadastroTelefone {

    private static final Logger LOGGER = LoggerFactory.getLogger(CanalEnvioCodigoCadastroTelefoneLog.class);

    @Override
    public void enviar(final CadastroConta cadastroConta, final String codigo) {
        Objects.requireNonNull(cadastroConta, "cadastroConta é obrigatório");
        String codigoConfirmacao = Objects.requireNonNull(codigo, "codigo é obrigatório").trim();
        if (codigoConfirmacao.isBlank()) {
            throw new IllegalArgumentException("codigo é obrigatório");
        }

        LOGGER.info("Entrega de código de cadastro por telefone simulada pelo provedor de log; valor omitido.");
    }
}
