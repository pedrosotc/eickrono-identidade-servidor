package com.eickrono.api.identidade.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.modelo.ContextoFluxoPublicoHistorico;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorHistoricoContextoFluxoPublicoPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.ContextoSolicitacaoFluxoPublico;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ResolvedorContextoFluxoPublicoTest {

    private LocalizadorHistoricoContextoFluxoPublicoPortaSaida localizadorHistorico;
    private ResolvedorContextoFluxoPublico resolvedor;

    @BeforeEach
    public void setUp() {
        localizadorHistorico = mock(LocalizadorHistoricoContextoFluxoPublicoPortaSaida.class);
        resolvedor = new ResolvedorContextoFluxoPublico(localizadorHistorico);
    }

    @Test
    void deveResolverContextoPeloHistoricoCanonico() {
        when(localizadorHistorico.buscarPorEmail("usuario@exemplo.com"))
                .thenReturn(List.of(new ContextoFluxoPublicoHistorico(
                        OffsetDateTime.parse("2026-05-29T12:00:00Z"),
                        new ContextoSolicitacaoFluxoPublico(
                                "pt-BR",
                                "America/Sao_Paulo",
                                "app",
                                "Thimisu",
                                "mobile",
                                "Eickrono",
                                "stg"))));

        ContextoSolicitacaoFluxoPublico contexto = resolvedor.resolver(
                " USUARIO@EXEMPLO.COM ",
                new ContextoSolicitacaoFluxoPublico(null, null, null, null, null, null, null)
        );

        assertThat(contexto.locale()).isEqualTo("pt-BR");
        assertThat(contexto.timeZone()).isEqualTo("America/Sao_Paulo");
        assertThat(contexto.tipoProdutoExibicao()).isEqualTo("app");
        assertThat(contexto.produtoExibicao()).isEqualTo("Thimisu");
        assertThat(contexto.canalExibicao()).isEqualTo("mobile");
        assertThat(contexto.empresaExibicao()).isEqualTo("Eickrono");
        assertThat(contexto.ambienteExibicao()).isEqualTo("stg");

        verify(localizadorHistorico).buscarPorEmail("usuario@exemplo.com");
    }

    @Test
    void devePreservarContextoAtualQuandoEmailForInvalido() {
        ContextoSolicitacaoFluxoPublico contextoAtual = new ContextoSolicitacaoFluxoPublico(
                "pt-BR",
                null,
                null,
                "Thimisu",
                null,
                null,
                null
        );

        ContextoSolicitacaoFluxoPublico contexto = resolvedor.resolver("   ", contextoAtual);

        assertThat(contexto.locale()).isEqualTo("pt-BR");
        assertThat(contexto.produtoExibicao()).isEqualTo("Thimisu");
    }
}
