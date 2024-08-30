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

    @Override
    public void addInterceptors(final InterceptorRegistry registry) {
        //registry.addInterceptor(new LoggerInterceptor());
        registry.addInterceptor(new UserInterceptor()).excludePathPatterns("/images/**","/css/**","/js/**","/themes/**","/webjars/**","/websocket-endpoint/**");
        //registry.addInterceptor(new SessionTimerInterceptor());
    }
}