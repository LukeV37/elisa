package atlas.tdaq.elisa.config;

import atlas.tdaq.elisa.model.*;
import atlas.tdaq.elisa.service.Utils;
import com.fasterxml.jackson.module.jaxb.JaxbAnnotationModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.converter.xml.Jaxb2RootElementHttpMessageConverter;
import org.springframework.http.converter.xml.MarshallingHttpMessageConverter;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import java.util.HashMap;
import java.util.Map;
import atlas.tdaq.elisa.service.exhandler.DefaultRestErrorResolver;
import atlas.tdaq.elisa.service.exhandler.RestExceptionHandler;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;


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
                Message.class,
                MessageList.class,
                InputMessage.class,
                MessageTypeList.class,
                SystemAffectedList.class,
                OptionList.class,
                Option.class,
                OptionMetadata.class,
                OptionMetadataList.class,
                MessageBody.class,
                AttachmentList.class,
        });
        return marshaller;
    }

    @Autowired
    public AcceptHeaderLocaleResolver localeResolver;

    @Bean
    public AcceptHeaderLocaleResolver localeResolver() {
        return new AcceptHeaderLocaleResolver();
    }


    @Bean(name="restExceptionResolver")
    public RestExceptionHandler restExceptionHandler(){
        RestExceptionHandler handler = new RestExceptionHandler();
        handler.setOrder(1);
        HttpMessageConverter<?>[] converters = {new Jaxb2RootElementHttpMessageConverter(),new MappingJackson2HttpMessageConverter()};
        handler.setMessageConverters(converters);
        handler.setErrorResolver(resolver());
        return handler;
    }

    @Bean(name="resolver")
    public DefaultRestErrorResolver resolver() {
        DefaultRestErrorResolver resolver = new DefaultRestErrorResolver();
        resolver.setLocaleResolver(localeResolver);
        resolver.setDefaultMoreInfoUrl("mailto:atlas-tdaq-cc-wg@cern.ch");

        Map<String, String> exceptionMappingDefinitions = new HashMap<>();
        //BAD_REQUEST 400
        exceptionMappingDefinitions.put("atlas.tdaq.elisa.service.InvalidResourceException", "400, _exmsg");
        exceptionMappingDefinitions.put("org.springframework.http.converter.HttpMessageNotReadableException", "400, _msg");
        exceptionMappingDefinitions.put("org.springframework.web.bind.MissingServletRequestParameterException", "400, _msg");
        exceptionMappingDefinitions.put("org.springframework.web.bind.MethodArgumentNotValidException", "400, _msg");
        exceptionMappingDefinitions.put("org.springframework.beans.TypeMismatchException", "400, _msg");
        exceptionMappingDefinitions.put("javax.validation.ValidationException", "400, _msg");
        //NOT_FOUND 404
        exceptionMappingDefinitions.put("atlas.tdaq.elisa.service.UnknownResourceException", "404, _exmsg");
        exceptionMappingDefinitions.put("atlas.tdaq.elisa.service.NoMessageFoundException", "404, _exmsg");
        exceptionMappingDefinitions.put("atlas.tdaq.elisa.service.NoSuchLogbookException", "404, _exmsg");
        exceptionMappingDefinitions.put("org.springframework.web.servlet.NoHandlerFoundException", "404, _msg");
        //METHOD_NOT_ALLOWED 405
        exceptionMappingDefinitions.put("org.springframework.web.HttpRequestMethodNotSupportedException", "405, _msg");
        //METHOD_NOT_ACCEPTABLE 406
        exceptionMappingDefinitions.put("org.springframework.web.HttpMediaTypeNotAcceptableException", "406, _msg");
        //UNSUPPORTED_MEDIA_TYPE 415
        exceptionMappingDefinitions.put("org.springframework.web.HttpMediaTypeNotSupportedException", "416, _msg");
        //catch all 500
        exceptionMappingDefinitions.put("Throwable", "500");

        resolver.setExceptionMappingDefinitions(exceptionMappingDefinitions);
        return resolver;
    }

}