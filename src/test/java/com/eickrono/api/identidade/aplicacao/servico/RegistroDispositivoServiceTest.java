package com.eickrono.api.identidade.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import com.eickrono.api.identidade.aplicacao.modelo.ContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.modelo.DispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.modelo.PoliticaRegistroDispositivo;
import com.eickrono.api.identidade.aplicacao.modelo.TokenDispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.comando.ConfirmarRegistroDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.ReenviarCodigoDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.SolicitarRegistroDispositivoComando;
import com.eickrono.api.identidade.aplicacao.resultado.ConfirmacaoRegistroDispositivoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.RegistroDispositivoResultado;
import com.eickrono.api.identidade.dominio.modelo.AuditoriaEventoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import com.eickrono.api.identidade.dominio.modelo.CodigoVerificacao;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusDispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.DispositivoCanonicoPortaSaida;
import com.eickrono.api.identidade.support.DispositivoCanonicoPortaSaidaStub;
import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import com.eickrono.api.identidade.dominio.repositorio.AuditoriaEventoIdentidadeRepositorio;
import com.eickrono.api.identidade.infraestrutura.configuracao.DispositivoProperties;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

class RegistroDispositivoServiceTest {

    private static final Clock CLOCK_FIXO = Clock.fixed(
            Instant.parse("2026-06-24T10:00:00Z"),
            ZoneOffset.UTC);
    private static final String USUARIO_SUB = "sub-123";
    private static final UUID USUARIO_ID = UUID.fromString("00000000-0000-0000-0000-000000000123");
    private static final Long PESSOA_ID_PERFIL = 123L;

    private final List<AuditoriaEventoIdentidade> auditorias = new ArrayList<>();
    private final DispositivoCanonicoJdbcFake dispositivoCanonicoJdbc = new DispositivoCanonicoJdbcFake();
    private final TokenDispositivoServiceFake tokenDispositivoService = new TokenDispositivoServiceFake();
    private final DispositivoIdentidadeServiceFake dispositivoIdentidadeService = new DispositivoIdentidadeServiceFake();
    private final CapturadorCanal canalEmail = new CapturadorCanal(CanalVerificacao.EMAIL);
    private final CapturadorCanal canalSms = new CapturadorCanal(CanalVerificacao.SMS);

    private RegistroDispositivoService registroDispositivoService;
    private DispositivoProperties properties;

    @Test
    @DisplayName("deve gerar codigos em ambos os canais e registrar auditoria")
    void deveGerarCodigosNosCanais() {
        inicializarServico(true);

        RegistroDispositivoResultado resposta = registroDispositivoService.solicitarRegistro(
                requestPadrao(),
                Optional.of(jwt()));

        assertThat(resposta.canaisConfirmacao()).containsExactlyInAnyOrder(CanalVerificacao.EMAIL, CanalVerificacao.SMS);
        assertThat(canalEmail.codigos(resposta.registroId())).hasSize(1);
        assertThat(canalSms.codigos(resposta.registroId())).hasSize(1);
        assertThat(dispositivoCanonicoJdbc.ultimoRegistro().getStatus()).isEqualTo(StatusRegistroDispositivo.PENDENTE);
        assertThat(dispositivoCanonicoJdbc.ultimoRegistro().getPessoaIdPerfil()).contains(PESSOA_ID_PERFIL);
        assertThat(auditorias).extracting(AuditoriaEventoIdentidade::getTipoEvento)
                .containsExactly("DISPOSITIVO_REGISTRO_SOLICITADO");
    }

    @Test
    @DisplayName("deve gerar apenas codigo de email quando sms estiver desabilitado")
    void deveGerarApenasCodigoEmailQuandoSmsDesabilitado() {
        inicializarServico(false);
        SolicitarRegistroDispositivoComando request = requestSemTelefone();

        RegistroDispositivoResultado resposta = registroDispositivoService.solicitarRegistro(
                request,
                Optional.of(jwt()));

        assertThat(resposta.canaisConfirmacao()).containsExactly(CanalVerificacao.EMAIL);
        assertThat(canalEmail.codigos(resposta.registroId())).hasSize(1);
        assertThat(canalSms.codigos(resposta.registroId())).isEmpty();
        assertThat(dispositivoCanonicoJdbc.ultimoRegistro().getTelefone()).isEmpty();
    }

    @Test
    @DisplayName("deve exigir telefone quando sms estiver habilitado")
    void deveExigirTelefoneQuandoSmsHabilitado() {
        inicializarServico(true);
        SolicitarRegistroDispositivoComando request = requestSemTelefone();

        assertThatThrownBy(() -> registroDispositivoService.solicitarRegistro(request, Optional.of(jwt())))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("deve confirmar registro com codigos validos e emitir token canonico")
    void deveConfirmarRegistroComCodigosValidos() {
        inicializarServico(true);
        RegistroDispositivoResultado solicitacao = registroDispositivoService.solicitarRegistro(
                requestPadrao(),
                Optional.of(jwt()));

        ConfirmarRegistroDispositivoComando request = new ConfirmarRegistroDispositivoComando(
                canalSms.codigos(solicitacao.registroId()).getFirst(),
                canalEmail.codigos(solicitacao.registroId()).getFirst());

        ConfirmacaoRegistroDispositivoResultado resposta = registroDispositivoService.confirmarRegistro(
                solicitacao.registroId(),
                request,
                Optional.of(jwt()));

        assertThat(resposta.tokenDispositivo()).isEqualTo("token-canonico");
        assertThat(dispositivoCanonicoJdbc.ultimoRegistro().getStatus()).isEqualTo(StatusRegistroDispositivo.CONFIRMADO);
        assertThat(dispositivoIdentidadeService.ultimoRegistro).isSameAs(dispositivoCanonicoJdbc.ultimoRegistro());
        assertThat(tokenDispositivoService.ultimoRegistro).isSameAs(dispositivoCanonicoJdbc.ultimoRegistro());
        assertThat(auditorias).extracting(AuditoriaEventoIdentidade::getTipoEvento)
                .contains("DISPOSITIVO_VERIFICACAO_SUCESSO");
    }

    @Test
    @DisplayName("deve persistir tentativa invalida e bloquear registro ao exceder limite")
    void deveBloquearCodigoAoExcederTentativas() {
        inicializarServico(true);
        RegistroDispositivoResultado solicitacao = registroDispositivoService.solicitarRegistro(
                requestPadrao(),
                Optional.of(jwt()));

        ConfirmarRegistroDispositivoComando request = new ConfirmarRegistroDispositivoComando(
                canalSms.codigos(solicitacao.registroId()).getFirst(), "000000");

        for (int i = 0; i < properties.getCodigo().getTentativasMaximas(); i++) {
            assertThatThrownBy(() -> registroDispositivoService.confirmarRegistro(
                    solicitacao.registroId(),
                    request,
                    Optional.of(jwt())))
                    .isInstanceOf(ResponseStatusException.class);
        }

        assertThat(dispositivoCanonicoJdbc.ultimoRegistro().getStatus()).isEqualTo(StatusRegistroDispositivo.BLOQUEADO);
    }

    @Test
    @DisplayName("deve reenviar codigo de email quando registro estiver pendente")
    void deveReenviarCodigoEmail() {
        inicializarServico(true);
        RegistroDispositivoResultado solicitacao = registroDispositivoService.solicitarRegistro(
                requestPadrao(),
                Optional.of(jwt()));
        String primeiroCodigo = canalEmail.codigos(solicitacao.registroId()).getFirst();

        ReenviarCodigoDispositivoComando request = new ReenviarCodigoDispositivoComando(false, true);

        registroDispositivoService.reenviarCodigos(solicitacao.registroId(), request);

        assertThat(canalEmail.codigos(solicitacao.registroId())).hasSize(2);
        assertThat(canalEmail.codigos(solicitacao.registroId()).getLast()).isNotEqualTo(primeiroCodigo);
        assertThat(dispositivoCanonicoJdbc.ultimoRegistro().getReenvios()).isEqualTo(1);
    }

    @Test
    @DisplayName("deve expirar registros pendentes vencidos")
    void deveExpirarRegistrosPendentes() {
        inicializarServico(true);
        RegistroDispositivo vencido = new RegistroDispositivo(
                UUID.randomUUID(),
                USUARIO_SUB,
                PESSOA_ID_PERFIL,
                "teste@eickrono.com",
                "+5511999999999",
                "fingerprint-expirado",
                "IOS",
                "1.0.0",
                null,
                StatusRegistroDispositivo.PENDENTE,
                OffsetDateTime.now(CLOCK_FIXO).minusHours(12),
                OffsetDateTime.now(CLOCK_FIXO).minusHours(1));
        vencido.adicionarCodigo(new CodigoVerificacao(
                UUID.randomUUID(),
                CanalVerificacao.EMAIL,
                vencido.getEmail(),
                "hash",
                5,
                3,
                com.eickrono.api.identidade.dominio.modelo.StatusCodigoVerificacao.PENDENTE,
                OffsetDateTime.now(CLOCK_FIXO).minusHours(12),
                OffsetDateTime.now(CLOCK_FIXO).minusHours(1)));
        dispositivoCanonicoJdbc.salvarRegistro(vencido);

        registroDispositivoService.expirarRegistrosPendentes();

        assertThat(dispositivoCanonicoJdbc.buscarRegistro(vencido.getId()).orElseThrow().getStatus())
                .isEqualTo(StatusRegistroDispositivo.EXPIRADO);
        assertThat(dispositivoCanonicoJdbc.buscarRegistro(vencido.getId()).orElseThrow()
                .codigoPorCanal(CanalVerificacao.EMAIL).orElseThrow().getStatus())
                .isEqualTo(com.eickrono.api.identidade.dominio.modelo.StatusCodigoVerificacao.EXPIRADO);
    }

    @Test
    @DisplayName("deve revogar token ativo por solicitacao do cliente")
    void deveRevogarTokenAtivo() {
        inicializarServico(true);
        TokenDispositivoCanonico token = token();
        tokenDispositivoService.tokenValidado = Optional.of(token);

        registroDispositivoService.revogarToken(USUARIO_SUB, "token-canonico", MotivoRevogacaoToken.SOLICITACAO_CLIENTE);

        assertThat(tokenDispositivoService.tokenRevogado).isEqualTo(token);
        assertThat(tokenDispositivoService.motivoRevogacao).isEqualTo(MotivoRevogacaoToken.SOLICITACAO_CLIENTE);
        assertThat(auditorias).extracting(AuditoriaEventoIdentidade::getTipoEvento)
                .contains("DISPOSITIVO_TOKEN_REVOGADO");
    }

    private void inicializarServico(boolean smsHabilitado) {
        properties = new DispositivoProperties();
        properties.getOnboarding().setSmsHabilitado(smsHabilitado);
        properties.getOnboarding().setSmsFornecedor("log");
        properties.getCodigo().setSegredoHmac("codigo-secreto-test");
        properties.getCodigo().setExpiracaoHoras(9);
        properties.getCodigo().setReenviosMaximos(3);
        properties.getCodigo().setTentativasMaximas(5);
        properties.getToken().setSegredoHmac("token-secreto-test");
        properties.getToken().setValidadeHoras(48);
        properties.getToken().setTamanhoBytes(16);

        auditorias.clear();
        dispositivoCanonicoJdbc.limpar();
        tokenDispositivoService.limpar();
        dispositivoIdentidadeService.limpar();
        canalEmail.limpar();
        canalSms.limpar();

        registroDispositivoService = new RegistroDispositivoService(
                dispositivoCanonicoJdbc,
                tokenDispositivoService,
                new ClienteContextoPessoaPerfilSistemaFake(),
                dispositivoIdentidadeService,
                politicaRegistroDispositivo(),
                new AuditoriaService(auditoriaRepositorio()),
                List.of(canalEmail, canalSms),
                CLOCK_FIXO);
    }

    /**
     * Materializa a política pura com os valores configurados para o cenário.
     *
     * @return política de registro independente da infraestrutura Spring.
     */
    private PoliticaRegistroDispositivo politicaRegistroDispositivo() {
        DispositivoProperties.Codigo codigo = properties.getCodigo();
        return new PoliticaRegistroDispositivo(
                codigo.getSegredoHmac(),
                codigo.getTamanho(),
                codigo.getTentativasMaximas(),
                codigo.getReenviosMaximos(),
                codigo.getExpiracaoHoras(),
                properties.getOnboarding().isSmsHabilitado());
    }

    /**
     * Cria o comando padrão usado nos cenários de serviço.
     *
     * @return comando puro com todos os dados usuais do dispositivo.
     */
    private SolicitarRegistroDispositivoComando requestPadrao() {
        return new SolicitarRegistroDispositivoComando(
                "teste@eickrono.com", "+5511999999999", "ios|iphone15,3|device",
                "IOS", "1.2.3", "chave-publica");
    }

    /**
     * Cria o comando padrão sem telefone para validar a política de SMS.
     *
     * @return comando puro sem telefone associado.
     */
    private SolicitarRegistroDispositivoComando requestSemTelefone() {
        SolicitarRegistroDispositivoComando padrao = requestPadrao();
        return new SolicitarRegistroDispositivoComando(
                padrao.email(), null, padrao.fingerprint(), padrao.plataforma(),
                padrao.versaoAplicativo(), padrao.chavePublica());
    }

    private Jwt jwt() {
        Instant agora = CLOCK_FIXO.instant();
        return new Jwt(
                "jwt",
                agora,
                agora.plusSeconds(3600),
                Map.of("alg", "none"),
                Map.of("sub", USUARIO_SUB));
    }

    private AuditoriaEventoIdentidadeRepositorio auditoriaRepositorio() {
        return (AuditoriaEventoIdentidadeRepositorio) Proxy.newProxyInstance(
                AuditoriaEventoIdentidadeRepositorio.class.getClassLoader(),
                new Class<?>[] {AuditoriaEventoIdentidadeRepositorio.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "save" -> {
                        AuditoriaEventoIdentidade auditoria = (AuditoriaEventoIdentidade) Objects.requireNonNull(args)[0];
                        auditorias.add(auditoria);
                        yield auditoria;
                    }
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    case "toString" -> "AuditoriaEventoIdentidadeRepositorioFake";
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private TokenDispositivoCanonico token() {
        return new TokenDispositivoCanonico(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                USUARIO_ID,
                USUARIO_SUB,
                "hash",
                StatusTokenDispositivo.ATIVO,
                OffsetDateTime.now(CLOCK_FIXO),
                OffsetDateTime.now(CLOCK_FIXO).plusHours(48),
                null,
                null);
    }

    private static class DispositivoCanonicoJdbcFake extends DispositivoCanonicoPortaSaidaStub {

        private final Map<UUID, RegistroDispositivo> registros = new ConcurrentHashMap<>();
        private RegistroDispositivo ultimoRegistro;

        DispositivoCanonicoJdbcFake() {
            // Estado em memória é suficiente para este teste unitário.
        }

        @Override
        public void salvarRegistro(RegistroDispositivo registro) {
            ultimoRegistro = registro;
            registros.put(registro.getId(), registro);
        }

        @Override
        public Optional<RegistroDispositivo> buscarRegistro(UUID id) {
            return Optional.ofNullable(registros.get(id));
        }

        @Override
        public List<RegistroDispositivo> listarRegistrosPendentesExpirados(OffsetDateTime agora) {
            return registros.values().stream()
                    .filter(registro -> registro.getStatus() == StatusRegistroDispositivo.PENDENTE)
                    .filter(registro -> registro.getExpiraEm().isBefore(agora))
                    .toList();
        }

        RegistroDispositivo ultimoRegistro() {
            return Objects.requireNonNull(ultimoRegistro);
        }

        void limpar() {
            registros.clear();
            ultimoRegistro = null;
        }
    }

    private static class TokenDispositivoServiceFake extends TokenDispositivoService {

        private RegistroDispositivo ultimoRegistro;
        private Optional<TokenDispositivoCanonico> tokenValidado = Optional.empty();
        private TokenDispositivoCanonico tokenRevogado;
        private MotivoRevogacaoToken motivoRevogacao;

        TokenDispositivoServiceFake() {
            super(mock(DispositivoCanonicoPortaSaida.class), new DispositivoProperties(), CLOCK_FIXO);
        }

        @Override
        public TokenEmitido emitirToken(RegistroDispositivo registro, DispositivoCanonico dispositivo, String usuarioSub) {
            ultimoRegistro = registro;
            return new TokenEmitido("token-canonico", new TokenDispositivoCanonico(
                    UUID.randomUUID(),
                    dispositivo.id(),
                    registro.getId(),
                    dispositivo.usuarioId(),
                    usuarioSub,
                    "hash-token",
                    StatusTokenDispositivo.ATIVO,
                    OffsetDateTime.now(CLOCK_FIXO),
                    OffsetDateTime.now(CLOCK_FIXO).plusHours(48),
                    null,
                    null));
        }

        @Override
        public Optional<TokenDispositivoCanonico> validarTokenAtivo(String usuarioSub, String tokenClaro) {
            return tokenValidado;
        }

        @Override
        public void revogarToken(TokenDispositivoCanonico token, MotivoRevogacaoToken motivo) {
            tokenRevogado = token;
            motivoRevogacao = motivo;
        }

        void limpar() {
            ultimoRegistro = null;
            tokenValidado = Optional.empty();
            tokenRevogado = null;
            motivoRevogacao = null;
        }
    }

    private static class DispositivoIdentidadeServiceFake extends DispositivoIdentidadeService {

        private RegistroDispositivo ultimoRegistro;

        DispositivoIdentidadeServiceFake() {
            super(mock(DispositivoCanonicoPortaSaida.class));
        }

        @Override
        public DispositivoCanonico garantirDispositivo(String usuarioSub, Long pessoaIdPerfil, RegistroDispositivo registro) {
            ultimoRegistro = registro;
            return new DispositivoCanonico(
                    UUID.randomUUID(),
                    USUARIO_ID,
                    usuarioSub,
                    1L,
                    registro.getFingerprint(),
                    registro.getPlataforma(),
                    registro.getVersaoAplicativo().orElse(null),
                    registro.getChavePublica().orElse(null),
                    StatusDispositivoIdentidade.ATIVO,
                    registro.getCriadoEm(),
                    OffsetDateTime.now(CLOCK_FIXO),
                    null);
        }

        void limpar() {
            ultimoRegistro = null;
        }
    }

    private static class ClienteContextoPessoaPerfilSistemaFake implements ClienteContextoPessoaPerfilSistema {

        private final ContextoPessoaPerfilSistema contexto = new ContextoPessoaPerfilSistema(
                PESSOA_ID_PERFIL,
                USUARIO_SUB,
                "teste@eickrono.com",
                "Pessoa Teste",
                "teste",
                "perfil-1",
                "ATIVO");

        @Override
        public Optional<ContextoPessoaPerfilSistema> buscarPorPessoaId(Long pessoaId) {
            return Objects.equals(pessoaId, PESSOA_ID_PERFIL) ? Optional.of(contexto) : Optional.empty();
        }

        @Override
        public Optional<ContextoPessoaPerfilSistema> buscarPorSub(String sub) {
            return Objects.equals(sub, USUARIO_SUB) ? Optional.of(contexto) : Optional.empty();
        }

        @Override
        public Optional<ContextoPessoaPerfilSistema> buscarPorEmail(String email) {
            return Objects.equals(email, "teste@eickrono.com") ? Optional.of(contexto) : Optional.empty();
        }

        @Override
        public Optional<ContextoPessoaPerfilSistema> buscarPorIdentificadorPublicoSistema(String identificadorPublicoSistema) {
            return Objects.equals(identificadorPublicoSistema, "teste") ? Optional.of(contexto) : Optional.empty();
        }
    }

    private static class CapturadorCanal implements CanalEnvioCodigo {

        private final CanalVerificacao canal;
        private final Map<UUID, List<String>> codigos = new ConcurrentHashMap<>();

        CapturadorCanal(CanalVerificacao canal) {
            this.canal = canal;
        }

        @Override
        public CanalVerificacao canal() {
            return canal;
        }

        @Override
        public void enviar(RegistroDispositivo registro, String destino, String codigo) {
            codigos.computeIfAbsent(registro.getId(), chave -> new ArrayList<>()).add(codigo);
        }

        List<String> codigos(UUID registroId) {
            return codigos.getOrDefault(registroId, List.of());
        }

        void limpar() {
            codigos.clear();
        }
    }
}
