package io.aetherengine;

import io.aetherengine.platform.config.AetherEngineProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AetherEngineProperties.class)
public class AetherEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(AetherEngineApplication.class, args);
    }
}

