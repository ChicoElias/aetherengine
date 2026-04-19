package io.aetherengine.platform.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "aetherengine")
public record AetherEngineProperties(WebSocket webSocket, Cors cors) {

    public AetherEngineProperties {
        webSocket = webSocket == null ? new WebSocket("/app", "/topic") : webSocket;
        cors = cors == null ? new Cors(List.of("http://localhost:5173")) : cors;
    }

    public record WebSocket(String applicationPrefix, String topicPrefix) {

        public WebSocket {
            applicationPrefix = applicationPrefix == null || applicationPrefix.isBlank() ? "/app" : applicationPrefix;
            topicPrefix = topicPrefix == null || topicPrefix.isBlank() ? "/topic" : topicPrefix;
        }
    }

    public record Cors(List<String> allowedOrigins) {

        public Cors {
            allowedOrigins = allowedOrigins == null || allowedOrigins.isEmpty()
                    ? List.of("http://localhost:5173")
                    : List.copyOf(allowedOrigins);
        }
    }
}
