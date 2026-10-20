package com.ghydrobackend.ghydro;

import com.ghydrobackend.ghydro.security.SecurityConfigurations;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SecurityConfigurationsCorsTest {

    @Test
    void aceitaOrigensConfiguradasSemEspacosOuDuplicatas() {
        SecurityConfigurations security = new SecurityConfigurations(
                " http://localhost:8080, http://localhost:4200, http://localhost:8080 ");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/auth/me");

        CorsConfiguration cors = security.corsConfigurationSource().getCorsConfiguration(request);

        assertEquals(List.of("http://localhost:8080", "http://localhost:4200"), cors.getAllowedOrigins());
    }
}
