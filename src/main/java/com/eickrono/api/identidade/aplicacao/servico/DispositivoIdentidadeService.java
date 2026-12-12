package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.DispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.modelo.TokenDispositivoCanonico;
import com.eickrono.api.identidade.aplicacao.porta.saida.DispositivoCanonicoPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import jakarta.transaction.Transactional;
import java.util.Objects;
import org.springframework.stereotype.Service;

/**
 * Mantém a identidade explícita do aparelho vinculada ao usuário canônico.
 */
@Service
public class DispositivoIdentidadeService {

    private final DispositivoCanonicoPortaSaida dispositivoCanonicoJdbc;

    public DispositivoIdentidadeService(final DispositivoCanonicoPortaSaida dispositivoCanonicoJdbc) {
        this.dispositivoCanonicoJdbc = Objects.requireNonNull(
                dispositivoCanonicoJdbc,
                "dispositivoCanonicoJdbc é obrigatório");
    }

    @Transactional
    public DispositivoCanonico garantirDispositivo(final String usuarioSub,
                                                   final Long pessoaIdPerfil,
                                                   final RegistroDispositivo registro) {
        return dispositivoCanonicoJdbc.garantirDispositivo(usuarioSub, pessoaIdPerfil, registro);
    }

    @Transactional
    public DispositivoCanonico garantirDispositivoParaToken(final TokenDispositivoCanonico token) {
        Objects.requireNonNull(token, "token é obrigatório");
        return dispositivoCanonicoJdbc.buscarDispositivo(token.dispositivoId())
                .orElseThrow(() -> new IllegalStateException("Token sem dispositivo canônico associado."));
    }
}
