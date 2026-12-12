package com.eickrono.api.identidade.aplicacao.caso_uso;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.modelo.PerfilSistemaProjetoPorEmailResolvido;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorPerfilSistemaProjetoPorEmailPortaSaida;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * Verifica o encaminhamento da consulta de perfil para a porta de saída.
 */
class LocalizarPerfilSistemaProjetoPorEmailCasoUsoTest {

    /**
     * Garante que o caso de uso mantém os argumentos e o resultado da consulta persistida.
     */
    @Test
    void deveDelegarConsultaDoPerfilParaPortaDeSaida() {
        LocalizadorPerfilSistemaProjetoPorEmailPortaSaida portaSaida = mock(
                LocalizadorPerfilSistemaProjetoPorEmailPortaSaida.class);
        PerfilSistemaProjetoPorEmailResolvido perfil = new PerfilSistemaProjetoPorEmailResolvido(
                UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
                "ana@eickrono.com",
                "ana.souza"
        );
        when(portaSaida.localizar(7L, "ana@eickrono.com")).thenReturn(Optional.of(perfil));
        LocalizarPerfilSistemaProjetoPorEmailCasoUso casoUso =
                new LocalizarPerfilSistemaProjetoPorEmailCasoUso(portaSaida);

        Optional<PerfilSistemaProjetoPorEmailResolvido> resultado = casoUso.localizar(7L, "ana@eickrono.com");

        assertThat(resultado).contains(perfil);
        verify(portaSaida).localizar(7L, "ana@eickrono.com");
    }
}
