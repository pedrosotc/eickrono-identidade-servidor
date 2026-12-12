package com.eickrono.api.identidade.aplicacao.modelo;

import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import java.time.OffsetDateTime;

/**
 * Representa uma forma social de acesso já normalizada no modelo canônico.
 *
 * @param provedor provedor social vinculado à conta.
 * @param identificadorExterno identificador do usuário no provedor.
 * @param nomeExibicaoExterno nome exibido pelo provedor, quando informado.
 * @param urlAvatarExterno URL de avatar oferecida pelo provedor, quando houver.
 * @param vinculadoEm instante do vínculo da forma de acesso.
 * @param avatarExternoAtualizadoEm instante conhecido da atualização do avatar externo.
 */
public record FormaSocialCanonica(
        ProvedorVinculoSocial provedor,
        String identificadorExterno,
        String nomeExibicaoExterno,
        String urlAvatarExterno,
        OffsetDateTime vinculadoEm,
        OffsetDateTime avatarExternoAtualizadoEm) {
}
