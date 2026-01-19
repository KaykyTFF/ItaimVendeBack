package com.example.ItaimVende.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    // Email
    private final String REMETENTE = "itaimvende@gmail.com";

    @Async
    public void enviarCodigoConfirmacao(String destinatario, String codigo) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(REMETENTE);
        message.setTo(destinatario);
        message.setSubject("Código de Verificação - ItaimVende");
        message.setText("Olá!\n\n" +
                "Seu código de verificação para criar a conta é:\n\n" +
                codigo + "\n\n" +
                "Digite este código no aplicativo para concluir seu cadastro.");

        mailSender.send(message);
    }

    public void enviarEmailRecuperacao(String destinatario, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(REMETENTE);
        message.setTo(destinatario);
        message.setSubject("Recuperação de Senha - ItaimVende");
        message.setText("Você solicitou a redefinição de senha.\n\n" +
                "Copie e cole este código no aplicativo:\n\n" +
                token + "\n\n" +
                "Este código expira em 30 minutos.");

        mailSender.send(message);
    }
}