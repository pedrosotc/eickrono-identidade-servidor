package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.caso_uso.ConfirmarPessoaCanonicaCadastroCasoUso;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConfirmarPessoaCanonicaCadastroPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.ConfirmadorPessoaCanonicaCadastroPortaSaida;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Compõe o caso de uso de confirmação de pessoa com sua porta de persistência.
 */
@Configuration(proxyBeanMethods = false)
public class ConfirmadorPessoaCanonicaCadastroConfiguracao {

    /**
     * Cria a entrada pura utilizada por adaptadores HTTP internos.
     *
     * @param confirmadorPessoaCanonicaCadastro porta que grava o modelo canônico.
     * @return caso de uso de confirmação de pessoa.
     */
    @Bean
    public ConfirmarPessoaCanonicaCadastroPortaEntrada confirmarPessoaCanonicaCadastroPortaEntrada(
            final ConfirmadorPessoaCanonicaCadastroPortaSaida confirmadorPessoaCanonicaCadastro) {
        return new ConfirmarPessoaCanonicaCadastroCasoUso(confirmadorPessoaCanonicaCadastro);
    }
}
