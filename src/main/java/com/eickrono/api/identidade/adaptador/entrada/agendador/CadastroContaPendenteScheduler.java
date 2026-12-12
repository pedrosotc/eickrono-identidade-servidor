package com.eickrono.api.identidade.adaptador.entrada.agendador;

import com.eickrono.api.identidade.aplicacao.servico.CadastroContaInternaServico;
import java.util.function.IntSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CadastroContaPendenteScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(CadastroContaPendenteScheduler.class);

    private final IntSupplier expurgarCadastrosPendentes;

    public CadastroContaPendenteScheduler(final CadastroContaInternaServico cadastroContaInternaServico) {
        this.expurgarCadastrosPendentes = cadastroContaInternaServico::expurgarCadastrosPendentesExpirados;
    }

    @Scheduled(fixedDelayString = "PT1H")
    public void executar() {
        int removidos = expurgarCadastrosPendentes.getAsInt();
        if (removidos > 0) {
            LOGGER.info("Expurgo de cadastros pendentes removeu {} registro(s) PENDENTE_EMAIL.", removidos);
            return;
        }
        LOGGER.debug("Expurgo de cadastros pendentes concluído sem remoções.");
    }
}
