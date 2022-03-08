package atlas.tdaq.elisa;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.event.EventListener;

@ServletComponentScan
@SpringBootApplication
public class ElisaApplication {
    @Value("${version}")
    private String elisaVersion;
    @Value("${release}")
    private String elisaRelease;

    private static final Logger log = LogManager.getLogger(ElisaApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ElisaApplication.class, args);
    }

    @EventListener
    public void onAppContextStarted(ApplicationStartedEvent e) {
        log.info("Running ELisA version: " + elisaVersion + "-" + elisaRelease);
    }
}
//uncomment this if we deploy manually in tomcat
/*
@SpringBootApplication
public class ElisaApplication extends SpringBootServletInitializer {

    private static final Logger log = LogManager.getLogger(ElisaApplication.class);

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(ElisaApplication.class);
    }
    public static void main(String[] args) {
        SpringApplication.run(ElisaApplication.class, args);
    }
}*/