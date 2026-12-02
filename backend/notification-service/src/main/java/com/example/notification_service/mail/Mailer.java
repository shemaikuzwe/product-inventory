package com.example.notification_service.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Optional;

@Component
class Mailer {
  private  final JavaMailSender mailSender;

    Mailer(JavaMailSender javaMailSender) {
        this.mailSender = javaMailSender;
    }
    void sendEMail(String to, String subject, String html, Optional<File> file) throws MessagingException {
        MimeMessage message=mailSender.createMimeMessage();
        MimeMessageHelper helper=new MimeMessageHelper(message,true,"UTF-8");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setFrom("test@example.com");
        helper.setText(html, true);
        if(file !=null && file.isPresent()){
            helper.addAttachment(file.get().getName(),file.get());
        }
        mailSender.send(message);
    }
}
