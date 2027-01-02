package com.cineverse.backend.common.controller;

import com.cineverse.backend.identity.service.TenantAuthorizationService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

import static org.assertj.core.api.Assertions.assertThat;

class DiagnosticControllerProfileTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(ControllerScanConfiguration.class);

    @Test
    void diagnosticControllersAreRegisteredForDevProfile() {
        runWithProfile("dev", context -> {
            assertThat(context.containsBean("testAuthController")).isTrue();
            assertThat(context.containsBean("redisTestController")).isTrue();
        });
    }

    @Test
    void diagnosticControllersAreRegisteredForTestProfile() {
        runWithProfile("test", context -> {
            assertThat(context.containsBean("testAuthController")).isTrue();
            assertThat(context.containsBean("redisTestController")).isTrue();
        });
    }

    @Test
    void diagnosticControllersAreAbsentForProdProfile() {
        runWithProfile("prod", context -> {
            assertThat(context.getBeansOfType(TestAuthController.class)).isEmpty();
            assertThat(context.getBeansOfType(RedisTestController.class)).isEmpty();
        });
    }

    private void runWithProfile(String profile, java.util.function.Consumer<org.springframework.context.ApplicationContext> assertion) {
        contextRunner
                .withInitializer(context -> context.getEnvironment().setActiveProfiles(profile))
                .run(assertion::accept);
    }

    @Configuration(proxyBeanMethods = false)
    @ComponentScan(basePackageClasses = TestAuthController.class)
    static class ControllerScanConfiguration {

        @Bean
        TenantAuthorizationService tenantAuthorizationService() {
            return new TenantAuthorizationService(null, null);
        }

        @Bean
        StringRedisTemplate stringRedisTemplate() {
            return new StringRedisTemplate(new LettuceConnectionFactory());
        }
    }
}
