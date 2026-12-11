package com.smartserve;

import com.smartserve.restaurant.entity.Restaurant;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FlywayMigrationAndConstraintTest {

    private static final List<String> REQUIRED_TABLES = List.of(
            "restaurants", "roles", "users", "dining_tables",
            "menu_categories", "menu_items", "carts", "cart_items",
            "orders", "order_items", "order_status_history",
            "queue_daily_counters", "payments"
    );

    @Test
    void baselineAndUniqueNameMigrationsExistAndMatchConstraints() throws Exception {
        ClassPathResource v1 = new ClassPathResource("db/migration/V1__baseline_schema.sql");
        ClassPathResource v2 = new ClassPathResource("db/migration/V2__add_restaurant_name_unique.sql");

        assertThat(v1.exists()).isTrue();
        assertThat(v2.exists()).isTrue();

        String v1Sql = new String(v1.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        String v2Sql = new String(v2.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        for (String table : REQUIRED_TABLES) {
            assertThat(v1Sql).contains("CREATE TABLE IF NOT EXISTS " + table);
        }
        assertThat(v2Sql).contains("uk_restaurant_name");

        Table restaurantTable = Restaurant.class.getAnnotation(Table.class);
        assertThat(restaurantTable.uniqueConstraints())
                .extracting(UniqueConstraint::name)
                .contains("uk_restaurant_name");
    }
}
