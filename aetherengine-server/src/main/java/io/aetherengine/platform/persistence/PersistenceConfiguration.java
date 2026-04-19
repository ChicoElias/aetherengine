package io.aetherengine.platform.persistence;

import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.TimeZone;

@Configuration
public class PersistenceConfiguration {

    @Bean
    HibernatePropertiesCustomizer hibernatePropertiesCustomizer() {
        return properties -> properties.put("hibernate.jdbc.time_zone", TimeZone.getTimeZone("UTC"));
    }
}

