package com.eickrono.api.identidade.infraestrutura.configuracao;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

class AtestacaoAppPropertiesTest {

    @Test
    void deveLigarIdentificadoresAninhadosEmPropriedadesImutaveis() {
        new ApplicationContextRunner()
                .withUserConfiguration(Config.class)
                .withPropertyValues(
                        "identidade.atestacao.app.google.package-name=com.eickrono.thimisu",
                        "identidade.atestacao.app.apple.team-identifier=TEAM12345",
                        "identidade.atestacao.app.apple.bundle-identifier=com.eickrono.thimisu"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    AtestacaoAppProperties properties = context.getBean(AtestacaoAppProperties.class);
                    assertThat(properties.packageNameAndroidEsperado()).isEqualTo("com.eickrono.thimisu");
                    assertThat(properties.teamIdentifierIosEsperado()).isEqualTo("TEAM12345");
                    assertThat(properties.bundleIdentifierIosEsperado()).isEqualTo("com.eickrono.thimisu");
                });
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(AtestacaoAppProperties.class)
    static class Config {
    }
}
