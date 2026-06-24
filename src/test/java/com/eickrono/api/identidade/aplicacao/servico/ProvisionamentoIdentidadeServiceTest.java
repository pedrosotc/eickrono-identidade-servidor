package com.eickrono.api.identidade.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;

import com.eickrono.api.identidade.dominio.modelo.FormaAcesso;
import com.eickrono.api.identidade.dominio.modelo.Pessoa;
import com.eickrono.api.identidade.dominio.modelo.TipoFormaAcesso;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;

@ExtendWith(MockitoExtension.class)
class ProvisionamentoIdentidadeServiceTest {

    private static final OffsetDateTime AGORA = OffsetDateTime.ofInstant(
            Instant.parse("2026-06-24T10:00:00Z"),
            ZoneOffset.UTC);

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    private ProvisionamentoIdentidadeService service;

    @BeforeEach
    public void setUp() {
        service = new ProvisionamentoIdentidadeService(jdbcTemplate);
        lenient().when(jdbcTemplate.update(anyString(), any(MapSqlParameterSource.class))).thenReturn(1);
        configurarConsultasVazias();
    }

    @Test
    @DisplayName("deve provisionar pessoa, email, usuario e forma de acesso no modelo canonico")
    void deveProvisionarModeloCanonico() {
        Pessoa pessoa = service.provisionarOuAtualizar(
                "sub-123",
                "Pessoa@Exemplo.COM",
                "Pessoa Exemplo",
                Set.of("THIMISU"),
                Set.of("USER"),
                AGORA,
                true);

        assertThat(pessoa.getSub()).isEqualTo("sub-123");
        assertThat(pessoa.getEmail()).isEqualTo("pessoa@exemplo.com");
        assertThat(pessoa.getNome()).isEqualTo("Pessoa Exemplo");

        List<MapSqlParameterSource> updates = capturarUpdates();
        assertThat(updatesComChave(updates, "statusIdentidade")).anySatisfy(params -> {
            assertThat(params.getValue("statusIdentidade")).isEqualTo("ATIVA");
            assertThat(params.getValue("nomeCompleto")).isEqualTo("Pessoa Exemplo");
        });
        assertThat(updatesComChave(updates, "emailNormalizado")).anySatisfy(params -> {
            assertThat(params.getValue("emailNormalizado")).isEqualTo("pessoa@exemplo.com");
            assertThat(params.getValue("verificadoEm")).isEqualTo(AGORA);
        });
        assertThat(updatesComChave(updates, "sub")).anySatisfy(params -> {
            assertThat(params.getValue("sub")).isEqualTo("sub-123");
            assertThat(params.getValue("statusGlobal")).isEqualTo("ATIVO");
        });
        assertThat(updatesComChave(updates, "identificadorExterno")).anySatisfy(params -> {
            assertThat(params.getValue("tipo")).isEqualTo("EMAIL_SENHA");
            assertThat(params.getValue("provedor")).isEqualTo("EMAIL");
            assertThat(params.getValue("identificadorExterno")).isEqualTo("pessoa@exemplo.com");
        });
    }

    @Test
    @DisplayName("deve manter email nao verificado quando cadastro ainda esta pendente")
    void deveProvisionarCadastroPendenteSemVerificarEmail() {
        service.provisionarCadastroPendente("sub-pendente", "pendente@exemplo.com", "Pendente", AGORA);

        List<MapSqlParameterSource> updates = capturarUpdates();
        assertThat(updatesComChave(updates, "emailNormalizado")).anySatisfy(params -> {
            assertThat(params.getValue("emailNormalizado")).isEqualTo("pendente@exemplo.com");
            assertThat(params.getValue("verificadoEm")).isNull();
        });
        assertThat(updatesComChave(updates, "identificadorExterno")).anySatisfy(params -> {
            assertThat(params.getValue("tipo")).isEqualTo("EMAIL_SENHA");
            assertThat(params.getValue("identificadorExterno")).isEqualTo("pendente@exemplo.com");
            assertThat(params.getValue("verificadoEm")).isNull();
        });
    }

    @Test
    @DisplayName("deve respeitar email_verified do jwt")
    void deveRespeitarEmailVerifiedDoJwt() {
        Jwt jwt = jwt("sub-jwt", "jwt@exemplo.com", "Pessoa JWT", false);

        Pessoa pessoa = service.provisionarOuAtualizar(jwt);

        assertThat(pessoa.getEmail()).isEqualTo("jwt@exemplo.com");
        assertThat(updatesComChave(capturarUpdates(), "identificadorExterno")).anySatisfy(params -> {
            assertThat(params.getValue("identificadorExterno")).isEqualTo("jwt@exemplo.com");
            assertThat(params.getValue("verificadoEm")).isNull();
        });
    }

    @Test
    @DisplayName("deve bloquear quando email ja pertence a outra pessoa canonica")
    void deveBloquearEmailDeOutraPessoaCanonica() {
        UUID outraPessoaId = UUID.randomUUID();
        doReturn(List.of(outraPessoaId))
                .when(jdbcTemplate)
                .query(
                        contains("FROM identidade.contatos_email"),
                        any(MapSqlParameterSource.class),
                        ArgumentMatchers.<RowMapper<UUID>>any());

        assertThatThrownBy(() -> service.provisionarOuAtualizar(
                "sub-novo",
                "conflito@exemplo.com",
                "Conflito",
                Set.of(),
                Set.of(),
                AGORA,
                true))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("E-mail já vinculado");
    }

    @Test
    @DisplayName("deve registrar forma social no modelo canonico")
    void deveRegistrarFormaSocialCanonica() {
        Pessoa pessoa = new Pessoa(
                "sub-social",
                "social@exemplo.com",
                "Social",
                Set.of(),
                Set.of(),
                AGORA);

        FormaAcesso forma = service.registrarFormaAcessoSocial(
                pessoa,
                "google",
                "google-sub-123",
                AGORA);

        assertThat(forma.getTipo()).isEqualTo(TipoFormaAcesso.SOCIAL);
        assertThat(forma.getProvedor()).isEqualTo("GOOGLE");
        assertThat(forma.getIdentificador()).isEqualTo("google-sub-123");
        assertThat(forma.isPrincipal()).isFalse();

        assertThat(updatesComChave(capturarUpdates(), "identificadorExterno")).anySatisfy(params -> {
            assertThat(params.getValue("tipo")).isEqualTo("SOCIAL");
            assertThat(params.getValue("provedor")).isEqualTo("GOOGLE");
            assertThat(params.getValue("identificadorExterno")).isEqualTo("google-sub-123");
        });
    }

    private void configurarConsultasVazias() {
        lenient().doReturn(List.of())
                .when(jdbcTemplate)
                .query(
                        anyString(),
                        any(MapSqlParameterSource.class),
                        ArgumentMatchers.<RowMapper<Object>>any());
    }

    private List<MapSqlParameterSource> capturarUpdates() {
        ArgumentCaptor<MapSqlParameterSource> captor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbcTemplate, atLeastOnce()).update(anyString(), captor.capture());
        return captor.getAllValues();
    }

    private List<MapSqlParameterSource> updatesComChave(List<MapSqlParameterSource> updates, String chave) {
        return updates.stream()
                .filter(params -> params.hasValue(chave))
                .toList();
    }

    private Jwt jwt(String sub, String email, String nome, boolean emailVerificado) {
        Instant agora = AGORA.toInstant();
        return new Jwt(
                "token",
                agora,
                agora.plusSeconds(3600),
                Map.of("alg", "none"),
                Map.of(
                        "sub", sub,
                        "email", email,
                        "name", nome,
                        "email_verified", emailVerificado));
    }
}
