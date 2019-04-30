package atlas.tdaq.elisa.config;

import atlas.tdaq.elisa.service.Utils;
import com.fasterxml.jackson.module.jaxb.JaxbAnnotationModule;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.http.converter.xml.MarshallingHttpMessageConverter;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;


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


    @Bean
    public MarshallingHttpMessageConverter marshallingMessageConverter() {
        return new MarshallingHttpMessageConverter(jaxb2Marshaller(), jaxb2Marshaller());
    }

    @Bean
    public Jaxb2Marshaller jaxb2Marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setClassesToBeBound(new Class[]{
                atlas.tdaq.elisa.model.Message.class,
                atlas.tdaq.elisa.model.MessageList.class,
                atlas.tdaq.elisa.model.InputMessage.class,
                atlas.tdaq.elisa.model.MessageTypeList.class,
                atlas.tdaq.elisa.model.SystemAffectedList.class,
                atlas.tdaq.elisa.model.OptionList.class,
                atlas.tdaq.elisa.model.Option.class,
                atlas.tdaq.elisa.model.OptionMetadata.class,
                atlas.tdaq.elisa.model.OptionMetadataList.class,
                atlas.tdaq.elisa.model.MessageBody.class,
                atlas.tdaq.elisa.model.AttachmentList.class,
        });
        return marshaller;
    }

}
