package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.caso_uso.ResolverPessoaIdCentralPorSubCasoUso;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ResolverPessoaIdCentralPorSubPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.ConsultarPessoaIdCentralPorSubPortaSaida;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Compõe o caso de uso de resolução da pessoa com a persistência canônica.
 */
@Configuration(proxyBeanMethods = false)
public class ResolverPessoaIdCentralConfiguracao {

    /**
     * Cria o caso de uso disponível ao adaptador HTTP interno.
     *
     * @param consulta porta de saída para localizar o ID central por sujeito.
     * @return caso de uso que não conhece a implementação de persistência.
     */
    @Bean
    public ResolverPessoaIdCentralPorSubPortaEntrada
            resolverPessoaIdCentralPorSubPortaEntrada(
            final ConsultarPessoaIdCentralPorSubPortaSaida consulta) {
        return new ResolverPessoaIdCentralPorSubCasoUso(consulta);
    }
}
