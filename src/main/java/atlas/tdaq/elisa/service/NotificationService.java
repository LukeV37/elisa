package atlas.tdaq.elisa.service;

import atlas.tdaq.elisa.model.Notification;
import atlas.tdaq.elisa.model.NotificationMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

@Component
public class NotificationService {
    @Autowired
    private SimpMessagingTemplate template;

    public void notify(String greeting) {
        //String text = "[" + "ALINA" + "]:" + greeting;
        NotificationMessage message = new NotificationMessage(greeting);
        template.convertAndSend("/topic/notifications", new Notification(HtmlUtils.htmlEscape(message.getName())));
    }
}
