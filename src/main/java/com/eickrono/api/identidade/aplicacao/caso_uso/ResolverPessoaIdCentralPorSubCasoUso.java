package com.eickrono.api.identidade.aplicacao.caso_uso;

import com.eickrono.api.identidade.aplicacao.porta.entrada.ResolverPessoaIdCentralPorSubPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.ConsultarPessoaIdCentralPorSubPortaSaida;
import java.util.Objects;
import java.util.Optional;

/**
 * Resolve o vínculo mínimo entre um sujeito OIDC e a pessoa canônica.
 */
public final class ResolverPessoaIdCentralPorSubCasoUso
        implements ResolverPessoaIdCentralPorSubPortaEntrada {

    /** Consulta persistente da referência canônica por sujeito OIDC. */
    private final ConsultarPessoaIdCentralPorSubPortaSaida consulta;

    /**
     * Cria o caso de uso com a consulta canônica de identidade.
     *
     * @param consultaDePessoa porta que localiza a pessoa sem consultar PII.
     */
    public ResolverPessoaIdCentralPorSubCasoUso(
            final ConsultarPessoaIdCentralPorSubPortaSaida consultaDePessoa) {
        this.consulta = Objects.requireNonNull(
                consultaDePessoa, "consultaDePessoa é obrigatória");
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Long> resolver(final String sub) {
        if (sub == null || sub.isBlank()) {
            return Optional.empty();
        }
        return consulta.consultar(sub.trim());
    }
}
