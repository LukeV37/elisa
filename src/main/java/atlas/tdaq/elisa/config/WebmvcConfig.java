package atlas.tdaq.elisa.config;

import atlas.tdaq.elisa.service.UserInterceptor;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.module.jaxb.JaxbAnnotationModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.converter.xml.MappingJackson2XmlHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.handler.SimpleMappingExceptionResolver;

import java.util.List;
import java.util.Properties;

@Configuration
public class WebmvcConfig implements WebMvcConfigurer {

    //this can be set in the applications.properties
    /*@Bean
    public ViewResolver viewResolver() {
        final InternalResourceViewResolver bean = new InternalResourceViewResolver();

        bean.setViewClass(JstlView.class);
        bean.setPrefix("/WEB-INF/jsp/");
        bean.setSuffix(".jsp");

        return bean;
    }*/

    /*@Bean
    public Hashtable userDefaultListHash() {
		return new Hashtable<String,List<Entry>>();
	}*/

    /*@Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer.favorPathExtension(false).
        favorParameter(true).
        ignoreAcceptHeader(false).
        useJaf(false).
        defaultContentType(MediaType.APPLICATION_XML).
        mediaType("xml", MediaType.APPLICATION_XML).
        mediaType("json", MediaType.APPLICATION_JSON);
    }*/

    @Bean
    public SimpleMappingExceptionResolver simpleMappingExceptionResolver() {
      SimpleMappingExceptionResolver resolver =
            new SimpleMappingExceptionResolver();
      Properties p = new Properties();
      p.setProperty("UnknownResourceException","errorPage");
      p.setProperty("InvalidResourceException","errorPage");
      p.setProperty("DataAccessException","errorPage");
      p.setProperty("java.lang.Exception","errorPage");
      p.setProperty("EmptyResultDataAccess","errorPage");
      p.setProperty("java.lang.RuntimeException","choosePage");
      resolver.setExceptionMappings(p);
      resolver.setDefaultErrorView("errorPage");
      //resolver.setDefaultStatusCode(400);
      return resolver;
    }

    @Override
    public void addInterceptors(final InterceptorRegistry registry) {
        //registry.addInterceptor(new LoggerInterceptor());
        registry.addInterceptor(new UserInterceptor()).excludePathPatterns("/images/**","/css/**","/js/**","/themes/**");
        //registry.addInterceptor(new SessionTimerInterceptor());
    }
}