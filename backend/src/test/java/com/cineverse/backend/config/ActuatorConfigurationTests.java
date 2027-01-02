package com.cineverse.backend.config;

import com.cineverse.backend.identity.security.JwtAuthenticationFilter;
import com.cineverse.backend.identity.service.CustomUserDetailsService;
import com.cineverse.backend.identity.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = ActuatorConfigurationTests.ActuatorSecurityProbeController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class))
@Import({SecurityConfig.class, ActuatorConfigurationTests.TestSecurityConfiguration.class, ActuatorConfigurationTests.ActuatorSecurityProbeController.class})
class ActuatorConfigurationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void productionDisablesHealthDetailsAndComponents() throws IOException {
        Properties production = effectiveProperties("prod");

        assertThat(production.getProperty("management.endpoint.health.show-details"))
                .isEqualTo("never");
        assertThat(production.getProperty("management.endpoint.health.show-components"))
                .isEqualTo("never");
    }

    @Test
    void developmentUsesDebugLoggingForSecurityAndIdentity() throws IOException {
        Properties development = effectiveProperties("dev");

        assertThat(development.getProperty("logging.level.org.springframework.security"))
                .isEqualTo("DEBUG");
        assertThat(development.getProperty("logging.level.com.cineverse.backend.identity"))
                .isEqualTo("DEBUG");
    }

    @Test
    void productionUsesInfoLoggingForSecurityAndIdentity() throws IOException {
        Properties production = effectiveProperties("prod");

        assertThat(production.getProperty("logging.level.org.springframework.security"))
                .isEqualTo("INFO");
        assertThat(production.getProperty("logging.level.com.cineverse.backend.identity"))
                .isEqualTo("INFO");
    }

    @Test
    void actuatorHealthAndInfoRemainPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk());
    }

    private Properties effectiveProperties(String profile) throws IOException {
        Properties properties = loadProperties("application.properties");
        properties.putAll(loadProperties("application-" + profile + ".properties"));
        return properties;
    }

    private Properties loadProperties(String resourceName) throws IOException {
        Properties properties = new Properties();
        try (var input = new ClassPathResource(resourceName).getInputStream()) {
            properties.load(input);
        }
        return properties;
    }

    @RestController
    static class ActuatorSecurityProbeController {

        @GetMapping("/actuator/health")
        String health() {
            return "UP";
        }

        @GetMapping("/actuator/info")
        String info() {
            return "{}";
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableWebSecurity
    static class TestSecurityConfiguration {

        @Bean
        JwtAuthenticationFilter jwtAuthenticationFilter() {
            return new JwtAuthenticationFilter(
                    mock(JwtService.class),
                    mock(CustomUserDetailsService.class));
        }
    }
}
