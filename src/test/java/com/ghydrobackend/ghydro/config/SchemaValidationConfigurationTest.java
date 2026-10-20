package com.ghydrobackend.ghydro.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SchemaValidationConfigurationTest {
    @Test
    void rejeitaOverridesDeCriacaoAntesDoHibernate() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("spring.datasource.url", "jdbc:postgresql://localhost:5432/ghydro")
                .withProperty("spring.jpa.hibernate.ddl-auto", "update");
        assertThrows(IllegalStateException.class,
                () -> SchemaValidationConfiguration.validateSchemaSettings(environment));

        environment.setProperty("spring.jpa.hibernate.ddl-auto", "validate");
        environment.setProperty("spring.jpa.properties.hibernate.hbm2ddl.auto", "create");
        assertThrows(IllegalStateException.class,
                () -> SchemaValidationConfiguration.validateSchemaSettings(environment));

        environment.setProperty("spring.jpa.properties.hibernate.hbm2ddl.auto", "none");
        SchemaValidationConfiguration.validateSchemaSettings(environment);
    }

    @Test
    void rejeitaOverridePorVariavelDeAmbiente() {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(new SystemEnvironmentPropertySource("test-override", Map.of(
                "SPRING_DATASOURCE_URL", "jdbc:postgresql://localhost:5432/ghydro",
                "SPRING_JPA_PROPERTIES_HIBERNATE_HBM2DDL_AUTO", "create")));
        assertThrows(IllegalStateException.class,
                () -> SchemaValidationConfiguration.validateSchemaSettings(environment));
    }

    @Test
    void customizerMantemValidacaoNoBancoExterno() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("spring.datasource.url", "jdbc:postgresql://localhost:5432/ghydro");
        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", "none");
        new SchemaValidationConfiguration().schemaValidationOnly(environment).customize(properties);
        assertEquals("validate", properties.get("hibernate.hbm2ddl.auto"));

        properties.put("hibernate.hbm2ddl.auto", "create-drop");
        assertThrows(IllegalStateException.class,
                () -> new SchemaValidationConfiguration().schemaValidationOnly(environment).customize(properties));
    }

    @Test
    void permiteEsquemaTemporarioSomenteNoH2EmMemoria() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("spring.datasource.url", "jdbc:h2:mem:teste")
                .withProperty("spring.jpa.hibernate.ddl-auto", "create-drop");
        SchemaValidationConfiguration.validateSchemaSettings(environment);

        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", "create-drop");
        new SchemaValidationConfiguration().schemaValidationOnly(environment).customize(properties);
        assertEquals("create-drop", properties.get("hibernate.hbm2ddl.auto"));
    }
}
