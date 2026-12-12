package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.caso_uso.ConsultarPreferenciaAvatarProjetoCasoUso;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConsultarPreferenciaAvatarProjetoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.AvatarSocialProjetoPortaSaida;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Liga o caso de uso puro de consulta de avatar ao adaptador de persistência.
 */
@Configuration(proxyBeanMethods = false)
public class AvatarSocialProjetoConfiguracao {

    /**
     * Cria a porta de entrada usada pelos adaptadores HTTP para consultar a preferência.
     *
     * @param avatarSocialProjeto porta de saída que acessa o modelo persistido.
     * @return caso de uso independente de Spring e JDBC.
     */
    @Bean
    public ConsultarPreferenciaAvatarProjetoPortaEntrada consultarPreferenciaAvatarProjetoPortaEntrada(
            final AvatarSocialProjetoPortaSaida avatarSocialProjeto) {
        return new ConsultarPreferenciaAvatarProjetoCasoUso(avatarSocialProjeto);
    }
}
