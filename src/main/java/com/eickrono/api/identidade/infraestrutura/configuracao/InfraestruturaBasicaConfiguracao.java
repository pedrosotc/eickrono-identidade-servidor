package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.modelo.PoliticaRegistroDispositivo;
import com.eickrono.api.identidade.aplicacao.modelo.PoliticaOperacaoOfflineDispositivo;
import java.time.Clock;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Configura beans fundamentais compartilhados pelo domínio.
 */
@Configuration
@EnableConfigurationProperties({DispositivoProperties.class, CadastroEmailProperties.class,
        PerfilDominioBackchannelProperties.class, SegurancaAplicativoProperties.class,
        AvatarStorageProperties.class, AvatarRemocaoProperties.class})
@EnableScheduling
public class InfraestruturaBasicaConfiguracao {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    /**
     * Traduz a configuração externa de dispositivo para a política pura usada
     * pelo caso de uso de registro.
     *
     * @param propriedades valores configurados no ambiente Spring.
     * @return política imutável consumida pela camada de aplicação.
     */
    @Bean
    public PoliticaRegistroDispositivo politicaRegistroDispositivo(
            DispositivoProperties propriedades) {
        DispositivoProperties.Codigo codigo = propriedades.getCodigo();
        return new PoliticaRegistroDispositivo(
                codigo.getSegredoHmac(),
                codigo.getTamanho(),
                codigo.getTentativasMaximas(),
                codigo.getReenviosMaximos(),
                codigo.getExpiracaoHoras(),
                propriedades.getOnboarding().isSmsHabilitado());
    }

    /**
     * Traduz a configuração externa de modo offline para uma política pura da
     * aplicação.
     *
     * @param propriedades valores configurados no ambiente Spring.
     * @return política imutável usada na publicação e reconciliação offline.
     */
    @Bean
    public PoliticaOperacaoOfflineDispositivo politicaOperacaoOfflineDispositivo(
            DispositivoProperties propriedades) {
        DispositivoProperties.Offline offline = propriedades.getOffline();
        return new PoliticaOperacaoOfflineDispositivo(
                offline.isPermitido(),
                offline.getTempoMaximoMinutos(),
                offline.isExigeReconciliacao(),
                offline.isBloquearQuandoTokenRevogado(),
                offline.isBloquearQuandoTokenExpirado(),
                offline.isBloquearQuandoDispositivoSemConfianca());
    }
}
