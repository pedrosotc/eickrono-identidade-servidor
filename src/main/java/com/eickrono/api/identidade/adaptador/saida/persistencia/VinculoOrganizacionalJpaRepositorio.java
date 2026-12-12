package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.adaptador.saida.persistencia.entidade.VinculoOrganizacionalPersistenciaEntidade;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Contrato técnico Spring Data para vínculos entre perfis e organizações.
 *
 * <p>Ele é consumido somente pelo adaptador de persistência e por testes de
 * integração que precisam preparar ou limpar o banco real.</p>
 */
public interface VinculoOrganizacionalJpaRepositorio
        extends JpaRepository<VinculoOrganizacionalPersistenciaEntidade, Long> {

    /**
     * @param organizacaoId identificador da organização.
     * @param perfilSistemaId identificador do perfil no sistema.
     * @return entidade encontrada, caso exista.
     */
    Optional<VinculoOrganizacionalPersistenciaEntidade>
            findByOrganizacaoIdAndPerfilSistemaId(String organizacaoId, String perfilSistemaId);

    /**
     * @param perfilSistemaId identificador do perfil no sistema.
     * @return vínculos ordenados por criação.
     */
    List<VinculoOrganizacionalPersistenciaEntidade>
            findAllByPerfilSistemaIdOrderByCriadoEmAsc(String perfilSistemaId);
}
