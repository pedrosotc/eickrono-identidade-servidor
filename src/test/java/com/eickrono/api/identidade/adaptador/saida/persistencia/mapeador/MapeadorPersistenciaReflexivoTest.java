package com.eickrono.api.identidade.adaptador.saida.persistencia.mapeador;

import static org.assertj.core.api.Assertions.assertThat;

import com.eickrono.api.identidade.adaptador.saida.persistencia.entidade.ConviteOrganizacionalPersistenciaEntidade;
import com.eickrono.api.identidade.adaptador.saida.persistencia.entidade.VinculoOrganizacionalPersistenciaEntidade;
import com.eickrono.api.identidade.dominio.modelo.ConviteOrganizacional;
import com.eickrono.api.identidade.dominio.modelo.VinculoOrganizacional;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Verifica que a conversão de persistência preserva identificadores e datas de atualização. */
class MapeadorPersistenciaReflexivoTest {

    /** Preserva os metadados do convite na ida e volta entre domínio e entidade JPA. */
    @Test
    void preservaMetadadosDoConvite() {
        final OffsetDateTime atualizadoEm = OffsetDateTime.parse("2026-11-13T10:00:00Z");
        final ConviteOrganizacional original = new ConviteOrganizacional(
                "CONVITE-TESTE", "org-1", "Organização teste", "teste@example.com", "Teste",
                false, atualizadoEm.plusDays(1));
        ReflectionTestUtils.setField(original, "id", 41L);
        ReflectionTestUtils.setField(original, "atualizadoEm", atualizadoEm);
        final MapeadorPersistenciaReflexivo mapeador = new MapeadorPersistenciaReflexivo();

        final ConviteOrganizacionalPersistenciaEntidade entidade = mapeador.converter(
                original, ConviteOrganizacionalPersistenciaEntidade.class);
        final ConviteOrganizacional restaurado = mapeador.converter(entidade, ConviteOrganizacional.class);

        assertThat(restaurado.getId()).isEqualTo(41L);
        assertThat(restaurado.getAtualizadoEm()).isEqualTo(atualizadoEm);
        assertThat(restaurado).usingRecursiveComparison()
                .withComparatorForType(Comparator.comparing(OffsetDateTime::toInstant), OffsetDateTime.class)
                .isEqualTo(original);
    }

    /** Preserva os metadados do vínculo na ida e volta entre domínio e entidade JPA. */
    @Test
    void preservaMetadadosDoVinculo() {
        final OffsetDateTime criadoEm = OffsetDateTime.parse("2026-11-12T10:00:00Z");
        final OffsetDateTime atualizadoEm = criadoEm.plusDays(1);
        final VinculoOrganizacional original = new VinculoOrganizacional(
                UUID.fromString("00000000-0000-0000-0000-000000000001"), 7L, "perfil-1", "org-1",
                "Organização teste", "CONVITE-TESTE", "teste@example.com", false, criadoEm);
        ReflectionTestUtils.setField(original, "id", 42L);
        ReflectionTestUtils.setField(original, "atualizadoEm", atualizadoEm);
        final MapeadorPersistenciaReflexivo mapeador = new MapeadorPersistenciaReflexivo();

        final VinculoOrganizacionalPersistenciaEntidade entidade = mapeador.converter(
                original, VinculoOrganizacionalPersistenciaEntidade.class);
        final VinculoOrganizacional restaurado = mapeador.converter(entidade, VinculoOrganizacional.class);

        assertThat(restaurado.getId()).isEqualTo(42L);
        assertThat(restaurado.getAtualizadoEm()).isEqualTo(atualizadoEm);
        assertThat(restaurado).usingRecursiveComparison()
                .withComparatorForType(Comparator.comparing(OffsetDateTime::toInstant), OffsetDateTime.class)
                .isEqualTo(original);
    }
}
