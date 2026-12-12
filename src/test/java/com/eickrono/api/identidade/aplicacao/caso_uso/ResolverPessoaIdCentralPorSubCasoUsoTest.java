package com.eickrono.api.identidade.aplicacao.caso_uso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

/** Verifica a normalização mínima do sujeito usada para localizar a pessoa canônica. */
class ResolverPessoaIdCentralPorSubCasoUsoTest {

    /** Confirma que o caso de uso remove espaços externos antes de consultar a porta. */
    @Test
    void deveNormalizarSubAntesDaConsulta() {
        AtomicReference<String> subConsultado = new AtomicReference<>();
        ResolverPessoaIdCentralPorSubCasoUso casoUso = new ResolverPessoaIdCentralPorSubCasoUso(sub -> {
            subConsultado.set(sub);
            return Optional.of(42L);
        });

        assertEquals(Optional.of(42L), casoUso.resolver("  sub-validado  "));
        assertEquals("sub-validado", subConsultado.get());
    }

    /** Confirma que um sujeito vazio não consulta a persistência. */
    @Test
    void deveIgnorarSubVazio() {
        AtomicReference<String> subConsultado = new AtomicReference<>();
        ResolverPessoaIdCentralPorSubCasoUso casoUso = new ResolverPessoaIdCentralPorSubCasoUso(sub -> {
            subConsultado.set(sub);
            return Optional.empty();
        });

        assertTrue(casoUso.resolver("  ").isEmpty());
        assertNull(subConsultado.get());
    }
}
