package com.backoffice.atelier.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final String FROM = "notify@agence3s.tn";

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    public EmailService(JavaMailSender mailSender, SpringTemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    private void sendHtmlEmail(String to, String subject, String template, Context ctx)
            throws MessagingException {
        log.info("Envoi email -> to={}, subject={}, template={}", to, subject, template);
        try {
            String html = templateEngine.process(template, ctx);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(FROM);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
            log.info("Email envoye OK -> {}", to);
        } catch (MailException e) {
            log.error("Erreur SMTP -> to={}, message={}", to, e.getMessage(), e);
            throw e;
        } catch (MessagingException e) {
            log.error("Erreur MIME -> to={}, message={}", to, e.getMessage(), e);
            throw e;
        }
    }

    public void sendVerificationCodeHtml(String to, String name, String code)
            throws MessagingException {
        Context ctx = new Context();
        ctx.setVariable("name", name);
        ctx.setVariable("code", code);
        sendHtmlEmail(to, "Votre code de verification", "email-verification", ctx);
    }

    public void sendTempPasswordHtml(String to, String name, String tempPassword)
            throws MessagingException {
        Context ctx = new Context();
        ctx.setVariable("name", name);
        ctx.setVariable("password", tempPassword);
        sendHtmlEmail(to, "Votre mot de passe temporaire", "email-temp-password", ctx);
    }

    public void sendPasswordChangedHtml(String to, String name)
            throws MessagingException {
        Context ctx = new Context();
        ctx.setVariable("name", name);
        sendHtmlEmail(to, "Mot de passe modifie", "email-password-changed", ctx);
    }

    public void sendAccountCreatedHtml(String to, String name)
            throws MessagingException {
        Context ctx = new Context();
        ctx.setVariable("name", name);
        sendHtmlEmail(to, "Compte active", "email-account-created", ctx);
    }
}