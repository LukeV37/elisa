package atlas.tdaq.elisa.config;

import atlas.tdaq.elisa.model.Email;
import atlas.tdaq.elisa.service.EmailNotification;
import atlas.tdaq.elisa.service.EmailNotificationImpl;
import atlas.tdaq.elisa.service.Utils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.net.UnknownHostException;
import java.util.List;

@Configuration
public class MiscConfig {

    @Bean
    @Scope("singleton")
    public Utils utils() {
        return new Utils();
    }

    @Bean
    public JavaMailSender getJavaMailSender() {
    JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
    mailSender.setHost("localhost");
    return mailSender;
}
}
