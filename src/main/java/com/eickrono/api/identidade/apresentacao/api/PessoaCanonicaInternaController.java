package com.eickrono.api.identidade.apresentacao.api;

import com.eickrono.api.identidade.aplicacao.porta.entrada.ResolverPessoaIdCentralPorSubPortaEntrada;
import com.eickrono.api.identidade.apresentacao.dto.cadastro.ResolverPessoaIdCentralInternoApiRequest;
import com.eickrono.api.identidade.apresentacao.dto.cadastro.ResolverPessoaIdCentralInternoApiResposta;
import com.eickrono.api.identidade.infraestrutura.configuracao.IntegracaoInternaProperties;
import com.eickrono.api.identidade.infraestrutura.configuracao.ValidadorChamadaInterna;
import jakarta.validation.Valid;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Expõe a referência mínima de pessoa a serviços internos autorizados.
 */
@RestController
@RequestMapping("/identidade/pessoas/interna")
public final class PessoaCanonicaInternaController {

    /** Cabeçalho compartilhado adicionalmente validado em chamadas internas. */
    private static final String HEADER_SEGREDO_INTERNO =
            "X-Eickrono-Internal-Secret";

    /** Caso de uso que resolve a pessoa por sujeito OIDC. */
    private final ResolverPessoaIdCentralPorSubPortaEntrada
            resolverPessoaIdCentral;

    /** Valida o segredo interno e o cliente identificado no JWT. */
    private final ValidadorChamadaInterna validadorChamadaInterna;

    /** Cliente OAuth de Pagamentos autorizado nesta consulta. */
    private final String clientePagamento;

    /**
     * Configura a consulta restrita ao cliente de serviço de Pagamentos.
     *
     * @param resolvedorPessoa consulta de aplicação do ID por sujeito OIDC.
     * @param integracaoInternaProperties configuração do cliente autorizado.
     * @param validador validador do segredo e do cliente presente no JWT.
     */
    public PessoaCanonicaInternaController(
            final ResolverPessoaIdCentralPorSubPortaEntrada resolvedorPessoa,
            final IntegracaoInternaProperties integracaoInternaProperties,
            final ValidadorChamadaInterna validador) {
        this.resolverPessoaIdCentral = Objects.requireNonNull(
                resolvedorPessoa, "resolvedorPessoa é obrigatório");
        this.validadorChamadaInterna = Objects.requireNonNull(
                validador, "validador é obrigatório");
        IntegracaoInternaProperties propriedades = Objects.requireNonNull(
                integracaoInternaProperties, "properties é obrigatório");
        this.clientePagamento = Objects.requireNonNull(
                propriedades.getClientePagamento(),
                "clientePagamento é obrigatório");
    }

    /**
     * Resolve o ID central sem devolver nome, e-mail ou outros dados pessoais.
     *
     * @param segredoInterno segredo compartilhado exigido na chamada interna.
     * @param jwt token de serviço validado pelo servidor de recursos.
     * @param request sujeito OIDC validado pelo backend chamador.
     * @return referência canônica da pessoa ativa.
     * @throws ResponseStatusException quando o cliente não tem autorização ou
     *         não existe pessoa ativa.
     */
    @PostMapping("/resolver-id-central")
    public ResolverPessoaIdCentralInternoApiResposta resolver(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @Valid @RequestBody
            final ResolverPessoaIdCentralInternoApiRequest request) {
        validadorChamadaInterna.validar(
                segredoInterno,
                jwt,
                "PessoaCanonicaInternaController",
                clientePagamento);
        Long pessoaIdCentral = resolverPessoaIdCentral.resolver(request.sub())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pessoa canônica ativa não encontrada."));
        return new ResolverPessoaIdCentralInternoApiResposta(pessoaIdCentral);
    }
}
