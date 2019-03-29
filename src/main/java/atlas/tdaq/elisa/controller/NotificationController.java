package atlas.tdaq.elisa.controller;

import atlas.tdaq.elisa.model.Notification;
import atlas.tdaq.elisa.model.NotificationMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.HtmlUtils;

@Controller
public class NotificationController {

    @MessageMapping("/hello")
    @SendTo("/topic/notifications")
    public Notification greeting(NotificationMessage message) throws Exception {
        Thread.sleep(1000); // simulated delay
        return new Notification("Hello, " + HtmlUtils.htmlEscape(message.getName()) + "!");
    }

}
