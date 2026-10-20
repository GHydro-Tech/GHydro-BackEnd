package com.ghydrobackend.ghydro.config;

import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class SchemaValidationConfiguration {
    private static final List<String> HIBERNATE_ACTION_PROPERTIES = List.of(
            "spring.jpa.hibernate.ddl-auto",
            "spring.jpa.properties.hibernate.hbm2ddl.auto",
            "spring.jpa.properties.jakarta.persistence.schema-generation.database.action",
            "spring.jpa.properties.javax.persistence.schema-generation.database.action");

    @Bean
    static BeanFactoryPostProcessor rejectUnsafeSchemaSettings(Environment environment) {
        // Executa antes da criação do DataSource e do EntityManager.
        return beanFactory -> validateSchemaSettings(environment);
    }

    static void validateSchemaSettings(Environment environment) {
        if (isMemoryDatabase(environment)) {
            return;
        }
        for (String property : HIBERNATE_ACTION_PROPERTIES) {
            requireReadOnlySchemaAction(property, environment.getProperty(property));
        }
        if (environment.getProperty("spring.jpa.generate-ddl", Boolean.class, false)) {
            throw new IllegalStateException("Geração automática do esquema está bloqueada: spring.jpa.generate-ddl.");
        }
        String sqlInitMode = environment.getProperty("spring.sql.init.mode", "never");
        if (!"never".equalsIgnoreCase(sqlInitMode)) {
            throw new IllegalStateException("Inicialização SQL automática está bloqueada: spring.sql.init.mode.");
        }
    }

    @Bean
    HibernatePropertiesCustomizer schemaValidationOnly(Environment environment) {
        return properties -> {
            // Somente os testes com H2 em memória podem criar um esquema temporário.
            if (!isMemoryDatabase(environment)) {
                requireReadOnlySchemaAction("hibernate.hbm2ddl.auto", properties.get("hibernate.hbm2ddl.auto"));
                requireReadOnlySchemaAction("jakarta.persistence.schema-generation.database.action",
                        properties.get("jakarta.persistence.schema-generation.database.action"));
                requireReadOnlySchemaAction("javax.persistence.schema-generation.database.action",
                        properties.get("javax.persistence.schema-generation.database.action"));
                properties.remove("jakarta.persistence.schema-generation.database.action");
                properties.remove("javax.persistence.schema-generation.database.action");
                properties.put("hibernate.hbm2ddl.auto", "validate");
            }
        };
    }

    private static boolean isMemoryDatabase(Environment environment) {
        return environment.getProperty("spring.datasource.url", "").startsWith("jdbc:h2:mem:");
    }

    private static void requireReadOnlySchemaAction(String property, Object value) {
        if (value == null) {
            return;
        }
        String action = value.toString().trim();
        if (!action.equalsIgnoreCase("validate") && !action.equalsIgnoreCase("none")) {
            throw new IllegalStateException("Geração automática do esquema está bloqueada: " + property + ".");
        }
    }
}
