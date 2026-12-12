package com.eickrono.api.identidade.apresentacao.api;

import com.eickrono.api.identidade.aplicacao.comando.AtualizarAvatarPreferidoComando;
import com.eickrono.api.identidade.aplicacao.resultado.VinculoSocialResultado;
import com.eickrono.api.identidade.aplicacao.resultado.VinculosSociaisResultado;
import com.eickrono.api.identidade.aplicacao.servico.ValidadorCredencialSocialNativa;
import com.eickrono.api.identidade.aplicacao.servico.VinculoSocialService;
import com.eickrono.api.identidade.apresentacao.dto.AtualizarAvatarPreferidoApiRequest;
import com.eickrono.api.identidade.apresentacao.dto.ConfirmacaoSenhaApiRequest;
import com.eickrono.api.identidade.apresentacao.dto.VincularRedeSocialApiRequest;
import com.eickrono.api.identidade.apresentacao.dto.VinculoSocialDto;
import com.eickrono.api.identidade.apresentacao.dto.VinculosSociaisDto;
import jakarta.validation.Valid;
import java.util.Objects;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints para gerenciar vínculos sociais.
 */
@RestController
@RequestMapping({"/identidade/vinculos-sociais", "/api/conta/redes-sociais"})
public class VinculosSociaisController {

    private final VinculoSocialService vinculoSocialService;
    private final ValidadorCredencialSocialNativa validadorCredencialSocialNativa;

    public VinculosSociaisController(final VinculoSocialService vinculoSocialService,
                                     final ValidadorCredencialSocialNativa validadorCredencialSocialNativa) {
        this.vinculoSocialService = Objects.requireNonNull(vinculoSocialService, "vinculoSocialService é obrigatório");
        this.validadorCredencialSocialNativa = Objects.requireNonNull(
                validadorCredencialSocialNativa,
                "validadorCredencialSocialNativa é obrigatório");
    }

    @GetMapping
    public ResponseEntity<VinculosSociaisDto> listar(@AuthenticationPrincipal final Jwt jwt,
                                                     @RequestParam(value = "aplicacaoId", required = false)
                                                     final String aplicacaoId) {
        return ResponseEntity.ok(mapearVinculos(vinculoSocialService.listar(
                Objects.requireNonNull(jwt, "jwt é obrigatório"),
                aplicacaoId)));
    }

    @PostMapping("/{provedor}")
    public ResponseEntity<VinculosSociaisDto> vincular(@PathVariable("provedor") final String provedor,
                                                       @Valid @RequestBody final VincularRedeSocialApiRequest requisicao,
                                                       @AuthenticationPrincipal final Jwt jwt) {
        Jwt jwtLocal = Objects.requireNonNull(jwt, "jwt é obrigatório");
        VincularRedeSocialApiRequest requisicaoLocal = Objects.requireNonNull(requisicao, "requisicao é obrigatória");
        validadorCredencialSocialNativa.validar(
                provedor,
                requisicaoLocal.tokenExterno(),
                requisicaoLocal.nonceEsperado());
        return ResponseEntity.ok(mapearVinculos(vinculoSocialService.vincular(
                jwtLocal,
                provedor,
                requisicaoLocal.tokenExterno(),
                requisicaoLocal.aplicacaoId(),
                requisicaoLocal.nomeExibicaoExterno(),
                requisicaoLocal.urlAvatarExterno(),
                Boolean.TRUE.equals(requisicaoLocal.avatarPreferido()))));
    }

    @PostMapping("/{provedor}/sincronizacao")
    public ResponseEntity<VinculosSociaisDto> sincronizar(@PathVariable("provedor") final String provedor,
                                                          @RequestParam(value = "aplicacaoId", required = false)
                                                          final String aplicacaoId,
                                                          @AuthenticationPrincipal final Jwt jwt) {
        return ResponseEntity.ok(mapearVinculos(vinculoSocialService.sincronizar(
                Objects.requireNonNull(jwt, "jwt é obrigatório"),
                provedor,
                aplicacaoId)));
    }

    @DeleteMapping("/{provedor}")
    public ResponseEntity<VinculosSociaisDto> remover(@PathVariable("provedor") final String provedor,
                                                      @RequestParam(value = "aplicacaoId", required = false)
                                                      final String aplicacaoId,
                                                      @RequestBody final ConfirmacaoSenhaApiRequest requisicao,
                                                      @AuthenticationPrincipal final Jwt jwt) {
        return ResponseEntity.ok(mapearVinculos(vinculoSocialService.remover(
                Objects.requireNonNull(jwt, "jwt é obrigatório"),
                provedor,
                Objects.requireNonNull(requisicao, "requisicao é obrigatória").senhaObrigatoria(),
                aplicacaoId)));
    }

    @PutMapping("/avatar-preferido")
    public ResponseEntity<VinculosSociaisDto> atualizarAvatarPreferido(
            @Valid @RequestBody final AtualizarAvatarPreferidoApiRequest requisicao,
            @AuthenticationPrincipal final Jwt jwt) {
        AtualizarAvatarPreferidoApiRequest requisicaoLocal = Objects.requireNonNull(requisicao, "requisicao é obrigatória");
        return ResponseEntity.ok(mapearVinculos(vinculoSocialService.atualizarAvatarPreferido(
                Objects.requireNonNull(jwt, "jwt é obrigatório"),
                new AtualizarAvatarPreferidoComando(
                        requisicaoLocal.aplicacaoId(),
                        requisicaoLocal.origem(),
                        requisicaoLocal.provedor(),
                        requisicaoLocal.url()))));
    }

    /**
     * Converte a visão pura de vínculos sociais para o contrato HTTP público.
     *
     * @param resultado dados produzidos pela aplicação.
     * @return DTO serializável preservando o contrato existente da API.
     */
    private VinculosSociaisDto mapearVinculos(VinculosSociaisResultado resultado) {
        return new VinculosSociaisDto(
                resultado.provedores().stream().map(this::mapearVinculo).toList(),
                resultado.avatarPreferidoOrigem(),
                resultado.avatarPreferidoUrl());
    }

    /**
     * Converte o estado puro de um provedor social para seu DTO HTTP.
     *
     * @param resultado estado de aplicação do provedor.
     * @return representação serializável do provedor para a API.
     */
    private VinculoSocialDto mapearVinculo(VinculoSocialResultado resultado) {
        return new VinculoSocialDto(
                resultado.provedor(),
                resultado.suportado(),
                resultado.vinculado(),
                resultado.vinculadoEm(),
                resultado.identificadorMascarado(),
                resultado.nomeExibicaoExterno(),
                resultado.urlAvatarExterno(),
                resultado.avatarExternoAtualizadoEm(),
                resultado.avatarPrincipalNoProjeto(),
                resultado.statusAvatarSocial(),
                resultado.mensagemAvatarSocial());
    }

}
