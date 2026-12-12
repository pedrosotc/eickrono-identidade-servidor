package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.caso_uso.ConsultarFormasAcessoUsuarioCasoUso;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConsultarFormasAcessoUsuarioPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorUsuarioFormaAcessoPortaSaida;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Compõe o caso de uso de consulta de formas de acesso com sua persistência.
 */
@Configuration(proxyBeanMethods = false)
public class FormasAcessoUsuarioConfiguracao {

    /**
     * @param localizadorUsuarioFormaAcesso porta de saída do modelo canônico.
     * @return entrada pura para consultas de formas de acesso.
     */
    @Bean
    public ConsultarFormasAcessoUsuarioPortaEntrada consultarFormasAcessoUsuarioPortaEntrada(
            final LocalizadorUsuarioFormaAcessoPortaSaida localizadorUsuarioFormaAcesso) {
        return new ConsultarFormasAcessoUsuarioCasoUso(localizadorUsuarioFormaAcesso);
    }
}
