package com.eickrono.api.identidade.apresentacao.api;

import com.eickrono.api.identidade.aplicacao.servico.VinculoOrganizacionalService;
import com.eickrono.api.identidade.aplicacao.resultado.VinculoOrganizacionalResultado;
import com.eickrono.api.identidade.aplicacao.resultado.VinculosOrganizacionaisResultado;
import com.eickrono.api.identidade.apresentacao.dto.VinculoOrganizacionalDto;
import com.eickrono.api.identidade.apresentacao.dto.VinculosOrganizacionaisDto;
import java.util.Objects;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints para leitura dos vínculos organizacionais do usuário autenticado.
 */
@RestController
@RequestMapping("/identidade/vinculos-organizacionais")
public class VinculosOrganizacionaisController {

    private final VinculoOrganizacionalService vinculoOrganizacionalService;

    public VinculosOrganizacionaisController(final VinculoOrganizacionalService vinculoOrganizacionalService) {
        this.vinculoOrganizacionalService = Objects.requireNonNull(
                vinculoOrganizacionalService,
                "vinculoOrganizacionalService é obrigatório"
        );
    }

    @GetMapping
    public ResponseEntity<VinculosOrganizacionaisDto> listar(@AuthenticationPrincipal final Jwt jwt) {
        VinculosOrganizacionaisResultado resultado = vinculoOrganizacionalService.listar(
                Objects.requireNonNull(jwt, "jwt é obrigatório"));
        return ResponseEntity.ok(mapearResposta(resultado));
    }

    /**
     * Converte resultados de aplicação no contrato HTTP de vínculos organizacionais.
     *
     * @param resultado vínculos consultados pela camada de aplicação.
     * @return resposta serializável preservada para os consumidores REST.
     */
    private VinculosOrganizacionaisDto mapearResposta(
            final VinculosOrganizacionaisResultado resultado) {
        List<VinculoOrganizacionalDto> vinculos = resultado.vinculos().stream()
                .map(this::mapearItem)
                .toList();
        return new VinculosOrganizacionaisDto(vinculos);
    }

    /**
     * Converte um item de aplicação no item exposto pelo contrato HTTP.
     *
     * @param resultado vínculo retornado pelo caso de uso.
     * @return DTO público equivalente ao vínculo consultado.
     */
    private VinculoOrganizacionalDto mapearItem(final VinculoOrganizacionalResultado resultado) {
        return new VinculoOrganizacionalDto(
                resultado.organizacaoId(),
                resultado.nomeOrganizacao(),
                resultado.conviteCodigo(),
                resultado.emailConvidado(),
                resultado.exigeContaSeparada(),
                resultado.vinculadoEm());
    }
}
