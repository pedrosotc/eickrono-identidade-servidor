package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.adaptador.saida.persistencia.entidade.AuditoriaEventoIdentidadePersistenciaEntidade;
import com.eickrono.api.identidade.adaptador.saida.persistencia.entidade.ConviteOrganizacionalPersistenciaEntidade;
import com.eickrono.api.identidade.adaptador.saida.persistencia.entidade.RecuperacaoSenhaPersistenciaEntidade;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Agrupa contratos Spring Data privados ao adaptador de persistência.
 *
 * <p>Nenhuma interface deste arquivo é exposta ao domínio ou à aplicação; os
 * adaptadores concretos traduzem seus resultados para as portas de saída.</p>
 */
interface AuditoriaEventoIdentidadeJpaRepositorio
        extends JpaRepository<AuditoriaEventoIdentidadePersistenciaEntidade, Long> {
}

/** Contrato JPA técnico para convites organizacionais. */
interface ConviteOrganizacionalJpaRepositorio extends JpaRepository<ConviteOrganizacionalPersistenciaEntidade, Long> {
    Optional<ConviteOrganizacionalPersistenciaEntidade> findByCodigoIgnoreCase(String codigo);
}

/** Contrato JPA técnico para fluxos de recuperação de senha. */
interface RecuperacaoSenhaJpaRepositorio extends JpaRepository<RecuperacaoSenhaPersistenciaEntidade, Long> {
    Optional<RecuperacaoSenhaPersistenciaEntidade> findByFluxoId(UUID fluxoId);
    Optional<RecuperacaoSenhaPersistenciaEntidade> findTopByEmailPrincipalOrderByAtualizadoEmDesc(String emailPrincipal);
}
