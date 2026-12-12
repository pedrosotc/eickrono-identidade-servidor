package com.eickrono.api.identidade.aplicacao.caso_uso;

import com.eickrono.api.identidade.aplicacao.modelo.FormaSocialCanonica;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ConsultarFormasAcessoUsuarioPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorUsuarioFormaAcessoPortaSaida;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Encapsula as consultas de formas de acesso sem expor JDBC aos adaptadores de entrada.
 */
public final class ConsultarFormasAcessoUsuarioCasoUso
        implements ConsultarFormasAcessoUsuarioPortaEntrada {

    private final LocalizadorUsuarioFormaAcessoPortaSaida localizadorUsuarioFormaAcesso;

    /**
     * @param localizadorUsuarioFormaAcesso porta que consulta o modelo canônico.
     */
    public ConsultarFormasAcessoUsuarioCasoUso(
            final LocalizadorUsuarioFormaAcessoPortaSaida localizadorUsuarioFormaAcesso) {
        this.localizadorUsuarioFormaAcesso = Objects.requireNonNull(
                localizadorUsuarioFormaAcesso,
                "localizadorUsuarioFormaAcesso é obrigatório");
    }

    /** {@inheritDoc} */
    @Override
    public Optional<String> localizarSubPorFormaSocial(
            final String provedor, final String identificadorExterno) {
        return localizadorUsuarioFormaAcesso.localizarSubPorFormaSocial(provedor, identificadorExterno);
    }

    /** {@inheritDoc} */
    @Override
    public List<FormaSocialCanonica> listarFormasSociaisPorSub(final String subRemoto) {
        return localizadorUsuarioFormaAcesso.listarFormasSociaisPorSub(subRemoto);
    }

    /** {@inheritDoc} */
    @Override
    public boolean possuiEmailSenhaPorSub(final String subRemoto) {
        return localizadorUsuarioFormaAcesso.possuiEmailSenhaPorSub(subRemoto);
    }

    /** {@inheritDoc} */
    @Override
    public Optional<String> emailPrincipalPorSub(final String subRemoto) {
        return localizadorUsuarioFormaAcesso.emailPrincipalPorSub(subRemoto);
    }

    /** {@inheritDoc} */
    @Override
    public boolean emailPrincipalVerificadoPorSub(final String subRemoto) {
        return localizadorUsuarioFormaAcesso.emailPrincipalVerificadoPorSub(subRemoto);
    }

    /** {@inheritDoc} */
    @Override
    public boolean emailPrincipalVerificadoPorEmail(final String email) {
        return localizadorUsuarioFormaAcesso.emailPrincipalVerificadoPorEmail(email);
    }
}
