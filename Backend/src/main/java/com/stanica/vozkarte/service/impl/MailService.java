package com.stanica.vozkarte.service.impl;

import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class MailService {
    private final JavaMailSender mailSender;

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public boolean sendMail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();

            //message.setFrom();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);

            return true;
        }catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }

    public boolean sendMailAttachments(String to, String subject, String text, byte[] attachment) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            //message.setFrom();
            helper.setTo(to);
            helper.setSubject(subject==null?"Kupljena karta":subject);
            helper.setText(text==null?"Hvala vam na kupovini. Ispod mozete da vidite QR kod":text);

            helper.addAttachment("QR.PNG", new ByteArrayResource(attachment));

            mailSender.send(message);

            return true;
        }catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
}
