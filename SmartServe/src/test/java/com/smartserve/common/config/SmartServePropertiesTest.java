package com.smartserve.common.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SmartServePropertiesTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }

    @Test
    void defaultsAreValid() {
        SmartServeProperties properties = new SmartServeProperties();

        Set<ConstraintViolation<SmartServeProperties>> violations = validator.validate(properties);

        assertThat(violations).isEmpty();
        assertThat(properties.getRestaurant().getDefaultTimezone()).isEqualTo("Asia/Dhaka");
        assertThat(properties.getRestaurant().getDefaultQueuePrefix()).isEqualTo("A");
    }

    @Test
    void rejectsInvalidTimezoneId() {
        SmartServeProperties properties = new SmartServeProperties();
        properties.getRestaurant().setDefaultTimezone("Invalid/Timezone");

        Set<ConstraintViolation<SmartServeProperties>> violations = validator.validate(properties);

        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains("smartserve.restaurant.default-timezone must be a valid IANA time zone ID");
    }

    @Test
    void rejectsBlankTimezoneAndPrefix() {
        SmartServeProperties properties = new SmartServeProperties();
        properties.getRestaurant().setDefaultTimezone("  ");
        properties.getRestaurant().setDefaultQueuePrefix("");

        Set<ConstraintViolation<SmartServeProperties>> violations = validator.validate(properties);

        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .containsExactlyInAnyOrder(
                        "smartserve.restaurant.default-timezone must not be blank",
                        "smartserve.restaurant.default-queue-prefix must not be blank"
                );
    }
}
