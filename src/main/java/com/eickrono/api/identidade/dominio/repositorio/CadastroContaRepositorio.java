package com.eickrono.api.identidade.dominio.repositorio;

import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.StatusCadastroConta;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Abstrai a persistência dos agregados de cadastro sem expor tecnologia de banco ao domínio.
 */
public interface CadastroContaRepositorio {

    /** @param cadastro agregado a gravar. @return agregado persistido. */
    CadastroConta save(CadastroConta cadastro);

    /** @param cadastro agregado a excluir. */
    void delete(CadastroConta cadastro);

    Optional<CadastroConta> findByCadastroId(UUID cadastroId);

    Optional<CadastroConta> findByEmailPrincipal(String emailPrincipal);

    List<CadastroConta> findAllByEmailPrincipal(String emailPrincipal);

    Optional<CadastroConta> findTopByEmailPrincipalOrderByAtualizadoEmDesc(String emailPrincipal);

    Optional<CadastroConta> findTopByPessoaIdPerfilOrderByAtualizadoEmDesc(Long pessoaIdPerfil);

    Optional<CadastroConta> findTopByUsuarioIgnoreCaseOrderByAtualizadoEmDesc(String usuario);

    Optional<CadastroConta> findByUsuarioIgnoreCaseAndSistemaSolicitanteIgnoreCase(
            String usuario,
            String sistemaSolicitante
    );

    Optional<CadastroConta> findBySubjectRemoto(String subjectRemoto);

    List<CadastroConta> findByStatusAndCriadoEmBefore(StatusCadastroConta status, OffsetDateTime criadoEm);

    List<CadastroConta> findByCriadoEmBefore(OffsetDateTime criadoEm);
}
