package com.eickrono.api.identidade.apresentacao.api;

import com.eickrono.api.identidade.aplicacao.modelo.PessoaCanonicaConfirmada;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConfirmarPessoaCanonicaCadastroPortaEntrada;
import com.eickrono.api.identidade.apresentacao.dto.cadastro.ConfirmacaoPessoaCadastroInternoApiRequest;
import com.eickrono.api.identidade.apresentacao.dto.cadastro.ConfirmacaoPessoaCadastroInternoApiResposta;
import com.eickrono.api.identidade.infraestrutura.configuracao.IntegracaoInternaProperties;
import com.eickrono.api.identidade.infraestrutura.configuracao.ValidadorChamadaInterna;
import jakarta.validation.Valid;
import java.util.Objects;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/identidade/pessoas/interna")
public class PessoasInternaController {

    private static final String HEADER_SEGREDO_INTERNO = "X-Eickrono-Internal-Secret";

    private final ConfirmarPessoaCanonicaCadastroPortaEntrada confirmarPessoaCanonicaCadastro;
    private final ValidadorChamadaInterna validadorChamadaInterna;
    private final String clienteAutenticacao;

    public PessoasInternaController(final ConfirmarPessoaCanonicaCadastroPortaEntrada confirmarPessoaCanonicaCadastro,
                                    final IntegracaoInternaProperties integracaoInternaProperties,
                                    final ValidadorChamadaInterna validadorChamadaInterna) {
        this.confirmarPessoaCanonicaCadastro = Objects.requireNonNull(
                confirmarPessoaCanonicaCadastro,
                "confirmarPessoaCanonicaCadastro é obrigatório"
        );
        this.validadorChamadaInterna = Objects.requireNonNull(
                validadorChamadaInterna,
                "validadorChamadaInterna é obrigatório"
        );
        this.clienteAutenticacao = Objects.requireNonNull(
                Objects.requireNonNull(integracaoInternaProperties, "integracaoInternaProperties é obrigatório")
                        .getClienteAutenticacao(),
                "integracao.interna.cliente-autenticacao é obrigatório"
        );
    }

    @PostMapping("/confirmacoes-email")
    public ConfirmacaoPessoaCadastroInternoApiResposta confirmarPessoaCadastro(
            @RequestHeader(HEADER_SEGREDO_INTERNO) final String segredoInterno,
            @AuthenticationPrincipal final Jwt jwt,
            @Valid @RequestBody final ConfirmacaoPessoaCadastroInternoApiRequest request) {
        validadorChamadaInterna.validar(segredoInterno, jwt, "PessoasInternaController", clienteAutenticacao);
        PessoaCanonicaConfirmada pessoa = confirmarPessoaCanonicaCadastro.confirmarEmailCadastro(
                request.sub(),
                request.email(),
                request.nomeCompleto(),
                request.confirmadoEm()
        );
        return ConfirmacaoPessoaCadastroInternoApiResposta.de(pessoa);
    }
}
