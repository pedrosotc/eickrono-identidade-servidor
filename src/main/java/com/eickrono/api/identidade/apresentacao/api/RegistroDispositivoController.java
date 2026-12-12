package com.eickrono.api.identidade.apresentacao.api;

import com.eickrono.api.identidade.aplicacao.excecao.ApiAutenticadaException;
import com.eickrono.api.identidade.aplicacao.modelo.CadastroContaSessaoSocialResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.ContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.modelo.DispositivoSessaoRegistrado;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.PerfilSistemaProjetoPorEmailResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.ProjetoFluxoPublicoResolvido;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConsultarCadastroContaSessaoSocialPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConsultarFormasAcessoUsuarioPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.entrada.LocalizarPerfilSistemaProjetoPorEmailPortaEntrada;
import com.eickrono.api.identidade.aplicacao.servico.ClienteContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoVinculosSociaisKeycloak;
import com.eickrono.api.identidade.apresentacao.dto.ConfirmacaoRegistroRequest;
import com.eickrono.api.identidade.apresentacao.dto.ConfirmacaoRegistroResponse;
import com.eickrono.api.identidade.apresentacao.dto.PoliticaOfflineDispositivoResponse;
import com.eickrono.api.identidade.apresentacao.dto.ReenvioCodigoRequest;
import com.eickrono.api.identidade.apresentacao.dto.RegistrarEventosOfflineRequest;
import com.eickrono.api.identidade.aplicacao.comando.EventoOfflineDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.RegistrarEventosOfflineComando;
import com.eickrono.api.identidade.aplicacao.comando.DispositivoSessaoComando;
import com.eickrono.api.identidade.aplicacao.comando.ConfirmarRegistroDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.ReenviarCodigoDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.SolicitarRegistroDispositivoComando;
import com.eickrono.api.identidade.aplicacao.resultado.ConfirmacaoRegistroDispositivoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.PoliticaOfflineDispositivoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.RegistroDispositivoResultado;
import com.eickrono.api.identidade.apresentacao.dto.RegistroDispositivoRequest;
import com.eickrono.api.identidade.apresentacao.dto.RegistroDispositivoResponse;
import com.eickrono.api.identidade.apresentacao.dto.RegistroDispositivoSessaoResponse;
import com.eickrono.api.identidade.apresentacao.dto.RevogarTokenRequest;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.aplicacao.servico.OfflineDispositivoService;
import com.eickrono.api.identidade.aplicacao.servico.ResolvedorProjetoFluxoPublico;
import com.eickrono.api.identidade.aplicacao.servico.RegistroDispositivoLoginSilenciosoService;
import com.eickrono.api.identidade.aplicacao.servico.RegistroDispositivoService;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints responsáveis pelo registro e revogação de dispositivos móveis.
 */
@RestController
@RequestMapping("/identidade/dispositivos")
public class RegistroDispositivoController {
    private static final String STATUS_LIBERADO = "LIBERADO";
    private static final String STATUS_ATIVO = "ATIVO";
    private final RegistroDispositivoService registroDispositivoService;
    private final OfflineDispositivoService offlineDispositivoService;
    private final RegistroDispositivoLoginSilenciosoService registroDispositivoLoginSilenciosoService;
    private final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema;
    private final ClienteAdministracaoVinculosSociaisKeycloak clienteAdministracaoVinculosSociaisKeycloak;
    private final ResolvedorProjetoFluxoPublico resolvedorProjetoFluxoPublico;
    private final ConsultarCadastroContaSessaoSocialPortaEntrada consultarCadastroContaSessaoSocial;
    private final LocalizarPerfilSistemaProjetoPorEmailPortaEntrada localizadorPerfilSistemaProjetoPorEmail;
    private final ConsultarFormasAcessoUsuarioPortaEntrada consultarFormasAcessoUsuario;

    public RegistroDispositivoController(RegistroDispositivoService registroDispositivoService,
                                         OfflineDispositivoService offlineDispositivoService,
                                         RegistroDispositivoLoginSilenciosoService registroDispositivoLoginSilenciosoService,
                                         ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema,
                                         ClienteAdministracaoVinculosSociaisKeycloak clienteAdministracaoVinculosSociaisKeycloak,
                                         ResolvedorProjetoFluxoPublico resolvedorProjetoFluxoPublico,
                                         ConsultarCadastroContaSessaoSocialPortaEntrada consultarCadastroContaSessaoSocial,
                                         LocalizarPerfilSistemaProjetoPorEmailPortaEntrada localizadorPerfilSistemaProjetoPorEmail,
                                         ConsultarFormasAcessoUsuarioPortaEntrada consultarFormasAcessoUsuario) {
        this.registroDispositivoService = registroDispositivoService;
        this.offlineDispositivoService = offlineDispositivoService;
        this.registroDispositivoLoginSilenciosoService = registroDispositivoLoginSilenciosoService;
        this.clienteContextoPessoaPerfilSistema = clienteContextoPessoaPerfilSistema;
        this.clienteAdministracaoVinculosSociaisKeycloak = clienteAdministracaoVinculosSociaisKeycloak;
        this.resolvedorProjetoFluxoPublico = resolvedorProjetoFluxoPublico;
        this.consultarCadastroContaSessaoSocial = consultarCadastroContaSessaoSocial;
        this.localizadorPerfilSistemaProjetoPorEmail = localizadorPerfilSistemaProjetoPorEmail;
        this.consultarFormasAcessoUsuario = consultarFormasAcessoUsuario;
    }

    @PostMapping("/registro")
    public ResponseEntity<RegistroDispositivoResponse> solicitarRegistro(@Valid @RequestBody RegistroDispositivoRequest request,
                                                                         @AuthenticationPrincipal Jwt jwt) {
        RegistroDispositivoResultado resultado = registroDispositivoService.solicitarRegistro(
                mapearSolicitacaoRegistro(request), Optional.ofNullable(jwt));
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(mapearRegistro(resultado));
    }

    @PostMapping("/registro/silencioso")
    public ResponseEntity<RegistroDispositivoSessaoResponse> registrarSessaoSilenciosa(
            @Valid @RequestBody com.eickrono.api.identidade.apresentacao.dto.fluxo.DispositivoSessaoApiRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        String usuarioSub = extrairSub(jwt)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuario autenticado ausente"
                ));
        ContextoPessoaPerfilSistema contexto = resolverContextoSessaoSocial(usuarioSub)
                .orElseThrow(() -> ApiAutenticadaException.conflito(
                        "social_sem_conta_local",
                        resolverMensagemSocialSemPerfilSistemaNoProjeto(jwt, request),
                        montarDetalhesSocialSemPerfilSistemaNoProjeto(usuarioSub, jwt, request)
                ));
        validarContaLiberadaParaSessaoSocial(contexto, usuarioSub);
        DispositivoSessaoRegistrado resposta = registroDispositivoLoginSilenciosoService.registrar(
                contexto, mapearDispositivoSessao(request));
        return ResponseEntity.ok(new RegistroDispositivoSessaoResponse(
                resposta.tokenDispositivo(),
                resposta.tokenDispositivoExpiraEm()
        ));
    }

    @PostMapping("/registro/{id}/confirmacao")
    public ResponseEntity<ConfirmacaoRegistroResponse> confirmarRegistro(@PathVariable("id") UUID id,
                                                                         @Valid @RequestBody ConfirmacaoRegistroRequest request,
                                                                         @AuthenticationPrincipal Jwt jwt) {
        ConfirmacaoRegistroDispositivoResultado resultado = registroDispositivoService.confirmarRegistro(
                id, mapearConfirmacaoRegistro(request), Optional.ofNullable(jwt));
        return ResponseEntity.ok(mapearConfirmacaoRegistro(resultado));
    }

    @PostMapping("/offline/eventos")
    public ResponseEntity<Void> registrarEventosOffline(@AuthenticationPrincipal Jwt jwt,
                                                        @RequestHeader("X-Device-Token") String tokenDispositivo,
                                                        @RequestBody RegistrarEventosOfflineRequest request) {
        offlineDispositivoService.registrarEventosOffline(
                extrairSub(jwt).orElseThrow(),
                tokenDispositivo,
                mapearRegistroEventosOffline(request));
        return ResponseEntity.accepted().build();
    }

    @org.springframework.web.bind.annotation.GetMapping("/offline/politica")
    public ResponseEntity<PoliticaOfflineDispositivoResponse> obterPoliticaOffline() {
        return ResponseEntity.ok(mapearPoliticaOffline(offlineDispositivoService.obterPolitica()));
    }

    /**
     * Converte o contrato HTTP de reconciliação em comando do caso de uso.
     *
     * @param request corpo HTTP com os eventos do dispositivo.
     * @return comando independente do transporte para a camada de aplicação.
     */
    private RegistrarEventosOfflineComando mapearRegistroEventosOffline(
            RegistrarEventosOfflineRequest request) {
        return new RegistrarEventosOfflineComando(request == null ? List.of() : request.eventos().stream()
                .map(evento -> new EventoOfflineDispositivoComando(
                        evento.tipoEvento(), evento.ocorridoEm(), evento.detalhes()))
                .toList());
    }

    /**
     * Converte o resultado de aplicação para o contrato HTTP público existente.
     *
     * @param resultado política calculada pelo caso de uso.
     * @return resposta serializável sem expor o modelo de aplicação.
     */
    private PoliticaOfflineDispositivoResponse mapearPoliticaOffline(
            PoliticaOfflineDispositivoResultado resultado) {
        return new PoliticaOfflineDispositivoResponse(
                resultado.permitido(),
                resultado.tempoMaximoMinutos(),
                resultado.exigeReconciliacao(),
                resultado.condicoesBloqueio());
    }

    /**
     * Converte os dados HTTP de dispositivo para o comando usado pela aplicação.
     *
     * @param request contrato HTTP recebido na abertura silenciosa de sessão.
     * @return comando sem anotações ou tipos do transporte web.
     */
    private DispositivoSessaoComando mapearDispositivoSessao(
            final com.eickrono.api.identidade.apresentacao.dto.fluxo.DispositivoSessaoApiRequest request) {
        return new DispositivoSessaoComando(
                request.plataforma(),
                request.aplicacaoId(),
                request.identificadorInstalacao(),
                request.modelo(),
                request.fabricante(),
                request.sistemaOperacional(),
                request.versaoSistema(),
                request.versaoApp());
    }

    @PostMapping("/registro/{id}/reenviar")
    public ResponseEntity<Void> reenviarCodigos(@PathVariable("id") UUID id,
                                                @RequestBody(required = false) ReenvioCodigoRequest request) {
        registroDispositivoService.reenviarCodigos(id, mapearReenvioCodigo(request));
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    /**
     * Converte o contrato HTTP de solicitação no comando puro do caso de uso.
     *
     * @param request corpo HTTP validado com dados do dispositivo.
     * @return comando de aplicação sem anotações ou tipos da apresentação.
     */
    private SolicitarRegistroDispositivoComando mapearSolicitacaoRegistro(
            RegistroDispositivoRequest request) {
        RegistroDispositivoRequest requisicao = Objects.requireNonNull(request, "request é obrigatório");
        return new SolicitarRegistroDispositivoComando(
                requisicao.getEmail(),
                requisicao.getTelefone(),
                requisicao.getFingerprint(),
                requisicao.getPlataforma(),
                requisicao.getVersaoAplicativo(),
                requisicao.getChavePublica());
    }

    /**
     * Converte o contrato HTTP de confirmação no comando puro do caso de uso.
     *
     * @param request corpo HTTP validado com os códigos informados.
     * @return comando de aplicação com os códigos de e-mail e SMS.
     */
    private ConfirmarRegistroDispositivoComando mapearConfirmacaoRegistro(
            ConfirmacaoRegistroRequest request) {
        ConfirmacaoRegistroRequest requisicao = Objects.requireNonNull(request, "request é obrigatório");
        return new ConfirmarRegistroDispositivoComando(
                requisicao.getCodigoSms(), requisicao.getCodigoEmail());
    }

    /**
     * Converte a seleção HTTP de canais para o comando de reenvio.
     *
     * @param request corpo opcional recebido do cliente.
     * @return comando com valores nulos quando o cliente usar o padrão de canais.
     */
    private ReenviarCodigoDispositivoComando mapearReenvioCodigo(ReenvioCodigoRequest request) {
        return request == null
                ? new ReenviarCodigoDispositivoComando(null, null)
                : new ReenviarCodigoDispositivoComando(
                        request.getReenviarSms(), request.getReenviarEmail());
    }

    /**
     * Converte o resultado de início de registro para o contrato HTTP vigente.
     *
     * @param resultado dados puros retornados pela aplicação.
     * @return resposta serializável enviada ao cliente HTTP.
     */
    private RegistroDispositivoResponse mapearRegistro(RegistroDispositivoResultado resultado) {
        return new RegistroDispositivoResponse(
                resultado.registroId(),
                resultado.expiraEm(),
                resultado.status(),
                resultado.canaisConfirmacao());
    }

    /**
     * Converte o resultado de confirmação para o contrato HTTP vigente.
     *
     * @param resultado dados puros do token emitido.
     * @return resposta serializável com token e instantes correspondentes.
     */
    private ConfirmacaoRegistroResponse mapearConfirmacaoRegistro(
            ConfirmacaoRegistroDispositivoResultado resultado) {
        return new ConfirmacaoRegistroResponse(
                resultado.tokenDispositivo(),
                resultado.tokenExpiraEm(),
                resultado.registroId(),
                resultado.emitidoEm());
    }

    @PostMapping("/revogar")
    public ResponseEntity<Void> revogarToken(@AuthenticationPrincipal Jwt jwt,
                                             @RequestHeader("X-Device-Token") String tokenDispositivo,
                                             @RequestBody(required = false) RevogarTokenRequest request) {
        MotivoRevogacaoToken motivo = Optional.ofNullable(request)
                .map(RevogarTokenRequest::getMotivo)
                .flatMap(this::mapearMotivo)
                .orElse(MotivoRevogacaoToken.SOLICITACAO_CLIENTE);
        registroDispositivoService.revogarToken(
                extrairSub(jwt).orElseThrow(),
                tokenDispositivo,
                motivo);
        return ResponseEntity.noContent().build();
    }

    private Optional<String> extrairSub(Jwt jwt) {
        return Optional.ofNullable(jwt).map(Jwt::getSubject);
    }

    private Optional<MotivoRevogacaoToken> mapearMotivo(String valor) {
        if (!StringUtils.hasText(valor)) {
            return Optional.empty();
        }
        try {
            return Optional.of(MotivoRevogacaoToken.valueOf(valor.toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    private Map<String, Object> montarDetalhesSocialSemPerfilSistemaNoProjeto(
            final String usuarioSub,
            final Jwt jwt,
            final com.eickrono.api.identidade.apresentacao.dto.fluxo.DispositivoSessaoApiRequest request) {
        ProjetoFluxoPublicoResolvido projeto = resolvedorProjetoFluxoPublico.resolverAtivo(request.aplicacaoId());
        Optional<PerfilSistemaProjetoPorEmailResolvido> perfilSistemaProjetoAtual =
                localizarPerfilSistemaNoProjetoAtual(projeto, extrairEmail(jwt));
        Map<String, Object> detalhes = new LinkedHashMap<>();
        detalhes.put("sub", usuarioSub);
        detalhes.put("acaoSugerida", "ABRIR_CADASTRO");
        Optional<String> emailSocial = extrairEmail(jwt);
        emailSocial.ifPresent(email -> detalhes.put("email", email));
        perfilSistemaProjetoAtual.ifPresent(perfilSistema -> {
            detalhes.put("acaoSugerida", "ENTRAR_E_VINCULAR");
            detalhes.put("loginSugerido", perfilSistema.identificadorPublicoSistemaSugerido());
            detalhes.put("emailContaExistente", perfilSistema.emailNormalizado());
        });

        final String[] provedorSocial = new String[1];
        final String[] identificadorExterno = new String[1];
        final String[] nomeUsuarioExterno = new String[1];
        final String[] nomeExibicaoExterno = new String[1];
        final String[] urlAvatarExterno = new String[1];
        try {
            listarIdentidadesFederadasSeguras(usuarioSub).stream()
                    .findFirst()
                    .ifPresent(identidade -> {
                        provedorSocial[0] = identidade.provedor().getAliasApi();
                        identificadorExterno[0] = identidade.identificadorExterno();
                        nomeUsuarioExterno[0] = identidade.nomeUsuarioExterno();
                        nomeExibicaoExterno[0] = normalizarTexto(
                                identidade.nomeExibicaoExterno(),
                                jwt.getClaimAsString("name")
                        );
                        urlAvatarExterno[0] = normalizarTexto(
                                identidade.urlAvatarExterno(),
                                jwt.getClaimAsString("picture"),
                                jwt.getClaimAsString("avatar_url"),
                                jwt.getClaimAsString("avatar")
                        );
                        detalhes.put("provedor", identidade.provedor().getAliasApi());
                        detalhes.put("identificadorExterno", identidade.identificadorExterno());
                        if (StringUtils.hasText(identidade.nomeUsuarioExterno())) {
                            detalhes.put("nomeUsuarioExterno", identidade.nomeUsuarioExterno());
                        }
                        if (StringUtils.hasText(nomeExibicaoExterno[0])) {
                            detalhes.put("nomeExibicaoExterno", nomeExibicaoExterno[0]);
                        }
                        if (StringUtils.hasText(urlAvatarExterno[0])) {
                            detalhes.put("urlAvatarExterno", urlAvatarExterno[0]);
                        }
                    });
        } catch (RuntimeException ignored) {
            // Mantém o contrato mínimo do erro mesmo quando a consulta administrativa falhar.
        }
        return detalhes;
    }

    private String resolverMensagemSocialSemPerfilSistemaNoProjeto(
            final Jwt jwt,
            final com.eickrono.api.identidade.apresentacao.dto.fluxo.DispositivoSessaoApiRequest request) {
        return resolverPerfilSistemaNoProjetoAtual(request.aplicacaoId(), extrairEmail(jwt))
                .map(perfilSistema -> "Ja existe uma conta neste projeto com o mesmo e-mail desta rede social. Deseja entrar e vincular agora?")
                .orElse("Esta rede social foi autenticada com sucesso, mas ainda nao esta ligada a uma conta local. Deseja abrir o cadastro com os dados recebidos?");
    }

    private Optional<String> extrairEmail(final Jwt jwt) {
        return Optional.ofNullable(jwt)
                .map(token -> token.getClaimAsString("email"))
                .map(String::trim)
                .filter(valor -> !valor.isEmpty())
                .map(valor -> valor.toLowerCase(Locale.ROOT));
    }

    private String normalizarTexto(final String... valores) {
        for (String valor : valores) {
            if (StringUtils.hasText(valor)) {
                return valor.trim();
            }
        }
        return null;
    }

    private Optional<PerfilSistemaProjetoPorEmailResolvido> resolverPerfilSistemaNoProjetoAtual(final String aplicacaoId,
                                                                                                final Optional<String> emailSocial) {
        if (!StringUtils.hasText(aplicacaoId) || emailSocial.isEmpty()) {
            return Optional.empty();
        }
        try {
            ProjetoFluxoPublicoResolvido projeto = resolvedorProjetoFluxoPublico.resolverAtivo(aplicacaoId);
            return localizarPerfilSistemaNoProjetoAtual(projeto, emailSocial);
        } catch (RuntimeException ignored) {
            return Optional.empty();
        }
    }

    private Optional<PerfilSistemaProjetoPorEmailResolvido> localizarPerfilSistemaNoProjetoAtual(
            final ProjetoFluxoPublicoResolvido projeto,
            final Optional<String> emailSocial) {
        if (projeto == null || emailSocial.isEmpty()) {
            return Optional.empty();
        }
        return localizadorPerfilSistemaProjetoPorEmail.localizar(projeto.clienteEcossistemaId(), emailSocial.get());
    }

    private Optional<ContextoPessoaPerfilSistema> resolverContextoSessaoSocial(final String usuarioSub) {
        Optional<ContextoPessoaPerfilSistema> contextoDireto = clienteContextoPessoaPerfilSistema.buscarPorSub(usuarioSub);
        if (contextoDireto.isPresent()) {
            return contextoDireto;
        }

        for (IdentidadeFederadaKeycloak identidadeFederada : listarIdentidadesFederadasSeguras(usuarioSub)) {
            Optional<ContextoPessoaPerfilSistema> contextoPorFormaAcesso = consultarFormasAcessoUsuario
                    .localizarSubPorFormaSocial(
                            identidadeFederada.provedor().getAliasFormaAcesso(),
                            identidadeFederada.identificadorCanonico()
                    )
                    .flatMap(clienteContextoPessoaPerfilSistema::buscarPorSub);
            if (contextoPorFormaAcesso.isPresent()) {
                return contextoPorFormaAcesso;
            }
        }

        return Optional.empty();
    }

    private void validarContaLiberadaParaSessaoSocial(final ContextoPessoaPerfilSistema contexto, final String usuarioSub) {
        String statusPerfilSistema = Optional.ofNullable(contexto.statusPerfilSistema())
                .map(String::trim)
                .filter(valor -> !valor.isEmpty())
                .orElse(STATUS_LIBERADO);
        if (STATUS_LIBERADO.equalsIgnoreCase(statusPerfilSistema) || STATUS_ATIVO.equalsIgnoreCase(statusPerfilSistema)) {
            Optional<CadastroContaSessaoSocialResolvido> cadastroConta = resolverCadastroContaSessaoSocial(contexto, usuarioSub);
            if (cadastroConta.map(CadastroContaSessaoSocialResolvido::emailConfirmado).orElse(false)
                    || emailPrincipalLocalVerificado(contexto)) {
                return;
            }
            throw new ApiAutenticadaException(
                    HttpStatus.FORBIDDEN,
                    "conta_nao_liberada",
                    "A conta ainda não está liberada para utilizar o aplicativo.",
                    montarDetalhesContaNaoLiberadaSocial(
                            contexto,
                            usuarioSub,
                            statusPerfilSistema,
                            cadastroConta,
                            false,
                            "EMAIL_NAO_CONFIRMADO",
                            null)
            );
        }
        if (statusIndicaContaDesabilitada(statusPerfilSistema)) {
            throw new ApiAutenticadaException(
                    HttpStatus.FORBIDDEN,
                    "conta_desabilitada",
                    "A conta está desabilitada para autenticação.",
                    montarDetalhesContaNaoLiberadaSocial(
                            contexto,
                            usuarioSub,
                            statusPerfilSistema,
                            resolverCadastroContaSessaoSocial(contexto, usuarioSub),
                            null,
                            "STATUS_DESABILITADO",
                            "SUPORTE")
            );
        }
        throw new ApiAutenticadaException(
                HttpStatus.FORBIDDEN,
                "conta_nao_liberada",
                "A conta ainda não está liberada para utilizar o aplicativo.",
                montarDetalhesContaNaoLiberadaSocial(
                        contexto,
                        usuarioSub,
                        statusPerfilSistema,
                        resolverCadastroContaSessaoSocial(contexto, usuarioSub),
                        null,
                        null,
                        null)
        );
    }

    private Map<String, Object> montarDetalhesContaNaoLiberadaSocial(final ContextoPessoaPerfilSistema contexto,
                                                                     final String usuarioSub,
                                                                     final String statusPerfilSistema,
                                                                     final Optional<CadastroContaSessaoSocialResolvido> cadastroConta,
                                                                     final Boolean emailVerificado,
                                                                     final String motivoBloqueio,
                                                                     final String acaoSugerida) {
        Map<String, Object> detalhes = new LinkedHashMap<>();
        detalhes.put("sub", usuarioSub);
        detalhes.put("statusUsuario", statusPerfilSistema);
        if (StringUtils.hasText(contexto.emailPrincipal())) {
            detalhes.put("email", contexto.emailPrincipal());
        }
        if (emailVerificado != null) {
            detalhes.put("emailVerificado", emailVerificado);
        }
        if (StringUtils.hasText(motivoBloqueio)) {
            detalhes.put("motivoBloqueio", motivoBloqueio);
        }
        if (StringUtils.hasText(acaoSugerida)) {
            detalhes.put("acaoSugerida", acaoSugerida);
        }
        cadastroConta
                .map(cadastro -> cadastro.cadastroId().toString())
                .ifPresent(cadastroId -> detalhes.put("cadastroId", cadastroId));
        return detalhes;
    }

    private boolean statusIndicaContaDesabilitada(final String statusPerfilSistema) {
        String normalizado = statusPerfilSistema.trim().toUpperCase(Locale.ROOT);
        return normalizado.equals("DESABILITADO")
                || normalizado.equals("DESATIVADO")
                || normalizado.equals("INATIVO")
                || normalizado.equals("BLOQUEADO")
                || normalizado.equals("SUSPENSO");
    }

    private Optional<CadastroContaSessaoSocialResolvido> resolverCadastroContaSessaoSocial(final ContextoPessoaPerfilSistema contexto,
                                                                                            final String usuarioSub) {
        Optional<CadastroContaSessaoSocialResolvido> cadastroPorContexto = Optional.ofNullable(contexto.sub())
                .filter(StringUtils::hasText)
                .flatMap(consultarCadastroContaSessaoSocial::localizarPorSub);
        if (cadastroPorContexto.isPresent()) {
            return cadastroPorContexto;
        }
        return Optional.ofNullable(usuarioSub)
                .filter(StringUtils::hasText)
                .flatMap(consultarCadastroContaSessaoSocial::localizarPorSub);
    }

    private boolean emailPrincipalLocalVerificado(final ContextoPessoaPerfilSistema contexto) {
        if (contexto == null) {
            return true;
        }
        if (StringUtils.hasText(contexto.sub())) {
            return consultarFormasAcessoUsuario.emailPrincipalVerificadoPorSub(contexto.sub());
        }
        return consultarFormasAcessoUsuario.emailPrincipalVerificadoPorEmail(contexto.emailPrincipal());
    }

    private java.util.List<IdentidadeFederadaKeycloak> listarIdentidadesFederadasSeguras(final String usuarioSub) {
        try {
            return clienteAdministracaoVinculosSociaisKeycloak.listarIdentidadesFederadas(usuarioSub);
        } catch (RuntimeException ignored) {
            return java.util.List.of();
        }
    }
}
