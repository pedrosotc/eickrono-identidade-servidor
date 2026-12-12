package com.eickrono.api.identidade.infraestrutura.configuracao;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Component
public final class ValidadorChamadaInterna {

    private static final Logger LOGGER = LoggerFactory.getLogger(ValidadorChamadaInterna.class);

    private final String segredoInternoEsperado;

    public ValidadorChamadaInterna(final IntegracaoInternaProperties properties) {
        IntegracaoInternaProperties configuracao = Objects.requireNonNull(properties, "properties é obrigatório");
        String segredo = configuracao.getSegredo();
        if (!StringUtils.hasText(segredo)) {
            throw new IllegalStateException("integracao.interna.segredo é obrigatório.");
        }
        this.segredoInternoEsperado = segredo;
    }

    public void validar(final String segredoInformado,
                        final Jwt jwt,
                        final String componente,
                        final String clientePermitido) {
        validarSegredo(segredoInformado, componente);
        validarCliente(jwt, componente, Objects.requireNonNull(clientePermitido, "clientePermitido é obrigatório"));
    }

    private void validarSegredo(final String segredoInformado, final String componente) {
        if (segredoInformado == null || !MessageDigest.isEqual(
                segredoInternoEsperado.getBytes(StandardCharsets.UTF_8),
                segredoInformado.getBytes(StandardCharsets.UTF_8))) {
            LOGGER.warn("Segredo interno invalido em {}.", componente);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Segredo interno invalido");
        }
    }

    private void validarCliente(final Jwt jwt, final String componente, final String clientePermitido) {
        if (jwt == null) {
            LOGGER.warn("JWT interno ausente em {}.", componente);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "JWT interno obrigatorio");
        }
        String clienteChamador = extrairClienteChamador(jwt);
        if (!clientePermitido.equals(clienteChamador)) {
            LOGGER.warn("Cliente interno nao autorizado em {}.", componente);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cliente interno nao autorizado");
        }
    }

    private static String extrairClienteChamador(final Jwt jwt) {
        String azp = jwt.getClaimAsString("azp");
        if (StringUtils.hasText(azp)) {
            return azp;
        }
        String clientId = jwt.getClaimAsString("client_id");
        if (StringUtils.hasText(clientId)) {
            return clientId;
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "JWT interno sem identificacao do cliente chamador");
    }
}
