package atlas.tdaq.elisa.config;

import atlas.tdaq.elisa.model.Email;
import atlas.tdaq.elisa.service.EmailNotification;
import atlas.tdaq.elisa.service.EmailNotificationImpl;
import atlas.tdaq.elisa.service.Utils;
import com.fasterxml.jackson.module.jaxb.JaxbAnnotationModule;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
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
    //add this to use JAXB converter to XML. Else the default Jackson is used and Jackson annotations should be used instead
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jackson() {
        return (builder) -> builder.modules(new JaxbAnnotationModule());
    }
}
