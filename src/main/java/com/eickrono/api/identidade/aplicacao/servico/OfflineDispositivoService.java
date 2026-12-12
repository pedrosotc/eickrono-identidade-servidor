package com.eickrono.api.identidade.aplicacao.servico;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.eickrono.api.identidade.aplicacao.modelo.DispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.modelo.PoliticaOperacaoOfflineDispositivo;
import com.eickrono.api.identidade.aplicacao.modelo.TokenDispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.comando.EventoOfflineDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.RegistrarEventosOfflineComando;
import com.eickrono.api.identidade.aplicacao.porta.saida.DispositivoCanonicoPortaSaida;
import com.eickrono.api.identidade.aplicacao.resultado.PoliticaOfflineDispositivoResultado;

import jakarta.transaction.Transactional;

/**
 * Publica a politica offline do backend e registra a reconciliacao de eventos offline.
 */
@Service
public class OfflineDispositivoService {

    private final PoliticaOperacaoOfflineDispositivo politicaOperacaoOffline;
    private final TokenDispositivoService tokenDispositivoService;
    private final DispositivoIdentidadeService dispositivoIdentidadeService;
    private final DispositivoCanonicoPortaSaida dispositivoCanonicoJdbc;
    private final AuditoriaService auditoriaService;
    private final Clock clock;

    /**
     * Cria o serviço de modo offline com política e dependências do caso de uso.
     *
     * @param politicaOperacaoOffline regras puras aplicadas ao uso offline.
     * @param tokenDispositivoService serviço que valida o token apresentado.
     * @param dispositivoIdentidadeService serviço que localiza o dispositivo.
     * @param dispositivoCanonicoJdbc porta de persistência dos eventos.
     * @param auditoriaService serviço que registra a auditoria da reconciliação.
     * @param clock fonte de tempo usada no registro dos eventos.
     */
    public OfflineDispositivoService(PoliticaOperacaoOfflineDispositivo politicaOperacaoOffline,
                                     TokenDispositivoService tokenDispositivoService,
                                     DispositivoIdentidadeService dispositivoIdentidadeService,
                                     DispositivoCanonicoPortaSaida dispositivoCanonicoJdbc,
                                     AuditoriaService auditoriaService,
                                     Clock clock) {
        this.politicaOperacaoOffline = politicaOperacaoOffline;
        this.tokenDispositivoService = tokenDispositivoService;
        this.dispositivoIdentidadeService = dispositivoIdentidadeService;
        this.dispositivoCanonicoJdbc = dispositivoCanonicoJdbc;
        this.auditoriaService = auditoriaService;
        this.clock = clock;
    }

    /**
     * Calcula a política offline vigente a partir da configuração do sistema.
     *
     * @return resultado de aplicação com permissões, prazo e bloqueios atuais.
     */
    public PoliticaOfflineDispositivoResultado obterPolitica() {
        List<String> condicoes = new ArrayList<>();
        if (politicaOperacaoOffline.bloquearQuandoTokenRevogado()) {
            condicoes.add("TOKEN_REVOGADO");
        }
        if (politicaOperacaoOffline.bloquearQuandoTokenExpirado()) {
            condicoes.add("TOKEN_EXPIRADO");
        }
        if (politicaOperacaoOffline.bloquearQuandoDispositivoSemConfianca()) {
            condicoes.add("DISPOSITIVO_SEM_CONFIANCA");
        }
        return new PoliticaOfflineDispositivoResultado(
                politicaOperacaoOffline.permitido(),
                politicaOperacaoOffline.tempoMaximoMinutos(),
                politicaOperacaoOffline.exigeReconciliacao(),
                List.copyOf(condicoes));
    }

    @Transactional
    /**
     * Valida e reconcilia eventos produzidos enquanto o dispositivo esteve offline.
     *
     * @param usuarioSub identificador remoto do usuário autenticado.
     * @param tokenDispositivo token claro apresentado pelo dispositivo.
     * @param comando eventos convertidos pelo adaptador de entrada.
     * @throws ResponseStatusException quando os dados, o token ou o dispositivo
     *     não permitem a reconciliação.
     */
    public void registrarEventosOffline(String usuarioSub,
                                        String tokenDispositivo,
                                        RegistrarEventosOfflineComando comando) {
        Objects.requireNonNull(usuarioSub, "usuarioSub é obrigatório");
        Objects.requireNonNull(tokenDispositivo, "tokenDispositivo é obrigatório");

        List<EventoOfflineDispositivoComando> eventos = Objects.requireNonNull(comando, "comando é obrigatório").eventos();
        if (eventos == null || eventos.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nenhum evento offline informado");
        }

        TokenDispositivoCanonico token = tokenDispositivoService.validarTokenAtivo(usuarioSub, tokenDispositivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.LOCKED,
                        "Token de dispositivo inválido para reconciliação offline"));
        DispositivoCanonico dispositivo = dispositivoIdentidadeService.garantirDispositivoParaToken(token);

        if (!dispositivo.estaConfiavel() && politicaOperacaoOffline.bloquearQuandoDispositivoSemConfianca()) {
            throw new ResponseStatusException(HttpStatus.LOCKED, "Dispositivo sem confiança para reconciliação offline");
        }

        OffsetDateTime registradoEm = OffsetDateTime.now(clock);
        for (EventoOfflineDispositivoComando eventoRequest : eventos) {
            if (eventoRequest == null || eventoRequest.tipoEvento() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Evento offline inválido");
            }
            OffsetDateTime ocorridoEm = Objects.requireNonNullElse(eventoRequest.ocorridoEm(), registradoEm);
            dispositivoCanonicoJdbc.registrarEventoOffline(
                    usuarioSub,
                    token,
                    dispositivo,
                    Objects.requireNonNull(eventoRequest.tipoEvento()),
                    eventoRequest.detalhes(),
                    ocorridoEm,
                    registradoEm);
        }

        auditoriaService.registrarEvento(
                "DISPOSITIVO_EVENTOS_OFFLINE_REGISTRADOS",
                usuarioSub,
                "Eventos offline reconciliados: " + eventos.size());
    }
}
