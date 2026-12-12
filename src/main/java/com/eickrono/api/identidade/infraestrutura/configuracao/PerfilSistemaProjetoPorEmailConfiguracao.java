package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.caso_uso.LocalizarPerfilSistemaProjetoPorEmailCasoUso;
import com.eickrono.api.identidade.aplicacao.porta.entrada.LocalizarPerfilSistemaProjetoPorEmailPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorPerfilSistemaProjetoPorEmailPortaSaida;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Compõe a consulta de perfil por e-mail com o adaptador que acessa sua persistência.
 */
@Configuration(proxyBeanMethods = false)
public final class PerfilSistemaProjetoPorEmailConfiguracao {

    /**
     * Cria a porta de entrada pura consumida pelos adaptadores HTTP.
     *
     * @param localizadorPerfilSistemaProjetoPorEmail porta de saída que consulta o armazenamento.
     * @return caso de uso independente de Spring e JDBC.
     */
    @Bean
    public LocalizarPerfilSistemaProjetoPorEmailPortaEntrada localizarPerfilSistemaProjetoPorEmailPortaEntrada(
            final LocalizadorPerfilSistemaProjetoPorEmailPortaSaida localizadorPerfilSistemaProjetoPorEmail) {
        return new LocalizarPerfilSistemaProjetoPorEmailCasoUso(localizadorPerfilSistemaProjetoPorEmail);
    }
}
