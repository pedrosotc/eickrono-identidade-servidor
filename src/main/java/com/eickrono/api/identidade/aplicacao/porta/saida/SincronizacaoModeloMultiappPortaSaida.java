package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.RecuperacaoSenha;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import java.util.UUID;

/**
 * Declara a projeção dos agregados de identidade no modelo canônico multiapp.
 *
 * <p>Os casos de uso chamam este contrato sem conhecer JDBC, banco de dados ou
 * o esquema físico que materializa as projeções.</p>
 */
public interface SincronizacaoModeloMultiappPortaSaida {

    /**
     * Atualiza a projeção canônica de um cadastro.
     *
     * @param cadastroConta agregado de cadastro com seu estado mais recente.
     */
    void sincronizarCadastro(CadastroConta cadastroConta);

    /**
     * Remove a projeção associada a um cadastro excluído.
     *
     * @param cadastroId identificador de negócio do cadastro removido.
     */
    void removerCadastro(UUID cadastroId);

    /**
     * Atualiza a projeção de um fluxo de recuperação de senha.
     *
     * @param recuperacaoSenha agregado de recuperação com seu estado atual.
     */
    void sincronizarRecuperacaoSenha(RecuperacaoSenha recuperacaoSenha);

    /**
     * Atualiza a projeção de registro e confiança de dispositivo.
     *
     * @param registro agregado do dispositivo com seu estado atual.
     */
    void sincronizarRegistroDispositivo(RegistroDispositivo registro);

}
