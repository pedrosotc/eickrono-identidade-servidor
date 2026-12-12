package com.eickrono.api.identidade.aplicacao.modelo;

import java.time.OffsetDateTime;
import java.util.Set;

/**
 * Representa os dados de perfil obtidos pelo caso de uso, sem vínculo com o
 * protocolo HTTP.
 *
 * @param sub identificador remoto e estável do usuário.
 * @param email endereço principal normalizado, quando existir.
 * @param nome nome completo cadastrado, quando existir.
 * @param perfis perfis funcionais associados ao usuário.
 * @param papeis papéis de autorização associados ao usuário.
 * @param atualizadoEm instante da última atualização do perfil.
 */
public record PerfilIdentidadeResultado(
        String sub,
        String email,
        String nome,
        Set<String> perfis,
        Set<String> papeis,
        OffsetDateTime atualizadoEm) {

    /**
     * Protege as coleções contra alterações externas.
     */
    public PerfilIdentidadeResultado {
        perfis = perfis == null ? Set.of() : Set.copyOf(perfis);
        papeis = papeis == null ? Set.of() : Set.copyOf(papeis);
    }
}
