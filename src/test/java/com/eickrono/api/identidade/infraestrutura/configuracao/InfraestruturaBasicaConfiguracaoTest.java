package com.eickrono.api.identidade.infraestrutura.configuracao;

import static org.assertj.core.api.Assertions.assertThat;

import com.eickrono.api.identidade.aplicacao.modelo.PoliticaRegistroDispositivo;
import com.eickrono.api.identidade.aplicacao.modelo.PoliticaOperacaoOfflineDispositivo;
import org.junit.jupiter.api.Test;

/**
 * Verifica a composição entre propriedades externas e políticas puras de
 * aplicação.
 */
class InfraestruturaBasicaConfiguracaoTest {

    /**
     * Garante que todos os valores relevantes de configuração sejam traduzidos
     * sem expor {@link DispositivoProperties} à camada de aplicação.
     */
    @Test
    void deveConverterPropriedadesEmPoliticaDeRegistroDispositivo() {
        DispositivoProperties propriedades = new DispositivoProperties();
        propriedades.getCodigo().setSegredoHmac("segredo-teste");
        propriedades.getCodigo().setTamanho(8);
        propriedades.getCodigo().setTentativasMaximas(4);
        propriedades.getCodigo().setReenviosMaximos(2);
        propriedades.getCodigo().setExpiracaoHoras(12);
        propriedades.getOnboarding().setSmsHabilitado(true);

        PoliticaRegistroDispositivo politica = new InfraestruturaBasicaConfiguracao()
                .politicaRegistroDispositivo(propriedades);

        assertThat(politica).isEqualTo(new PoliticaRegistroDispositivo(
                "segredo-teste", 8, 4, 2, 12, true));
    }

    /**
     * Garante que a política offline pura reflita todos os bloqueios definidos
     * nas propriedades externas.
     */
    @Test
    void deveConverterPropriedadesEmPoliticaDeOperacaoOffline() {
        DispositivoProperties propriedades = new DispositivoProperties();
        propriedades.getOffline().setPermitido(false);
        propriedades.getOffline().setTempoMaximoMinutos(90);
        propriedades.getOffline().setExigeReconciliacao(false);
        propriedades.getOffline().setBloquearQuandoTokenRevogado(false);
        propriedades.getOffline().setBloquearQuandoTokenExpirado(true);
        propriedades.getOffline().setBloquearQuandoDispositivoSemConfianca(false);

        assertThat(new InfraestruturaBasicaConfiguracao()
                .politicaOperacaoOfflineDispositivo(propriedades))
                .isEqualTo(new PoliticaOperacaoOfflineDispositivo(
                        false, 90, false, false, true, false));
    }
}
