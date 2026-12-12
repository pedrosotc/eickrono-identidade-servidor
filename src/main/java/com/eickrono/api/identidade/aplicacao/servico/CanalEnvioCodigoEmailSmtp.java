package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.PoliticaEmailCadastro;
import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;

/** Envia por SMTP o código de confirmação do registro de dispositivo. */
public class CanalEnvioCodigoEmailSmtp implements CanalEnvioCodigo {

    private static final Logger LOGGER = LoggerFactory.getLogger(CanalEnvioCodigoEmailSmtp.class);

    private final JavaMailSender javaMailSender;
    private final PoliticaEmailCadastro politicaEmailCadastro;

    public CanalEnvioCodigoEmailSmtp(
            final JavaMailSender javaMailSender,
            final PoliticaEmailCadastro politicaEmailCadastro) {
        this.javaMailSender = Objects.requireNonNull(javaMailSender, "javaMailSender é obrigatório");
        this.politicaEmailCadastro = Objects.requireNonNull(
                politicaEmailCadastro, "politicaEmailCadastro é obrigatória");
    }

    @Override
    public CanalVerificacao canal() {
        return CanalVerificacao.EMAIL;
    }

    @Override
    public void enviar(final RegistroDispositivo registro, final String destino, final String codigo) {
        RegistroDispositivo registroValidado = Objects.requireNonNull(registro, "registro é obrigatório");
        String destinatario = Objects.requireNonNull(destino, "destino é obrigatório").trim();
        String codigoVerificacao = Objects.requireNonNull(codigo, "codigo é obrigatório").trim();
        if (destinatario.isBlank() || codigoVerificacao.isBlank()) {
            throw new IllegalArgumentException("destino e codigo sao obrigatorios");
        }

        try {
            new EnvioEmailSmtpRastreavel(javaMailSender, politicaEmailCadastro, LOGGER).enviar(
                    new EnvioEmailSmtpRastreavel.MensagemEmailRastreavel(
                            "registro_dispositivo",
                            "dispositivo_codigo_email_tentativa",
                            "dispositivo_codigo_email_enviado",
                            "dispositivo_codigo_email_falhou",
                            destinatario,
                            "Código de verificação do dispositivo - " + politicaEmailCadastro.nomeAplicacao(),
                            """
                                    Olá,

                                    Você solicitou o registro de um dispositivo no %s.

                                    Código de verificação: %s
                                    Válido até: %s

                                    Se você não reconhece esta solicitação, ignore esta mensagem.
                                    """.formatted(
                                    politicaEmailCadastro.nomeAplicacao(),
                                    codigoVerificacao,
                                    registroValidado.getExpiraEm()
                            ),
                            registroValidado.getId().toString(),
                            null
                    )
            );
        } catch (MailException ex) {
            throw new com.eickrono.api.identidade.aplicacao.excecao.EntregaEmailException(
                    "dispositivo_email_indisponivel",
                    "Não foi possível enviar o código de verificação por e-mail agora. Tente novamente.",
                    "Falha ao enviar o código de verificação do dispositivo por SMTP.",
                    ex
            );
        }
    }
}
