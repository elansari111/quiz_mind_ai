package com.quizmindai.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configuration WebSocket STOMP pour les examens en temps réel.
 *
 * Topics disponibles :
 *   /topic/exam/{id}    → événements de l'examen (start, finish, timer)
 *   /topic/quiz/{id}    → événements du quiz live
 *   /topic/notifications/{userId} → notifications utilisateur
 *
 * Endpoint de connexion :
 *   ws://localhost:8080/ws   (avec SockJS fallback)
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Préfixe des topics auxquels les clients s'abonnent
        registry.enableSimpleBroker("/topic", "/queue");
        // Préfixe des messages envoyés par les clients vers le serveur
        registry.setApplicationDestinationPrefixes("/app");
        // Préfixe pour les messages privés (user-specific)
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS(); // Fallback SockJS pour les navigateurs sans WS natif
    }
}
