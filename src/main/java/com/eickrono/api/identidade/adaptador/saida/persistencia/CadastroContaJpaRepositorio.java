package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.adaptador.saida.persistencia.entidade.CadastroContaPersistenciaEntidade;
import com.eickrono.api.identidade.dominio.modelo.StatusCadastroConta;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Contrato técnico Spring Data para a tabela de cadastros de conta.
 *
 * <p>Este contrato pertence ao adaptador de saída. A aplicação recebe seus
 * dados exclusivamente por {@code CadastroContaPortaSaida}.</p>
 */
public interface CadastroContaJpaRepositorio
        extends JpaRepository<CadastroContaPersistenciaEntidade, Long> {

    /** @param cadastroId identificador de negócio. @return entidade encontrada. */
    Optional<CadastroContaPersistenciaEntidade> findByCadastroId(UUID cadastroId);

    /** @param emailPrincipal e-mail principal. @return entidade encontrada. */
    Optional<CadastroContaPersistenciaEntidade> findByEmailPrincipal(String emailPrincipal);

    /** @param emailPrincipal e-mail principal. @return entidades correspondentes. */
    List<CadastroContaPersistenciaEntidade> findAllByEmailPrincipal(String emailPrincipal);

    /** @param emailPrincipal e-mail principal. @return cadastro mais recente. */
    Optional<CadastroContaPersistenciaEntidade>
            findTopByEmailPrincipalOrderByAtualizadoEmDesc(String emailPrincipal);

    /** @param pessoaIdPerfil identificador da pessoa. @return cadastro mais recente. */
    Optional<CadastroContaPersistenciaEntidade>
            findTopByPessoaIdPerfilOrderByAtualizadoEmDesc(Long pessoaIdPerfil);

    /** @param usuario nome de usuário. @return cadastro mais recente. */
    Optional<CadastroContaPersistenciaEntidade>
            findTopByUsuarioIgnoreCaseOrderByAtualizadoEmDesc(String usuario);

    /**
     * @param usuario nome de usuário.
     * @param sistemaSolicitante sistema que iniciou o cadastro.
     * @return entidade encontrada.
     */
    Optional<CadastroContaPersistenciaEntidade>
            findByUsuarioIgnoreCaseAndSistemaSolicitanteIgnoreCase(
                    String usuario, String sistemaSolicitante);

    /** @param subjectRemoto identificador do provedor de identidade. @return entidade encontrada. */
    Optional<CadastroContaPersistenciaEntidade> findBySubjectRemoto(String subjectRemoto);

    /**
     * @param status estado do cadastro.
     * @param criadoEm instante-limite exclusivo.
     * @return cadastros correspondentes.
     */
    List<CadastroContaPersistenciaEntidade> findByStatusAndCriadoEmBefore(
            StatusCadastroConta status, OffsetDateTime criadoEm);

    /** @param criadoEm instante-limite exclusivo. @return cadastros anteriores ao limite. */
    List<CadastroContaPersistenciaEntidade> findByCriadoEmBefore(OffsetDateTime criadoEm);
}
