package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.excecao.ApiAutenticadaException;
import com.eickrono.api.identidade.aplicacao.comando.AtualizarAvatarPreferidoComando;
import com.eickrono.api.identidade.aplicacao.modelo.FormaSocialCanonica;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.PreferenciaAvatarProjeto;
import com.eickrono.api.identidade.aplicacao.modelo.ProjetoFluxoPublicoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import com.eickrono.api.identidade.aplicacao.resultado.VinculoSocialResultado;
import com.eickrono.api.identidade.aplicacao.resultado.VinculosSociaisResultado;
import com.eickrono.api.identidade.aplicacao.porta.saida.AvatarSocialProjetoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorUsuarioFormaAcessoPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

/**
 * Serviço para manutenção de vínculos sociais.
 */
@Service
public class VinculoSocialService {

    private final LocalizadorUsuarioFormaAcessoPortaSaida localizadorUsuarioFormaAcesso;
    private final AuditoriaService auditoriaService;
    private final ClienteAdministracaoVinculosSociaisKeycloak clienteAdministracaoVinculosSociaisKeycloak;
    private final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak;
    private final AutenticacaoSessaoInternaServico autenticacaoSessaoInternaServico;
    private final JwtDecoder jwtDecoder;
    private final ResolvedorProjetoFluxoPublico resolvedorProjetoFluxoPublico;
    private final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc;

    public VinculoSocialService(LocalizadorUsuarioFormaAcessoPortaSaida localizadorUsuarioFormaAcesso,
                                AuditoriaService auditoriaService,
                                ClienteAdministracaoVinculosSociaisKeycloak clienteAdministracaoVinculosSociaisKeycloak,
                                ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
                                AutenticacaoSessaoInternaServico autenticacaoSessaoInternaServico,
                                JwtDecoder jwtDecoder,
                                ResolvedorProjetoFluxoPublico resolvedorProjetoFluxoPublico,
                                AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc) {
        this.localizadorUsuarioFormaAcesso = Objects.requireNonNull(
                localizadorUsuarioFormaAcesso,
                "localizadorUsuarioFormaAcesso é obrigatório");
        this.auditoriaService = auditoriaService;
        this.clienteAdministracaoVinculosSociaisKeycloak = clienteAdministracaoVinculosSociaisKeycloak;
        this.clienteAdministracaoCadastroKeycloak = clienteAdministracaoCadastroKeycloak;
        this.autenticacaoSessaoInternaServico = autenticacaoSessaoInternaServico;
        this.jwtDecoder = jwtDecoder;
        this.resolvedorProjetoFluxoPublico = resolvedorProjetoFluxoPublico;
        this.avatarSocialProjetoJdbc = avatarSocialProjetoJdbc;
    }

    @Transactional
    /**
     * Lista e sincroniza os vínculos sociais do usuário no contexto padrão.
     *
     * @param jwt token autenticado que identifica o usuário.
     * @return visão pura dos vínculos e da preferência de avatar.
     */
    public VinculosSociaisResultado listar(final Jwt jwt) {
        return listar(jwt, null);
    }

    @Transactional
    /**
     * Lista e sincroniza os vínculos sociais considerando a aplicação indicada.
     *
     * @param jwt token autenticado que identifica o usuário.
     * @param aplicacaoId identificador opcional da aplicação ou projeto.
     * @return visão pura dos vínculos e da preferência de avatar.
     */
    public VinculosSociaisResultado listar(final Jwt jwt, final String aplicacaoId) {
        Jwt jwtLocal = Objects.requireNonNull(jwt, "jwt é obrigatório");
        OffsetDateTime instanteSincronizacao = OffsetDateTime.now();
        List<IdentidadeFederadaKeycloak> identidadesFederadas = clienteAdministracaoVinculosSociaisKeycloak
                .listarIdentidadesFederadas(jwtLocal.getSubject());
        sincronizarModeloCanonico(jwtLocal, instanteSincronizacao, identidadesFederadas, aplicacaoId);
        return montarResposta(resolverProjetoOpcional(aplicacaoId), jwtLocal.getSubject());
    }

    @Transactional
    /**
     * Vincula uma identidade social no contexto padrão do usuário autenticado.
     *
     * @param jwt token autenticado do proprietário do vínculo.
     * @param aliasProvedor alias do provedor social.
     * @param tokenExterno credencial social recebida do provedor.
     * @return visão pura atualizada dos vínculos.
     */
    public VinculosSociaisResultado vincular(final Jwt jwt,
                                       final String aliasProvedor,
                                       final String tokenExterno) {
        return vincular(jwt, aliasProvedor, tokenExterno, null, null, null);
    }

    @Transactional
    /**
     * Vincula uma identidade social e sincroniza os dados no projeto indicado.
     *
     * @param jwt token autenticado do proprietário do vínculo.
     * @param aliasProvedor alias do provedor social.
     * @param tokenExterno credencial social recebida do provedor.
     * @param aplicacaoId identificador opcional da aplicação ou projeto.
     * @param nomeExibicaoExterno nome externo usado como complemento do vínculo.
     * @param urlAvatarExterno URL externa do avatar usada como complemento.
     * @return visão pura atualizada dos vínculos.
     */
    public VinculosSociaisResultado vincular(final Jwt jwt,
                                       final String aliasProvedor,
                                       final String tokenExterno,
                                       final String aplicacaoId,
                                       final String nomeExibicaoExterno,
                                       final String urlAvatarExterno) {
        return vincular(
                jwt,
                aliasProvedor,
                tokenExterno,
                aplicacaoId,
                nomeExibicaoExterno,
                urlAvatarExterno,
                false);
    }

    @Transactional
    /**
     * Vincula uma identidade social validada e sincroniza sua preferência de avatar.
     *
     * @param jwt token autenticado do proprietário do vínculo.
     * @param aliasProvedor alias do provedor social.
     * @param tokenExterno credencial social recebida do provedor.
     * @param aplicacaoId identificador opcional da aplicação ou projeto.
     * @param nomeExibicaoExterno nome externo usado como complemento do vínculo.
     * @param urlAvatarExterno URL externa do avatar usada como complemento.
     * @param avatarPreferido indica se o vínculo deve ser selecionado como avatar.
     * @return visão pura atualizada dos vínculos.
     */
    public VinculosSociaisResultado vincular(final Jwt jwt,
                                       final String aliasProvedor,
                                       final String tokenExterno,
                                       final String aplicacaoId,
                                       final String nomeExibicaoExterno,
                                       final String urlAvatarExterno,
                                       final boolean avatarPreferido) {
        ProvedorVinculoSocial provedor = validarProvedorNativo(aliasProvedor);
        String tokenExternoNormalizado = Objects.requireNonNull(tokenExterno, "tokenExterno é obrigatório").trim();
        if (tokenExternoNormalizado.isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "Token social externo é obrigatório.");
        }

        Jwt jwtLocal = Objects.requireNonNull(jwt, "jwt é obrigatório");
        IdentidadeFederadaKeycloak identidadeFederada = resolverIdentidadeFederadaNativa(
                provedor,
                tokenExternoNormalizado,
                nomeExibicaoExterno,
                urlAvatarExterno);
        validarConflitoVinculoSocial(jwtLocal.getSubject(), identidadeFederada);

        clienteAdministracaoCadastroKeycloak.vincularIdentidadeFederada(
                jwtLocal.getSubject(),
                identidadeFederada);

        OffsetDateTime instanteSincronizacao = OffsetDateTime.now();
        List<IdentidadeFederadaKeycloak> identidadesFederadas = clienteAdministracaoVinculosSociaisKeycloak
                .listarIdentidadesFederadas(jwtLocal.getSubject());
        identidadesFederadas = enriquecerIdentidadesFederadas(
                identidadesFederadas,
                provedor,
                identidadeFederada.nomeExibicaoExterno(),
                identidadeFederada.urlAvatarExterno());
        sincronizarModeloCanonico(jwtLocal, instanteSincronizacao, identidadesFederadas, aplicacaoId);
        if (avatarPreferido && normalizarTexto(identidadeFederada.urlAvatarExterno()) != null) {
            resolverProjetoOpcional(aplicacaoId).ifPresent(projeto -> avatarSocialProjetoJdbc.definirAvatarSocial(
                    jwtLocal.getSubject(),
                    projeto.clienteEcossistemaId(),
                    provedor,
                    instanteSincronizacao));
        }
        auditoriaService.registrarEvento(
                "VINCULO_SOCIAL_VINCULADO",
                jwtLocal.getSubject(),
                "Provedor=" + provedor.getAliasApi());
        return montarResposta(resolverProjetoOpcional(aplicacaoId), jwtLocal.getSubject());
    }

    @Transactional
    /**
     * Sincroniza um provedor social no contexto padrão do usuário.
     *
     * @param jwt token autenticado do proprietário do vínculo.
     * @param aliasProvedor alias do provedor a sincronizar.
     * @return visão pura atualizada dos vínculos.
     */
    public VinculosSociaisResultado sincronizar(final Jwt jwt, final String aliasProvedor) {
        return sincronizar(jwt, aliasProvedor, null);
    }

    @Transactional
    /**
     * Sincroniza um provedor social no projeto indicado.
     *
     * @param jwt token autenticado do proprietário do vínculo.
     * @param aliasProvedor alias do provedor a sincronizar.
     * @param aplicacaoId identificador opcional da aplicação ou projeto.
     * @return visão pura atualizada dos vínculos.
     */
    public VinculosSociaisResultado sincronizar(final Jwt jwt,
                                          final String aliasProvedor,
                                          final String aplicacaoId) {
        ProvedorVinculoSocial provedor = validarProvedor(aliasProvedor);
        Jwt jwtLocal = Objects.requireNonNull(jwt, "jwt é obrigatório");
        OffsetDateTime instanteSincronizacao = OffsetDateTime.now();
        List<IdentidadeFederadaKeycloak> identidadesFederadas = clienteAdministracaoVinculosSociaisKeycloak
                .listarIdentidadesFederadas(jwtLocal.getSubject());
        sincronizarModeloCanonico(jwtLocal, instanteSincronizacao, identidadesFederadas, aplicacaoId);
        auditoriaService.registrarEvento(
                "VINCULO_SOCIAL_SINCRONIZADO",
                jwtLocal.getSubject(),
                "Provedor=" + provedor.getAliasApi() + ", vinculado=" + estaVinculado(identidadesFederadas, provedor));
        return montarResposta(resolverProjetoOpcional(aplicacaoId), jwtLocal.getSubject());
    }

    @Transactional
    /**
     * Remove um vínculo social usando o contexto padrão do usuário.
     *
     * @param jwt token autenticado do proprietário do vínculo.
     * @param aliasProvedor alias do provedor a remover.
     * @param senhaConfirmacao senha usada se a reautenticação for necessária.
     * @return visão pura atualizada dos vínculos.
     */
    public VinculosSociaisResultado remover(final Jwt jwt, final String aliasProvedor, final String senhaConfirmacao) {
        return remover(jwt, aliasProvedor, senhaConfirmacao, null);
    }

    @Transactional
    /**
     * Remove um vínculo social considerando a aplicação ou projeto indicado.
     *
     * @param jwt token autenticado do proprietário do vínculo.
     * @param aliasProvedor alias do provedor a remover.
     * @param senhaConfirmacao senha usada se a reautenticação for necessária.
     * @param aplicacaoId identificador opcional da aplicação ou projeto.
     * @return visão pura atualizada dos vínculos.
     */
    public VinculosSociaisResultado remover(final Jwt jwt,
                                      final String aliasProvedor,
                                      final String senhaConfirmacao,
                                      final String aplicacaoId) {
        ProvedorVinculoSocial provedor = validarProvedor(aliasProvedor);
        Jwt jwtLocal = Objects.requireNonNull(jwt, "jwt é obrigatório");
        if (exigeReautenticacaoPorSenhaNaRemocao(jwtLocal, provedor)) {
            confirmarReautenticacaoPorSenha(jwtLocal, provedor, senhaConfirmacao);
        }
        OffsetDateTime instanteSincronizacao = OffsetDateTime.now();
        clienteAdministracaoVinculosSociaisKeycloak.removerIdentidadeFederada(jwtLocal.getSubject(), provedor);
        List<IdentidadeFederadaKeycloak> identidadesFederadas = clienteAdministracaoVinculosSociaisKeycloak
                .listarIdentidadesFederadas(jwtLocal.getSubject());
        sincronizarModeloCanonico(jwtLocal, instanteSincronizacao, identidadesFederadas, aplicacaoId);
        auditoriaService.registrarEvento("VINCULO_SOCIAL_REMOVIDO", jwtLocal.getSubject(),
                "Provedor=" + provedor.getAliasApi());
        return montarResposta(resolverProjetoOpcional(aplicacaoId), jwtLocal.getSubject());
    }

    @Transactional
    /**
     * Atualiza a origem preferida do avatar para o projeto indicado.
     *
     * @param jwt token autenticado que identifica o proprietário do avatar.
     * @param requisicao comando puro com projeto, origem e dados do avatar.
     * @return visão atualizada dos vínculos e da preferência de avatar.
     */
    public VinculosSociaisResultado atualizarAvatarPreferido(final Jwt jwt,
                                                       final AtualizarAvatarPreferidoComando requisicao) {
        Objects.requireNonNull(jwt, "jwt é obrigatório");
        Objects.requireNonNull(requisicao, "requisicao é obrigatória");
        ProjetoFluxoPublicoResolvido projeto = resolvedorProjetoFluxoPublico.resolverAtivo(requisicao.aplicacaoId());
        OffsetDateTime agora = OffsetDateTime.now();
        String origem = Objects.requireNonNull(requisicao.origem(), "origem é obrigatória").trim().toUpperCase(Locale.ROOT);
        switch (origem) {
            case "SOCIAL" -> avatarSocialProjetoJdbc.definirAvatarSocial(
                    jwt.getSubject(),
                    projeto.clienteEcossistemaId(),
                    validarProvedor(requisicao.provedor()),
                    agora
            );
            case "URL_EXTERNA" -> avatarSocialProjetoJdbc.definirAvatarUrl(
                    jwt.getSubject(),
                    projeto.clienteEcossistemaId(),
                    requisicao.url(),
                    agora
            );
            case "NENHUM" -> avatarSocialProjetoJdbc.limparAvatarPreferido(
                    jwt.getSubject(),
                    projeto.clienteEcossistemaId(),
                    agora
            );
            default -> throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Origem de avatar preferido inválida."
            );
        }
        return montarResposta(Optional.of(projeto), jwt.getSubject());
    }

    private boolean exigeReautenticacaoPorSenhaNaRemocao(final Jwt jwt,
                                                         final ProvedorVinculoSocial provedor) {
        List<FormaSocialCanonica> formasSociais = localizadorUsuarioFormaAcesso
                .listarFormasSociaisPorSub(jwt.getSubject());
        boolean provedorVinculado = formasSociais.stream()
                .map(FormaSocialCanonica::provedor)
                .anyMatch(provedor::equals);
        if (!provedorVinculado || formasSociais.size() > 1) {
            return false;
        }
        if (!localizadorUsuarioFormaAcesso.possuiEmailSenhaPorSub(jwt.getSubject())) {
            throw new ApiAutenticadaException(
                    HttpStatus.CONFLICT,
                    "ultima_credencial_social",
                    "A ultima credencial social nao pode ser removida.",
                    Map.of(
                            "provedor", provedor.getAliasApi(),
                            "exigeReautenticacao", true,
                            "possuiCredencialSenha", false
                    )
            );
        }
        return true;
    }

    private void confirmarReautenticacaoPorSenha(final Jwt jwt,
                                                 final ProvedorVinculoSocial provedor,
                                                 final String senhaConfirmacao) {
        if (senhaConfirmacao == null || senhaConfirmacao.isBlank()) {
            throw new ApiAutenticadaException(
                    HttpStatus.BAD_REQUEST,
                    "senha_confirmacao_obrigatoria",
                    "Informe a senha atual para confirmar a desvinculação.",
                    Map.of(
                            "provedor", provedor.getAliasApi(),
                            "exigeReautenticacao", true
                    )
            );
        }
        if (!localizadorUsuarioFormaAcesso.possuiEmailSenhaPorSub(jwt.getSubject())) {
            throw new ApiAutenticadaException(
                    HttpStatus.CONFLICT,
                    "reautenticacao_senha_indisponivel",
                    "Esta conta nao possui autenticacao por senha disponivel para confirmar a operacao.",
                    Map.of(
                            "provedor", provedor.getAliasApi(),
                            "exigeReautenticacao", true
                    )
                );
        }
        String emailPrincipal = localizadorUsuarioFormaAcesso.emailPrincipalPorSub(jwt.getSubject())
                .or(() -> Optional.ofNullable(normalizarTexto(jwt.getClaimAsString("email"))))
                .orElseThrow(() -> new ApiAutenticadaException(
                        HttpStatus.CONFLICT,
                        "reautenticacao_senha_indisponivel",
                        "Esta conta nao possui autenticacao por senha disponivel para confirmar a operacao.",
                        Map.of(
                                "provedor", provedor.getAliasApi(),
                                "exigeReautenticacao", true
                        )
                ));
        try {
            autenticacaoSessaoInternaServico.autenticar(emailPrincipal, senhaConfirmacao);
        } catch (ResponseStatusException exception) {
            if (exception.getStatusCode().value() == HttpStatus.UNAUTHORIZED.value()) {
                throw new ApiAutenticadaException(
                        HttpStatus.UNAUTHORIZED,
                        "senha_confirmacao_invalida",
                        "A senha informada nao confere com a conta atual.",
                        Map.of(
                                "provedor", provedor.getAliasApi(),
                                "exigeReautenticacao", true
                        )
                );
            }
            throw exception;
        }
    }


    private IdentidadeFederadaKeycloak resolverIdentidadeFederadaNativa(final ProvedorVinculoSocial provedor,
                                                                        final String tokenExterno,
                                                                        final String nomeExibicaoExterno,
                                                                        final String urlAvatarExterno) {
        SessaoInternaAutenticada sessaoSocial = autenticacaoSessaoInternaServico.autenticarSocial(
                provedor.getAliasApi(),
                tokenExterno);
        String accessToken = Objects.requireNonNull(sessaoSocial.accessToken(),
                "accessToken da sessão social é obrigatório");
        Jwt jwtSocial;
        try {
            jwtSocial = jwtDecoder.decode(accessToken);
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Não foi possível validar a sessão social retornada pelo servidor de autorização.",
                    exception
            );
        }
        String subjectRemoto = Optional.ofNullable(jwtSocial.getSubject())
                .map(String::trim)
                .filter(valor -> !valor.isEmpty())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "A sessão social retornada pelo servidor de autorização não possui subject."
                ));
        return clienteAdministracaoVinculosSociaisKeycloak.listarIdentidadesFederadas(subjectRemoto).stream()
                .filter(identidadeFederada -> identidadeFederada.provedor() == provedor)
                .findFirst()
                .map(identidadeFederada -> new IdentidadeFederadaKeycloak(
                        identidadeFederada.provedor(),
                        identidadeFederada.identificadorExterno(),
                        identidadeFederada.nomeUsuarioExterno(),
                        normalizarTexto(jwtSocial.getClaimAsString("name"), nomeExibicaoExterno),
                        normalizarTexto(jwtSocial.getClaimAsString("picture"),
                                jwtSocial.getClaimAsString("avatar_url"),
                                jwtSocial.getClaimAsString("avatar"),
                                urlAvatarExterno)
                ))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Não foi possível identificar a conta social retornada pelo servidor de autorização."
                ));
    }

    private void validarConflitoVinculoSocial(final String subAtual,
                                              final IdentidadeFederadaKeycloak identidadeFederada) {
        Optional<String> subConflitante = localizadorUsuarioFormaAcesso.localizarSubPorFormaSocial(
                identidadeFederada.provedor().getAliasFormaAcesso(),
                identidadeFederada.identificadorCanonico()
        );
        if (subConflitante.isPresent() && !Objects.equals(subConflitante.orElseThrow(), subAtual)) {
            throw new ApiAutenticadaException(
                    HttpStatus.CONFLICT,
                    "vinculo_social_pertence_a_outra_conta",
                    "Esta conta social já está vinculada a outro usuário.",
                    Map.of(
                            "provedor", identidadeFederada.provedor().getAliasApi(),
                            "identificadorMascarado", mascararIdentificador(identidadeFederada.identificadorExibicao())
                    )
            );
        }
    }

    /**
     * Monta a visão pura dos vínculos e da preferência de avatar do usuário.
     *
     * @param projeto projeto opcional usado para consultar a preferência de avatar.
     * @param subjectRemoto subject remoto do usuário consultado.
     * @return resultado de aplicação sem DTOs do transporte HTTP.
     */
    private VinculosSociaisResultado montarResposta(final Optional<ProjetoFluxoPublicoResolvido> projeto,
                                              final String subjectRemoto) {
        Map<ProvedorVinculoSocial, FormaSocialCanonica> formasPorProvedor = localizadorUsuarioFormaAcesso
                .listarFormasSociaisPorSub(subjectRemoto)
                .stream()
                .collect(LinkedHashMap::new,
                        (mapa, forma) -> mapa.put(forma.provedor(), forma),
                        Map::putAll);
        PreferenciaAvatarProjeto preferencia = projeto
                .map(item -> avatarSocialProjetoJdbc.buscarPreferencia(subjectRemoto, item.clienteEcossistemaId()))
                .orElseGet(PreferenciaAvatarProjeto::vazia);
        List<VinculoSocialResultado> provedores = Arrays.stream(ProvedorVinculoSocial.values())
                .map(provedor -> {
                    FormaSocialCanonica forma = formasPorProvedor.get(provedor);
                    DiagnosticoAvatarSocial diagnosticoAvatar = diagnosticarAvatarSocial(provedor, forma);
                    return new VinculoSocialResultado(
                            provedor.getAliasApi(),
                            true,
                            forma != null,
                            forma == null ? null : forma.vinculadoEm(),
                            forma == null ? null : mascararIdentificador(forma.identificadorExterno()),
                            forma == null ? null : forma.nomeExibicaoExterno(),
                            forma == null ? null : forma.urlAvatarExterno(),
                            forma == null ? null : forma.avatarExternoAtualizadoEm(),
                            provedor.getAliasFormaAcesso().equalsIgnoreCase(
                                    Objects.requireNonNullElse(preferencia.provedorSocial(), ""))
                                    ,
                            diagnosticoAvatar.status(),
                            diagnosticoAvatar.mensagem()
                    );
                })
                .toList();
        return new VinculosSociaisResultado(provedores, preferencia.origem(), preferencia.url());
    }

    private DiagnosticoAvatarSocial diagnosticarAvatarSocial(final ProvedorVinculoSocial provedor,
                                                             final FormaSocialCanonica forma) {
        if (forma == null) {
            return DiagnosticoAvatarSocial.vazio();
        }
        if (!provedor.suportaAvatarPerfil()) {
            return new DiagnosticoAvatarSocial(
                    "PROVEDOR_SEM_SUPORTE_DE_FOTO",
                    "Esta conta esta vinculada, mas este provedor nao disponibiliza foto para uso no perfil neste aplicativo."
            );
        }
        if (forma.urlAvatarExterno() != null && !forma.urlAvatarExterno().isBlank()) {
            return new DiagnosticoAvatarSocial("FOTO_DISPONIVEL", null);
        }
        if (forma.avatarExternoAtualizadoEm() != null) {
            return new DiagnosticoAvatarSocial(
                    "FOTO_REMOVIDA_APOS_SINCRONIZACAO",
                    "A foto desta rede social nao esta mais disponivel. Por isso ela deixou de poder ser usada como foto de perfil."
            );
        }
        return new DiagnosticoAvatarSocial(
                "FOTO_NAO_DISPONIVEL",
                "Esta conta esta vinculada, mas nao ha foto disponivel para usar no perfil neste momento."
        );
    }

    private ProvedorVinculoSocial validarProvedor(final String aliasProvedor) {
        return resolverProvedor(aliasProvedor)
                .orElseThrow(() -> new ResponseStatusException(
                        BAD_REQUEST,
                        "Provedor social não suportado: " + aliasProvedor));
    }

    private ProvedorVinculoSocial validarProvedorNativo(final String aliasProvedor) {
        ProvedorVinculoSocial provedor = validarProvedor(aliasProvedor);
        if (provedor != ProvedorVinculoSocial.GOOGLE && provedor != ProvedorVinculoSocial.APPLE) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Provedor social não suportado para vinculação nativa."
            );
        }
        return provedor;
    }

    private Optional<ProvedorVinculoSocial> resolverProvedor(final String aliasProvedor) {
        if (aliasProvedor == null || aliasProvedor.isBlank()) {
            return Optional.empty();
        }
        return ProvedorVinculoSocial.fromAlias(aliasProvedor.trim().toLowerCase(Locale.ROOT));
    }

    private boolean estaVinculado(final List<IdentidadeFederadaKeycloak> identidadesFederadas,
                                  final ProvedorVinculoSocial provedor) {
        return identidadesFederadas.stream()
                .map(IdentidadeFederadaKeycloak::provedor)
                .anyMatch(provedor::equals);
    }

    private String mascararIdentificador(final String identificador) {
        if (identificador == null || identificador.isBlank()) {
            return null;
        }
        String valor = identificador.trim();
        int indiceArroba = valor.indexOf('@');
        if (indiceArroba > 0) {
            String inicio = valor.substring(0, 1);
            return inicio + "***" + valor.substring(indiceArroba);
        }
        if (valor.length() == 1) {
            return "*";
        }
        if (valor.length() == 2) {
            return valor.substring(0, 1) + "*";
        }
        return valor.substring(0, 1) + "***" + valor.substring(valor.length() - 1);
    }

    private Optional<ProjetoFluxoPublicoResolvido> resolverProjetoOpcional(final String aplicacaoId) {
        if (aplicacaoId == null || aplicacaoId.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(resolvedorProjetoFluxoPublico.resolverAtivo(aplicacaoId));
    }

    private void sincronizarModeloCanonico(final Jwt jwt,
                                           final OffsetDateTime instanteSincronizacao,
                                           final List<IdentidadeFederadaKeycloak> identidadesFederadas,
                                           final String aplicacaoId) {
        Optional<ProjetoFluxoPublicoResolvido> projeto = resolverProjetoOpcional(aplicacaoId);
        String emailPrincipal = localizadorUsuarioFormaAcesso.emailPrincipalPorSub(jwt.getSubject())
                .or(() -> Optional.ofNullable(normalizarTexto(jwt.getClaimAsString("email"))))
                .orElse(null);
        if (projeto.isPresent()) {
            avatarSocialProjetoJdbc.sincronizar(
                    jwt.getSubject(),
                    emailPrincipal,
                    projeto.orElseThrow().clienteEcossistemaId(),
                    instanteSincronizacao,
                    instanteSincronizacao,
                    identidadesFederadas
            );
            return;
        }
        avatarSocialProjetoJdbc.sincronizarFormasAcessoSociais(
                jwt.getSubject(),
                emailPrincipal,
                instanteSincronizacao,
                instanteSincronizacao,
                identidadesFederadas
        );
    }

    private List<IdentidadeFederadaKeycloak> enriquecerIdentidadesFederadas(
            final List<IdentidadeFederadaKeycloak> identidadesFederadas,
            final ProvedorVinculoSocial provedor,
            final String nomeExibicaoExterno,
            final String urlAvatarExterno) {
        return identidadesFederadas.stream()
                .map(identidade -> identidade.provedor() != provedor
                        ? identidade
                        : new IdentidadeFederadaKeycloak(
                                identidade.provedor(),
                                identidade.identificadorExterno(),
                                identidade.nomeUsuarioExterno(),
                                normalizarTexto(identidade.nomeExibicaoExterno(), nomeExibicaoExterno),
                                normalizarTexto(identidade.urlAvatarExterno(), urlAvatarExterno)
                        ))
                .toList();
    }

    private String normalizarTexto(final String... valores) {
        for (String valor : valores) {
            if (valor != null && !valor.isBlank()) {
                return valor.trim();
            }
        }
        return null;
    }

    private record DiagnosticoAvatarSocial(String status, String mensagem) {
        private static DiagnosticoAvatarSocial vazio() {
            return new DiagnosticoAvatarSocial(null, null);
        }
    }
}
