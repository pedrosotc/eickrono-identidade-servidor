package com.eickrono.api.identidade.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import com.eickrono.api.identidade.aplicacao.modelo.DispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.modelo.PoliticaOperacaoOfflineDispositivo;
import com.eickrono.api.identidade.aplicacao.modelo.TokenDispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.comando.EventoOfflineDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.RegistrarEventosOfflineComando;
import com.eickrono.api.identidade.aplicacao.resultado.PoliticaOfflineDispositivoResultado;
import com.eickrono.api.identidade.dominio.modelo.AuditoriaEventoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.StatusDispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TipoEventoOfflineDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.DispositivoCanonicoPortaSaida;
import com.eickrono.api.identidade.support.DispositivoCanonicoPortaSaidaStub;
import com.eickrono.api.identidade.dominio.repositorio.AuditoriaEventoIdentidadeRepositorio;
import com.eickrono.api.identidade.infraestrutura.configuracao.DispositivoProperties;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class OfflineDispositivoServiceTest {

    private static final Clock CLOCK_FIXO = Clock.fixed(Instant.parse("2026-03-11T18:00:00Z"), ZoneOffset.UTC);

    private final List<TipoEventoOfflineDispositivo> eventosPersistidos = new ArrayList<>();
    private final List<AuditoriaEventoIdentidade> auditorias = new ArrayList<>();

    private OfflineDispositivoService service;
    private TokenDispositivoCanonico tokenValido;
    private DispositivoCanonico dispositivo;

    private void inicializarServico(boolean dispositivoConfiavel) {
        eventosPersistidos.clear();
        auditorias.clear();

        DispositivoProperties properties = new DispositivoProperties();
        properties.getOffline().setPermitido(true);
        properties.getOffline().setTempoMaximoMinutos(480);
        properties.getOffline().setExigeReconciliacao(true);
        properties.getOffline().setBloquearQuandoTokenRevogado(true);
        properties.getOffline().setBloquearQuandoTokenExpirado(true);
        properties.getOffline().setBloquearQuandoDispositivoSemConfianca(true);

        dispositivo = new DispositivoCanonico(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "sub-123",
                1L,
                "ios|iphone14,3|device",
                "IOS",
                "1.0.0",
                "chave-publica",
                dispositivoConfiavel ? StatusDispositivoIdentidade.ATIVO : StatusDispositivoIdentidade.REVOGADO,
                OffsetDateTime.now(CLOCK_FIXO).minusHours(1),
                OffsetDateTime.now(CLOCK_FIXO).minusHours(1),
                null);
        tokenValido = new TokenDispositivoCanonico(
                UUID.randomUUID(),
                dispositivo.id(),
                UUID.randomUUID(),
                dispositivo.usuarioId(),
                dispositivo.usuarioSub(),
                "hash-token",
                StatusTokenDispositivo.ATIVO,
                OffsetDateTime.now(CLOCK_FIXO).minusMinutes(5),
                OffsetDateTime.now(CLOCK_FIXO).plusHours(48),
                null,
                null);

        AuditoriaService auditoriaService = new AuditoriaService(auditoriaRepositorio());
        service = new OfflineDispositivoService(
                politicaOperacaoOffline(properties),
                new TokenDispositivoServiceFake(properties, CLOCK_FIXO, tokenValido),
                new DispositivoIdentidadeServiceFake(dispositivo),
                new DispositivoCanonicoJdbcFake(),
                auditoriaService,
                CLOCK_FIXO);
    }

    /**
     * Converte os valores de teste em uma política de aplicação independente
     * da infraestrutura Spring.
     *
     * @param properties propriedades configuradas para o cenário.
     * @return política pura equivalente aos valores informados.
     */
    private PoliticaOperacaoOfflineDispositivo politicaOperacaoOffline(
            DispositivoProperties properties) {
        DispositivoProperties.Offline offline = properties.getOffline();
        return new PoliticaOperacaoOfflineDispositivo(
                offline.isPermitido(),
                offline.getTempoMaximoMinutos(),
                offline.isExigeReconciliacao(),
                offline.isBloquearQuandoTokenRevogado(),
                offline.isBloquearQuandoTokenExpirado(),
                offline.isBloquearQuandoDispositivoSemConfianca());
    }

    @Test
    @DisplayName("deve publicar política central offline do backend")
    void devePublicarPoliticaCentralOffline() {
        inicializarServico(true);

        PoliticaOfflineDispositivoResultado politica = service.obterPolitica();

        assertThat(politica.permitido()).isTrue();
        assertThat(politica.tempoMaximoMinutos()).isEqualTo(480);
        assertThat(politica.exigeReconciliacao()).isTrue();
        assertThat(politica.condicoesBloqueio())
                .containsExactlyInAnyOrder("TOKEN_REVOGADO", "TOKEN_EXPIRADO", "DISPOSITIVO_SEM_CONFIANCA");
    }

    @Test
    @DisplayName("deve registrar eventos offline e auditar a reconciliação")
    void deveRegistrarEventosOffline() {
        inicializarServico(true);
        RegistrarEventosOfflineComando request = new RegistrarEventosOfflineComando(List.of(
                new EventoOfflineDispositivoComando(
                        TipoEventoOfflineDispositivo.MODO_OFFLINE_ATIVADO,
                        OffsetDateTime.now(CLOCK_FIXO).minusMinutes(30),
                        "app entrou em modo offline"),
                new EventoOfflineDispositivoComando(
                        TipoEventoOfflineDispositivo.RECONCILIACAO_REALIZADA,
                        OffsetDateTime.now(CLOCK_FIXO),
                        "sincronização concluída")));

        service.registrarEventosOffline("sub-123", "token-claro", request);

        assertThat(eventosPersistidos).containsExactly(
                TipoEventoOfflineDispositivo.MODO_OFFLINE_ATIVADO,
                TipoEventoOfflineDispositivo.RECONCILIACAO_REALIZADA);
        assertThat(auditorias)
                .extracting(AuditoriaEventoIdentidade::getTipoEvento)
                .contains("DISPOSITIVO_EVENTOS_OFFLINE_REGISTRADOS");
    }

    @Test
    @DisplayName("deve bloquear reconciliação quando o dispositivo estiver sem confiança")
    void deveBloquearReconcilicaoQuandoDispositivoSemConfianca() {
        inicializarServico(false);
        RegistrarEventosOfflineComando request = new RegistrarEventosOfflineComando(List.of(
                new EventoOfflineDispositivoComando(
                        TipoEventoOfflineDispositivo.MODO_OFFLINE_ATIVADO,
                        OffsetDateTime.now(CLOCK_FIXO),
                        "app entrou em modo offline")));

        assertThatThrownBy(() -> service.registrarEventosOffline("sub-123", "token-claro", request))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.LOCKED);
    }

    private AuditoriaEventoIdentidadeRepositorio auditoriaRepositorio() {
        return (AuditoriaEventoIdentidadeRepositorio) Proxy.newProxyInstance(
                AuditoriaEventoIdentidadeRepositorio.class.getClassLoader(),
                new Class<?>[] {AuditoriaEventoIdentidadeRepositorio.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "save" -> salvarAuditoria((AuditoriaEventoIdentidade) Objects.requireNonNull(args)[0]);
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    case "toString" -> "AuditoriaEventoIdentidadeRepositorioFake";
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private AuditoriaEventoIdentidade salvarAuditoria(AuditoriaEventoIdentidade auditoria) {
        auditorias.add(auditoria);
        return auditoria;
    }

    private final class DispositivoCanonicoJdbcFake extends DispositivoCanonicoPortaSaidaStub {

        private DispositivoCanonicoJdbcFake() {
            // Estado em memória é suficiente para este teste unitário.
        }

        @Override
        public void registrarEventoOffline(String usuarioSub,
                                           TokenDispositivoCanonico token,
                                           DispositivoCanonico dispositivo,
                                           TipoEventoOfflineDispositivo tipo,
                                           String detalhes,
                                           OffsetDateTime ocorridoEm,
                                           OffsetDateTime registradoEm) {
            eventosPersistidos.add(tipo);
        }
    }

    private static class TokenDispositivoServiceFake extends TokenDispositivoService {

        private final Optional<TokenDispositivoCanonico> token;

        TokenDispositivoServiceFake(DispositivoProperties properties, Clock clock, TokenDispositivoCanonico token) {
            super(mock(DispositivoCanonicoPortaSaida.class), properties, clock);
            this.token = Optional.ofNullable(token);
        }

        @Override
        public Optional<TokenDispositivoCanonico> validarTokenAtivo(String usuarioSub, String tokenClaro) {
            return token.filter(valor -> Objects.equals(valor.usuarioSub(), usuarioSub));
        }
    }

    private static class DispositivoIdentidadeServiceFake extends DispositivoIdentidadeService {

        private final DispositivoCanonico dispositivo;

        DispositivoIdentidadeServiceFake(DispositivoCanonico dispositivo) {
            super(mock(DispositivoCanonicoPortaSaida.class));
            this.dispositivo = dispositivo;
        }

        @Override
        public DispositivoCanonico garantirDispositivoParaToken(TokenDispositivoCanonico token) {
            return dispositivo;
        }
    }
}
