package atlas.tdaq.elisa.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        /* do not add the contextPath here, it is added automatically*/
        //registry.addEndpoint("/display").withSockJS();
        registry.addEndpoint("/display").setAllowedOriginPatterns("*").withSockJS();
        registry.addEndpoint("/replyTo").setAllowedOriginPatterns("*").withSockJS();
        registry.addEndpoint("/edit").setAllowedOriginPatterns("*").withSockJS();
    }

}