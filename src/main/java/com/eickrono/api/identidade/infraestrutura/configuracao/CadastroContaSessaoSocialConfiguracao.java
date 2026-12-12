package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.caso_uso.ConsultarCadastroContaSessaoSocialCasoUso;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConsultarCadastroContaSessaoSocialPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorCadastroContaSessaoSocialPortaSaida;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Compõe a consulta de cadastro por sessão social e sua porta de persistência.
 */
@Configuration(proxyBeanMethods = false)
public class CadastroContaSessaoSocialConfiguracao {

    /**
     * @param localizadorCadastroContaSessaoSocial porta que consulta o cadastro persistido.
     * @return entrada pura consumida por adaptadores HTTP.
     */
    @Bean
    public ConsultarCadastroContaSessaoSocialPortaEntrada consultarCadastroContaSessaoSocialPortaEntrada(
            final LocalizadorCadastroContaSessaoSocialPortaSaida localizadorCadastroContaSessaoSocial) {
        return new ConsultarCadastroContaSessaoSocialCasoUso(localizadorCadastroContaSessaoSocial);
    }
}
