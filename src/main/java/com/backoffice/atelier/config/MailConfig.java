package com.backoffice.atelier.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import java.util.Properties;

@Configuration
public class MailConfig {

    @Bean
    public JavaMailSender mailSender() {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();

        // ✅ Utilise ssl0.ovh.net (à adapter selon ton offre OVH)
        // Si ça ne marche pas essaie : pro1.mail.ovh.net
        sender.setHost("ssl0.ovh.net");
        sender.setPort(587);
        sender.setUsername("notify@agence3s.tn");
        sender.setPassword("Not3S@2025*/");
        sender.setProtocol("smtp");
        sender.setDefaultEncoding("UTF-8");

        Properties props = sender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");

        // ✅ STARTTLS sur port 587
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");

        // ✅ Timeouts raisonnables
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.writetimeout", "10000");

        // ✅ Garder debug=true pour voir les logs SMTP
        props.put("mail.debug", "true");

        return sender;
    }
}