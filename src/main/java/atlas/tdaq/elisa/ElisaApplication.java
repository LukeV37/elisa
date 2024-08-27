package atlas.tdaq.elisa;

import atlas.tdaq.elisa.service.NotificationService;
import org.apache.catalina.core.ApplicationContext;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.ContextStoppedEvent;
import org.springframework.context.event.EventListener;

@ServletComponentScan
@SpringBootApplication
public class ElisaApplication {
    @Value("${version}")
    private String elisaVersion;
    @Value("${release}")
    private String elisaRelease;
    @Autowired
    private NotificationService notificationService;
    private static final Logger log = LogManager.getLogger(ElisaApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ElisaApplication.class, args);
    }

    @EventListener
    public void onAppContextStarted(ApplicationStartedEvent e) {
        log.info("Running ELisA version: " + elisaVersion + "-" + elisaRelease);
    }

    @EventListener
    public void onAppContextClosed(ContextClosedEvent e) {
        log.info("Stop Elisa: " + elisaVersion + "-" + elisaRelease);
        try {
            notificationService.notify("Restarting ELisA - Reload your browser page! (see tooltip for more details) ");
        } catch (Exception ex) {
            log.error(ex.getMessage());
        }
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