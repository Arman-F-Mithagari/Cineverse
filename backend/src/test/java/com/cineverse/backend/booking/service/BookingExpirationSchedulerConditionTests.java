package com.cineverse.backend.booking.service;

import com.cineverse.backend.booking.repository.BookingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class BookingExpirationSchedulerConditionTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(SchedulerTestConfiguration.class);

    @Test
    void schedulerIsAbsentWhenDisabled() {
        assertSchedulerBean(false, "app.booking.expiration.enabled=false");
    }

    @Test
    void schedulerIsPresentWhenEnabled() {
        assertSchedulerBean(true, "app.booking.expiration.enabled=true");
    }

    @Test
    void schedulerIsPresentWhenPropertyIsMissing() {
        assertSchedulerBean(true);
    }

    private void assertSchedulerBean(boolean expected, String... propertyValues) {
        ApplicationContextRunner configuredRunner = contextRunner;
        if (propertyValues.length > 0) {
            configuredRunner = configuredRunner.withPropertyValues(propertyValues);
        }

        configuredRunner.run(context -> {
            assertThat(context.getStartupFailure()).isNull();
            assertThat(context.containsBean("bookingExpirationScheduler")).isEqualTo(expected);
        });
    }

    @Configuration(proxyBeanMethods = false)
    @ComponentScan(
            basePackageClasses = BookingExpirationScheduler.class,
            useDefaultFilters = false,
            includeFilters = @ComponentScan.Filter(
                    type = FilterType.ASSIGNABLE_TYPE,
                    classes = BookingExpirationScheduler.class))
    static class SchedulerTestConfiguration {

        @Bean
        BookingRepository bookingRepository() {
            return mock(BookingRepository.class);
        }

        @Bean
        BookingService bookingService() {
            return mock(BookingService.class);
        }
    }
}
