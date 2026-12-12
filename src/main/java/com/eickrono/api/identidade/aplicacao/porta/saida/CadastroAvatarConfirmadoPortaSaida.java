package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.AvatarCadastroConfirmado;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Declara a persistência temporária dos avatares escolhidos durante um cadastro.
 */
public interface CadastroAvatarConfirmadoPortaSaida {

    /**
     * Substitui os avatares pendentes de um cadastro pelos valores recebidos.
     *
     * @param cadastroId identificador UUID do cadastro em andamento.
     * @param avatares avatares confirmados a persistir; uma lista vazia não produz alteração.
     */
    void registrar(UUID cadastroId, List<AvatarCadastroConfirmado> avatares);

    /**
     * Materializa os avatares pendentes na conta e no projeto recém-confirmados.
     *
     * @param cadastroId identificador UUID do cadastro confirmado.
     * @param subjectRemoto subject remoto da conta de destino.
     * @param clienteEcossistemaId identificador Long do projeto de destino.
     * @param atualizadoEm instante de atualização a gravar em UTC.
     */
    void consumirParaUsuario(
            UUID cadastroId,
            String subjectRemoto,
            Long clienteEcossistemaId,
            OffsetDateTime atualizadoEm);
}
