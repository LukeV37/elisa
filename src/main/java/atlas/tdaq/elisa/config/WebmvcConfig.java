package atlas.tdaq.elisa.config;

import atlas.tdaq.elisa.service.UserInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.handler.SimpleMappingExceptionResolver;
import java.util.Properties;

@Configuration
public class WebmvcConfig implements WebMvcConfigurer {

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