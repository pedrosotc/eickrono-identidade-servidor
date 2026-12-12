package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.adaptador.saida.persistencia.entidade.AuditoriaEventoIdentidadePersistenciaEntidade;
import com.eickrono.api.identidade.adaptador.saida.persistencia.entidade.CadastroContaPersistenciaEntidade;
import com.eickrono.api.identidade.adaptador.saida.persistencia.entidade.ConviteOrganizacionalPersistenciaEntidade;
import com.eickrono.api.identidade.adaptador.saida.persistencia.entidade.RecuperacaoSenhaPersistenciaEntidade;
import com.eickrono.api.identidade.adaptador.saida.persistencia.entidade.VinculoOrganizacionalPersistenciaEntidade;
import com.eickrono.api.identidade.adaptador.saida.persistencia.mapeador.MapeadorPersistenciaReflexivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.AuditoriaEventoIdentidadePortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.CadastroContaPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.ConviteOrganizacionalPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.RecuperacaoSenhaPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.VinculoOrganizacionalPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.AuditoriaEventoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.ConviteOrganizacional;
import com.eickrono.api.identidade.dominio.modelo.RecuperacaoSenha;
import com.eickrono.api.identidade.dominio.modelo.StatusCadastroConta;
import com.eickrono.api.identidade.dominio.modelo.VinculoOrganizacional;
import com.eickrono.api.identidade.dominio.repositorio.AuditoriaEventoIdentidadeRepositorio;
import com.eickrono.api.identidade.dominio.repositorio.CadastroContaRepositorio;
import com.eickrono.api.identidade.dominio.repositorio.ConviteOrganizacionalRepositorio;
import com.eickrono.api.identidade.dominio.repositorio.RecuperacaoSenhaRepositorio;
import com.eickrono.api.identidade.dominio.repositorio.VinculoOrganizacionalRepositorio;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/**
 * Implementa a porta de auditoria por meio da representação JPA isolada no adaptador.
 */
@Repository
class AuditoriaEventoIdentidadePersistenciaAdaptador
        implements AuditoriaEventoIdentidadePortaSaida, AuditoriaEventoIdentidadeRepositorio {

    private final AuditoriaEventoIdentidadeJpaRepositorio repositorio;
    private final MapeadorPersistenciaReflexivo mapeador = new MapeadorPersistenciaReflexivo();

    AuditoriaEventoIdentidadePersistenciaAdaptador(final AuditoriaEventoIdentidadeJpaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /** @param evento agregado de domínio. @return agregado após sua persistência. */
    @Override
    public AuditoriaEventoIdentidade save(final AuditoriaEventoIdentidade evento) {
        return mapeador.converter(
                repositorio.save(mapeador.converter(evento, AuditoriaEventoIdentidadePersistenciaEntidade.class)),
                AuditoriaEventoIdentidade.class);
    }
}

/**
 * Implementa as consultas de cadastro usando JPA sem transportar tipos JPA para o núcleo.
 */
@Repository
class CadastroContaPersistenciaAdaptador implements CadastroContaPortaSaida, CadastroContaRepositorio {

    private final CadastroContaJpaRepositorio repositorio;
    private final MapeadorPersistenciaReflexivo mapeador = new MapeadorPersistenciaReflexivo();

    CadastroContaPersistenciaAdaptador(final CadastroContaJpaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /** @param cadastro agregado de domínio. @return agregado depois de persistido. */
    @Override public CadastroConta save(final CadastroConta cadastro) { return paraDominio(repositorio.save(paraEntidade(cadastro))); }
    /** @param cadastro agregado a remover. */
    @Override public void delete(final CadastroConta cadastro) { repositorio.delete(paraEntidade(cadastro)); }
    /** @param cadastroId identificador consultado. @return cadastro encontrado. */
    @Override public Optional<CadastroConta> findByCadastroId(final UUID cadastroId) { return repositorio.findByCadastroId(cadastroId).map(this::paraDominio); }
    /** @param emailPrincipal e-mail consultado. @return cadastro encontrado. */
    @Override public Optional<CadastroConta> findByEmailPrincipal(final String emailPrincipal) { return repositorio.findByEmailPrincipal(emailPrincipal).map(this::paraDominio); }
    /** @param emailPrincipal e-mail consultado. @return cadastros correspondentes. */
    @Override public List<CadastroConta> findAllByEmailPrincipal(final String emailPrincipal) { return repositorio.findAllByEmailPrincipal(emailPrincipal).stream().map(this::paraDominio).toList(); }
    /** @param emailPrincipal e-mail consultado. @return cadastro mais recente. */
    @Override public Optional<CadastroConta> findTopByEmailPrincipalOrderByAtualizadoEmDesc(final String emailPrincipal) { return repositorio.findTopByEmailPrincipalOrderByAtualizadoEmDesc(emailPrincipal).map(this::paraDominio); }
    /** @param pessoaIdPerfil pessoa consultada. @return cadastro mais recente. */
    @Override public Optional<CadastroConta> findTopByPessoaIdPerfilOrderByAtualizadoEmDesc(final Long pessoaIdPerfil) { return repositorio.findTopByPessoaIdPerfilOrderByAtualizadoEmDesc(pessoaIdPerfil).map(this::paraDominio); }
    /** @param usuario usuário consultado. @return cadastro mais recente. */
    @Override public Optional<CadastroConta> findTopByUsuarioIgnoreCaseOrderByAtualizadoEmDesc(final String usuario) { return repositorio.findTopByUsuarioIgnoreCaseOrderByAtualizadoEmDesc(usuario).map(this::paraDominio); }
    /** @param usuario usuário consultado. @param sistemaSolicitante sistema de origem. @return cadastro encontrado. */
    @Override public Optional<CadastroConta> findByUsuarioIgnoreCaseAndSistemaSolicitanteIgnoreCase(final String usuario, final String sistemaSolicitante) { return repositorio.findByUsuarioIgnoreCaseAndSistemaSolicitanteIgnoreCase(usuario, sistemaSolicitante).map(this::paraDominio); }
    /** @param subjectRemoto subject consultado. @return cadastro encontrado. */
    @Override public Optional<CadastroConta> findBySubjectRemoto(final String subjectRemoto) { return repositorio.findBySubjectRemoto(subjectRemoto).map(this::paraDominio); }
    /** @param status status procurado. @param criadoEm limite temporal. @return cadastros pendentes. */
    @Override public List<CadastroConta> findByStatusAndCriadoEmBefore(final StatusCadastroConta status, final OffsetDateTime criadoEm) { return repositorio.findByStatusAndCriadoEmBefore(status, criadoEm).stream().map(this::paraDominio).toList(); }
    /** @param criadoEm limite temporal. @return cadastros anteriores ao limite. */
    @Override public List<CadastroConta> findByCriadoEmBefore(final OffsetDateTime criadoEm) { return repositorio.findByCriadoEmBefore(criadoEm).stream().map(this::paraDominio).toList(); }

    private CadastroContaPersistenciaEntidade paraEntidade(final CadastroConta cadastro) { return mapeador.converter(cadastro, CadastroContaPersistenciaEntidade.class); }
    private CadastroConta paraDominio(final CadastroContaPersistenciaEntidade entidade) { return mapeador.converter(entidade, CadastroConta.class); }
}

/** Implementa a persistência de convites organizacionais. */
@Repository
class ConviteOrganizacionalPersistenciaAdaptador implements ConviteOrganizacionalPortaSaida, ConviteOrganizacionalRepositorio {
    private final ConviteOrganizacionalJpaRepositorio repositorio;
    private final MapeadorPersistenciaReflexivo mapeador = new MapeadorPersistenciaReflexivo();
    ConviteOrganizacionalPersistenciaAdaptador(final ConviteOrganizacionalJpaRepositorio repositorio) { this.repositorio = repositorio; }
    /** @param convite convite a gravar. @return convite persistido. */
    @Override public ConviteOrganizacional save(final ConviteOrganizacional convite) { return paraDominio(repositorio.save(paraEntidade(convite))); }
    /** @param codigo código consultado. @return convite correspondente. */
    @Override public Optional<ConviteOrganizacional> findByCodigoIgnoreCase(final String codigo) { return repositorio.findByCodigoIgnoreCase(codigo).map(this::paraDominio); }
    private ConviteOrganizacionalPersistenciaEntidade paraEntidade(final ConviteOrganizacional convite) { return mapeador.converter(convite, ConviteOrganizacionalPersistenciaEntidade.class); }
    private ConviteOrganizacional paraDominio(final ConviteOrganizacionalPersistenciaEntidade entidade) { return mapeador.converter(entidade, ConviteOrganizacional.class); }
}

/** Implementa a persistência dos fluxos de recuperação de senha. */
@Repository
class RecuperacaoSenhaPersistenciaAdaptador implements RecuperacaoSenhaPortaSaida, RecuperacaoSenhaRepositorio {
    private final RecuperacaoSenhaJpaRepositorio repositorio;
    private final MapeadorPersistenciaReflexivo mapeador = new MapeadorPersistenciaReflexivo();
    RecuperacaoSenhaPersistenciaAdaptador(final RecuperacaoSenhaJpaRepositorio repositorio) { this.repositorio = repositorio; }
    /** @param recuperacao fluxo a gravar. @return fluxo persistido. */
    @Override public RecuperacaoSenha save(final RecuperacaoSenha recuperacao) { return paraDominio(repositorio.save(paraEntidade(recuperacao))); }
    /** @param fluxoId identificador consultado. @return fluxo correspondente. */
    @Override public Optional<RecuperacaoSenha> findByFluxoId(final UUID fluxoId) { return repositorio.findByFluxoId(fluxoId).map(this::paraDominio); }
    /** @param emailPrincipal e-mail consultado. @return fluxo mais recente. */
    @Override public Optional<RecuperacaoSenha> findTopByEmailPrincipalOrderByAtualizadoEmDesc(final String emailPrincipal) { return repositorio.findTopByEmailPrincipalOrderByAtualizadoEmDesc(emailPrincipal).map(this::paraDominio); }
    private RecuperacaoSenhaPersistenciaEntidade paraEntidade(final RecuperacaoSenha recuperacao) { return mapeador.converter(recuperacao, RecuperacaoSenhaPersistenciaEntidade.class); }
    private RecuperacaoSenha paraDominio(final RecuperacaoSenhaPersistenciaEntidade entidade) { return mapeador.converter(entidade, RecuperacaoSenha.class); }
}

/** Implementa a persistência dos vínculos de um perfil com organizações. */
@Repository
class VinculoOrganizacionalPersistenciaAdaptador implements VinculoOrganizacionalPortaSaida, VinculoOrganizacionalRepositorio {
    private final VinculoOrganizacionalJpaRepositorio repositorio;
    private final MapeadorPersistenciaReflexivo mapeador = new MapeadorPersistenciaReflexivo();
    VinculoOrganizacionalPersistenciaAdaptador(final VinculoOrganizacionalJpaRepositorio repositorio) { this.repositorio = repositorio; }
    /** @param vinculo vínculo a gravar. @return vínculo persistido. */
    @Override public VinculoOrganizacional save(final VinculoOrganizacional vinculo) { return paraDominio(repositorio.save(paraEntidade(vinculo))); }
    /** @param organizacaoId organização consultada. @param perfilSistemaId perfil consultado. @return vínculo correspondente. */
    @Override public Optional<VinculoOrganizacional> findByOrganizacaoIdAndPerfilSistemaId(final String organizacaoId, final String perfilSistemaId) { return repositorio.findByOrganizacaoIdAndPerfilSistemaId(organizacaoId, perfilSistemaId).map(this::paraDominio); }
    /** @param perfilSistemaId perfil consultado. @return vínculos em ordem de criação. */
    @Override public List<VinculoOrganizacional> findAllByPerfilSistemaIdOrderByCriadoEmAsc(final String perfilSistemaId) { return repositorio.findAllByPerfilSistemaIdOrderByCriadoEmAsc(perfilSistemaId).stream().map(this::paraDominio).toList(); }
    private VinculoOrganizacionalPersistenciaEntidade paraEntidade(final VinculoOrganizacional vinculo) { return mapeador.converter(vinculo, VinculoOrganizacionalPersistenciaEntidade.class); }
    private VinculoOrganizacional paraDominio(final VinculoOrganizacionalPersistenciaEntidade entidade) { return mapeador.converter(entidade, VinculoOrganizacional.class); }
}
