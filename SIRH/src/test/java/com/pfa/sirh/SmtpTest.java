package com.pfa.sirh;

import java.io.InputStream;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@EnabledIfEnvironmentVariable(named = "SMTP_TEST", matches = "true")
class SmtpTest {

    @Test
    void envoiEmailDeTest() throws Exception {
        Properties config = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            config.load(in);
        }

        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(resolve(config, "spring.mail.host"));
        sender.setPort(Integer.parseInt(resolve(config, "spring.mail.port")));
        sender.setUsername(resolve(config, "spring.mail.username"));
        sender.setPassword(resolve(config, "spring.mail.password"));
        sender.setDefaultEncoding("UTF-8");

        Properties props = sender.getJavaMailProperties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.connectiontimeout", "30000");
        props.put("mail.smtp.timeout", "30000");
        props.put("mail.smtp.writetimeout", "30000");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender.getUsername());
        message.setTo(sender.getUsername());
        message.setSubject("Test SMTP - SIRH ArabSoft");
        message.setText("Test de la configuration SMTP du projet SIRH.");

        Exception dernier = null;
        for (int essai = 1; essai <= 4; essai++) {
            try {
                sender.send(message);
                return;
            } catch (Exception e) {
                dernier = e;
                System.out.println("Tentative " + essai + " echouee : " + e.getMessage());
            }
        }
        throw dernier;
    }

    private String resolve(Properties config, String key) {
        String value = config.getProperty(key, "");
        if (value.startsWith("${") && value.contains(":")) {
            String def = value.substring(value.indexOf(':') + 1, value.length() - 1);
            String envVar = value.substring(2, value.indexOf(':'));
            String fromEnv = System.getenv(envVar);
            return fromEnv != null ? fromEnv : def;
        }
        return value;
    }
}
