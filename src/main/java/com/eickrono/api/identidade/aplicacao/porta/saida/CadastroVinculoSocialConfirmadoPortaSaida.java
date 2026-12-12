package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.VinculoSocialConfirmadoCadastro;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Declara o armazenamento temporário de vínculos sociais confirmados no cadastro.
 */
public interface CadastroVinculoSocialConfirmadoPortaSaida {

    /**
     * Substitui os vínculos sociais pendentes do cadastro pelos valores informados.
     *
     * @param cadastroId identificador UUID do cadastro em andamento.
     * @param vinculos vínculos sociais confirmados; uma lista vazia não produz alteração.
     */
    void registrar(UUID cadastroId, List<VinculoSocialConfirmadoCadastro> vinculos);

    /**
     * Lista vínculos ainda disponíveis para serem consumidos após a confirmação.
     *
     * @param cadastroId identificador UUID do cadastro consultado.
     * @return lista imutável ou vazia de vínculos ainda não consumidos.
     */
    List<VinculoSocialConfirmadoCadastro> listarAtivos(UUID cadastroId);

    /**
     * Marca como consumidos os vínculos pendentes de um cadastro confirmado.
     *
     * @param cadastroId identificador UUID do cadastro confirmado.
     * @param atualizadoEm instante de consumo; aceita {@code null} para usar o relógio da infraestrutura.
     */
    void consumir(UUID cadastroId, OffsetDateTime atualizadoEm);
}
