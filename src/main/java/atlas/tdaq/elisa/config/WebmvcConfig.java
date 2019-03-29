package atlas.tdaq.elisa.config;

import atlas.tdaq.elisa.model.Entry;
import atlas.tdaq.elisa.service.UserInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.handler.SimpleMappingExceptionResolver;

import javax.net.ssl.SSLEngineResult;
import java.util.Hashtable;
import java.util.List;
import java.util.Properties;

@Configuration
public class WebmvcConfig implements WebMvcConfigurer {

    // API
    //could be used instead of creating controllers
    /*@Override
    public void addViewControllers(final ViewControllerRegistry registry) {
        //registry.addViewController("/anonymous.html");

        //registry.addViewController("/login.html");
        //registry.addViewController("/homepage.html");
        //registry.addViewController("/console.html");
        //registry.addViewController("/csrfHome.html");
    }*/

    //this is set in the applications.properties
    /*@Bean
    public ViewResolver viewResolver() {
        final InternalResourceViewResolver bean = new InternalResourceViewResolver();

        bean.setViewClass(JstlView.class);
        bean.setPrefix("/WEB-INF/view/");
        bean.setSuffix(".jsp");

        return bean;
    }*/

    /*@Bean
    public Hashtable userDefaultListHash() {
		return new Hashtable<String,List<Entry>>();
	}*/
    @Bean
    public SimpleMappingExceptionResolver simpleMappingExceptionResolver() {
      SimpleMappingExceptionResolver resolver =
            new SimpleMappingExceptionResolver();
      Properties p = new Properties();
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