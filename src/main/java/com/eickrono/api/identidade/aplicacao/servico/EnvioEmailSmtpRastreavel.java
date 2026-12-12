package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.PoliticaEmailCadastro;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.slf4j.Logger;
import org.springframework.mail.MailException;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

final class EnvioEmailSmtpRastreavel {

    private final JavaMailSender javaMailSender;
    private final PoliticaEmailCadastro cadastroEmailProperties;
    private final Logger logger;

    EnvioEmailSmtpRastreavel(final JavaMailSender javaMailSender,
                             final PoliticaEmailCadastro cadastroEmailProperties,
                             final Logger logger) {
        this.javaMailSender = Objects.requireNonNull(javaMailSender, "javaMailSender e obrigatorio");
        this.cadastroEmailProperties = Objects.requireNonNull(
                cadastroEmailProperties, "cadastroEmailProperties e obrigatorio");
        this.logger = Objects.requireNonNull(logger, "logger e obrigatorio");
    }

    void enviar(final MensagemEmailRastreavel mensagemEmailRastreavel) {
        MensagemEmailRastreavel mensagem = Objects.requireNonNull(
                mensagemEmailRastreavel, "mensagemEmailRastreavel e obrigatoria");
        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    mimeMessage,
                    false,
                    StandardCharsets.UTF_8.name()
            );
            helper.setTo(mensagem.destinatario());
            helper.setFrom(cadastroEmailProperties.remetente());
            if (cadastroEmailProperties.responderPara() != null
                    && !cadastroEmailProperties.responderPara().isBlank()) {
                helper.setReplyTo(cadastroEmailProperties.responderPara());
            }
            helper.setSubject(mensagem.assunto());
            helper.setText(mensagem.corpo(), false);

            mimeMessage.setHeader("X-Eickrono-Tipo-Email", mensagem.tipoEmail());
            if (mensagem.protocoloSuporte() != null && !mensagem.protocoloSuporte().isBlank()) {
                mimeMessage.setHeader("X-Eickrono-Protocolo-Suporte", mensagem.protocoloSuporte());
            }
            if (mensagem.referenciaId() != null && !mensagem.referenciaId().isBlank()) {
                mimeMessage.setHeader("X-Eickrono-Referencia-Id", mensagem.referenciaId());
            }
            mimeMessage.saveChanges();

            logger.info(
                    "{} tipoEmail={}",
                    mensagem.eventoTentativa(),
                    mensagem.tipoEmail()
            );

            javaMailSender.send(mimeMessage);
            mimeMessage.saveChanges();

            logger.info(
                    "{} tipoEmail={}",
                    mensagem.eventoSucesso(),
                    mensagem.tipoEmail()
            );
        } catch (MailException ex) {
            logger.error(
                    "{} tipoEmail={} tipoErro={}",
                    mensagem.eventoFalha(),
                    mensagem.tipoEmail(),
                    ex.getClass().getSimpleName()
            );
            throw ex;
        } catch (MessagingException ex) {
            throw new MailPreparationException("Falha ao preparar e-mail SMTP rastreavel.", ex);
        }
    }

    record MensagemEmailRastreavel(
            String tipoEmail,
            String eventoTentativa,
            String eventoSucesso,
            String eventoFalha,
            String destinatario,
            String assunto,
            String corpo,
            String referenciaId,
            String protocoloSuporte) {

        MensagemEmailRastreavel {
            Objects.requireNonNull(tipoEmail, "tipoEmail e obrigatorio");
            Objects.requireNonNull(eventoTentativa, "eventoTentativa e obrigatorio");
            Objects.requireNonNull(eventoSucesso, "eventoSucesso e obrigatorio");
            Objects.requireNonNull(eventoFalha, "eventoFalha e obrigatorio");
            Objects.requireNonNull(destinatario, "destinatario e obrigatorio");
            Objects.requireNonNull(assunto, "assunto e obrigatorio");
            Objects.requireNonNull(corpo, "corpo e obrigatorio");
        }
    }
}
