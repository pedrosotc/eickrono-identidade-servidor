package com.eickrono.api.identidade.infraestrutura.atestacao;

/** Identificadores iOS usados na correlação dos sinais de segurança do app. */
public record AppleAppAttestProperties(String teamIdentifier, String bundleIdentifier) {
}
