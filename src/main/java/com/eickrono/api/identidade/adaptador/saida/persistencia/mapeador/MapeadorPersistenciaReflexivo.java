package com.eickrono.api.identidade.adaptador.saida.persistencia.mapeador;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.util.Objects;

/**
 * Converte representações de domínio e de persistência que possuem os mesmos
 * atributos, mantendo a biblioteca de serialização limitada ao adaptador de saída.
 *
 * <p>O mapeador acessa campos privados porque os agregados de domínio preservam
 * encapsulamento e não expõem setters apenas para atender ao JPA.</p>
 */
public final class MapeadorPersistenciaReflexivo {

    private final ObjectMapper objectMapper;

    /**
     * Cria o mapeador com suporte a tipos Java de data/hora e leitura de campos.
     */
    public MapeadorPersistenciaReflexivo() {
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
    }

    /**
     * Converte uma instância para a representação solicitada.
     *
     * @param origem objeto de domínio ou de persistência que será convertido.
     * @param tipoDestino classe concreta esperada após a conversão.
     * @param <T> tipo estático do objeto resultante.
     * @return nova instância do tipo solicitado com os atributos equivalentes.
     * @throws NullPointerException quando {@code origem} ou {@code tipoDestino} forem nulos.
     */
    public <T> T converter(final Object origem, final Class<T> tipoDestino) {
        Objects.requireNonNull(origem, "origem é obrigatória");
        Objects.requireNonNull(tipoDestino, "tipoDestino é obrigatório");
        return objectMapper.convertValue(origem, tipoDestino);
    }
}
