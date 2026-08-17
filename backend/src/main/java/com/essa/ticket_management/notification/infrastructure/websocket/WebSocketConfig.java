package com.essa.ticket_management.notification.infrastructure.websocket;

import com.essa.ticket_management.shared.config.CorsProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.*;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final WebSocketAuthenticationInterceptor authenticationInterceptor;
    private final WebSocketOutboundSecurityInterceptor outboundSecurityInterceptor;
    private final CorsProperties cors;
    @Value("${spring.rabbitmq.host:rabbitmq}")
    String host;
    @Value("${app.rabbitmq.stomp-port:61613}")
    int stompPort;
    @Value("${spring.rabbitmq.username:ticket_user}")
    String user;
    @Value("${spring.rabbitmq.password}")
    String password;

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOrigins(cors.allowedOrigins().toArray(String[]::new));
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableStompBrokerRelay("/queue", "/topic").setRelayHost(host).setRelayPort(stompPort).setVirtualHost("/").setClientLogin(user).setClientPasscode(password).setSystemLogin(user).setSystemPasscode(password);
        registry.setApplicationDestinationPrefixes("/app");
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(authenticationInterceptor);
    }

    @Override
    public void configureClientOutboundChannel(ChannelRegistration registration) {
        registration.interceptors(outboundSecurityInterceptor);
    }
}
