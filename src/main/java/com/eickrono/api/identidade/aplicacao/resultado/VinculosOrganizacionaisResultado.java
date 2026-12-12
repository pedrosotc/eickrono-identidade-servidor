package com.eickrono.api.identidade.aplicacao.resultado;

import java.util.List;

/**
 * Agrupa os vínculos organizacionais consultados para um usuário autenticado.
 *
 * @param vinculos itens de vínculo disponíveis para o adaptador de entrada.
 */
public record VinculosOrganizacionaisResultado(List<VinculoOrganizacionalResultado> vinculos) {

    /**
     * Cria o resultado com coleção imutável e não nula.
     *
     * @param vinculos vínculos obtidos pela aplicação.
     */
    public VinculosOrganizacionaisResultado {
        vinculos = vinculos == null ? List.of() : List.copyOf(vinculos);
    }

    /**
     * Retorna cópia imutável da lista de vínculos.
     *
     * @return vínculos do usuário autenticado.
     */
    @Override
    public List<VinculoOrganizacionalResultado> vinculos() {
        return List.copyOf(vinculos);
    }
}
