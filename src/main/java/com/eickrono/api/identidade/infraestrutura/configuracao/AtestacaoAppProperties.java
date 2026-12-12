package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.modelo.PoliticaAtestacaoAplicativo;
import com.eickrono.api.identidade.infraestrutura.atestacao.AppleAppAttestProperties;
import com.eickrono.api.identidade.infraestrutura.atestacao.GooglePlayIntegrityProperties;
import java.util.Objects;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Identificadores de app usados pela política local de correlação de segurança. */
@ConfigurationProperties(prefix = "identidade.atestacao.app")
public record AtestacaoAppProperties(
        GooglePlayIntegrityProperties google,
        AppleAppAttestProperties apple
) implements PoliticaAtestacaoAplicativo {

    public AtestacaoAppProperties {
        google = Objects.requireNonNullElseGet(google, () -> new GooglePlayIntegrityProperties(null));
        apple = Objects.requireNonNullElseGet(apple, () -> new AppleAppAttestProperties(null, null));
    }

    /** Package name Android usado para pontuar divergência com a declaração do app. */
    @Override
    public String packageNameAndroidEsperado() {
        return google.packageName();
    }

    /** Bundle identifier iOS usado para pontuar divergência com a declaração do app. */
    @Override
    public String bundleIdentifierIosEsperado() {
        return apple.bundleIdentifier();
    }

    /** Team identifier iOS usado para pontuar divergência com a declaração do app. */
    @Override
    public String teamIdentifierIosEsperado() {
        return apple.teamIdentifier();
    }
}
