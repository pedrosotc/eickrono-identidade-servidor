package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorHistoricoContextoFluxoPublicoPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.ResolvedorContextoFluxoPublico;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Compõe o resolvedor puro de contexto público com sua fonte de dados histórica.
 */
@Configuration(proxyBeanMethods = false)
public class ContextoFluxoPublicoConfiguracao {

    /**
     * @param localizadorHistoricoContextoFluxoPublico porta que busca contextos persistidos.
     * @return resolvedor puro usado pelos casos de cadastro e recuperação de senha.
     */
    @Bean
    public ResolvedorContextoFluxoPublico resolvedorContextoFluxoPublico(
            final LocalizadorHistoricoContextoFluxoPublicoPortaSaida localizadorHistoricoContextoFluxoPublico) {
        return new ResolvedorContextoFluxoPublico(localizadorHistoricoContextoFluxoPublico);
    }
}
