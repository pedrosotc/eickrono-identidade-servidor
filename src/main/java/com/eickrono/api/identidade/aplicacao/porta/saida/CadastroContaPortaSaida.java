package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.StatusCadastroConta;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Define as consultas e gravações de agregados de cadastro de conta exigidas
 * pelos casos de uso de identidade.
 */
public interface CadastroContaPortaSaida {

    /** @param cadastro agregado a persistir. @return agregado após a gravação. */
    CadastroConta save(CadastroConta cadastro);

    /** @param cadastro agregado que deve ser excluído. */
    void delete(CadastroConta cadastro);

    /** @param cadastroId identificador público do cadastro. @return cadastro encontrado, se existir. */
    Optional<CadastroConta> findByCadastroId(UUID cadastroId);

    /** @param emailPrincipal e-mail normalizado consultado. @return cadastro correspondente, se existir. */
    Optional<CadastroConta> findByEmailPrincipal(String emailPrincipal);

    /** @param emailPrincipal e-mail normalizado consultado. @return todos os cadastros associados ao e-mail. */
    List<CadastroConta> findAllByEmailPrincipal(String emailPrincipal);

    /** @param emailPrincipal e-mail consultado. @return cadastro mais recentemente atualizado, se existir. */
    Optional<CadastroConta> findTopByEmailPrincipalOrderByAtualizadoEmDesc(String emailPrincipal);

    /** @param pessoaIdPerfil identificador canônico da pessoa. @return cadastro mais recente, se existir. */
    Optional<CadastroConta> findTopByPessoaIdPerfilOrderByAtualizadoEmDesc(Long pessoaIdPerfil);

    /** @param usuario identificador de usuário consultado. @return cadastro mais recente, se existir. */
    Optional<CadastroConta> findTopByUsuarioIgnoreCaseOrderByAtualizadoEmDesc(String usuario);

    /**
     * @param usuario usuário consultado sem distinção de maiúsculas.
     * @param sistemaSolicitante sistema de origem do fluxo.
     * @return cadastro correspondente, se existir.
     */
    Optional<CadastroConta> findByUsuarioIgnoreCaseAndSistemaSolicitanteIgnoreCase(
            String usuario,
            String sistemaSolicitante);

    /** @param subjectRemoto subject do provedor de identidade. @return cadastro encontrado, se existir. */
    Optional<CadastroConta> findBySubjectRemoto(String subjectRemoto);

    /**
     * @param status status a filtrar.
     * @param criadoEm instante-limite exclusivo.
     * @return cadastros com o status anterior ao instante informado.
     */
    List<CadastroConta> findByStatusAndCriadoEmBefore(StatusCadastroConta status, OffsetDateTime criadoEm);

    /** @param criadoEm instante-limite exclusivo. @return cadastros anteriores ao instante informado. */
    List<CadastroConta> findByCriadoEmBefore(OffsetDateTime criadoEm);
}
