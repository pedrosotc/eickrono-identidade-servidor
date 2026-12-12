package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.ContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.resultado.VinculoOrganizacionalResultado;
import com.eickrono.api.identidade.aplicacao.resultado.VinculosOrganizacionaisResultado;
import com.eickrono.api.identidade.dominio.modelo.VinculoOrganizacional;
import com.eickrono.api.identidade.dominio.repositorio.VinculoOrganizacionalRepositorio;
import java.util.List;
import java.util.Objects;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço para leitura dos vínculos organizacionais do usuário autenticado.
 */
@Service
public class VinculoOrganizacionalService {

    private final VinculoOrganizacionalRepositorio vinculoOrganizacionalRepositorio;
    private final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema;

    public VinculoOrganizacionalService(final VinculoOrganizacionalRepositorio vinculoOrganizacionalRepositorio,
                                        final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema) {
        this.vinculoOrganizacionalRepositorio = Objects.requireNonNull(
                vinculoOrganizacionalRepositorio,
                "vinculoOrganizacionalRepositorio é obrigatório"
        );
        this.clienteContextoPessoaPerfilSistema = Objects.requireNonNull(
                clienteContextoPessoaPerfilSistema,
                "clienteContextoPessoaPerfilSistema é obrigatório"
        );
    }

    /**
     * Consulta os vínculos organizacionais associados ao perfil do usuário.
     *
     * @param jwt token autenticado do qual é extraído o identificador remoto.
     * @return resultado de aplicação com os vínculos encontrados, possivelmente vazio.
     */
    @Transactional(readOnly = true)
    public VinculosOrganizacionaisResultado listar(final Jwt jwt) {
        String sub = Objects.requireNonNull(jwt, "jwt é obrigatório").getSubject();
        List<VinculoOrganizacionalResultado> vinculos = clienteContextoPessoaPerfilSistema.buscarPorSub(sub)
                .map(ContextoPessoaPerfilSistema::perfilSistemaId)
                .map(vinculoOrganizacionalRepositorio::findAllByPerfilSistemaIdOrderByCriadoEmAsc)
                .stream()
                .flatMap(List::stream)
                .map(this::montarItem)
                .toList();
        return new VinculosOrganizacionaisResultado(vinculos);
    }

    /**
     * Converte o modelo de domínio no resultado consumido pelo adaptador de entrada.
     *
     * @param vinculo vínculo organizacional persistido no domínio.
     * @return item de resultado independente do transporte HTTP.
     */
    private VinculoOrganizacionalResultado montarItem(final VinculoOrganizacional vinculo) {
        return new VinculoOrganizacionalResultado(
                vinculo.getOrganizacaoId(),
                vinculo.getNomeOrganizacao(),
                vinculo.getConviteCodigo(),
                vinculo.getEmailConvidado(),
                vinculo.isExigeContaSeparada(),
                vinculo.getCriadoEm()
        );
    }
}
