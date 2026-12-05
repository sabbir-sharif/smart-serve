package com.smartserve;

import com.smartserve.cart.entity.Cart;
import com.smartserve.cart.entity.CartItem;
import com.smartserve.diningtable.entity.DiningTable;
import com.smartserve.menu.entity.MenuCategory;
import com.smartserve.menu.entity.MenuItem;
import com.smartserve.order.entity.Order;
import com.smartserve.order.entity.OrderItem;
import com.smartserve.order.entity.OrderStatusHistory;
import com.smartserve.payment.entity.Payment;
import com.smartserve.queue.entity.QueueDailyCounter;
import com.smartserve.restaurant.entity.Restaurant;
import com.smartserve.user.entity.Role;
import com.smartserve.user.entity.User;
import jakarta.persistence.*;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EntityMappingConsistencyTest {

    private static final List<Class<?>> ALL_ENTITIES = List.of(
            Restaurant.class,
            Role.class,
            User.class,
            DiningTable.class,
            MenuCategory.class,
            MenuItem.class,
            Cart.class,
            CartItem.class,
            Order.class,
            OrderItem.class,
            OrderStatusHistory.class,
            QueueDailyCounter.class,
            Payment.class
    );

    @Test
    void allThirteenEntitiesHaveValidJpaConventions() {
        assertThat(ALL_ENTITIES).hasSize(13);

        for (Class<?> entityClass : ALL_ENTITIES) {
            assertThat(entityClass.isAnnotationPresent(Entity.class))
                    .as("%s should be annotated with @Entity", entityClass.getSimpleName())
                    .isTrue();

            Table table = entityClass.getAnnotation(Table.class);
            assertThat(table)
                    .as("%s should define @Table", entityClass.getSimpleName())
                    .isNotNull();
            assertThat(table.name()).isNotBlank();

            boolean hasLongId = false;
            for (Field field : entityClass.getDeclaredFields()) {
                if (field.isAnnotationPresent(Id.class)) {
                    hasLongId = field.getType().equals(Long.class);
                }
                if (field.isAnnotationPresent(ManyToOne.class)) {
                    ManyToOne manyToOne = field.getAnnotation(ManyToOne.class);
                    assertThat(manyToOne.fetch())
                            .as("%s.%s should use FetchType.LAZY", entityClass.getSimpleName(), field.getName())
                            .isEqualTo(FetchType.LAZY);
                    assertThat(manyToOne.cascade())
                            .as("%s.%s should not use CascadeType", entityClass.getSimpleName(), field.getName())
                            .isEmpty();
                    assertThat(field.isAnnotationPresent(JoinColumn.class))
                            .as("%s.%s should declare @JoinColumn", entityClass.getSimpleName(), field.getName())
                            .isTrue();
                }
                if (field.getType().isEnum()) {
                    Enumerated enumerated = field.getAnnotation(Enumerated.class);
                    assertThat(enumerated)
                            .as("%s.%s enum should declare @Enumerated", entityClass.getSimpleName(), field.getName())
                            .isNotNull();
                    assertThat(enumerated.value())
                            .as("%s.%s should use EnumType.STRING", entityClass.getSimpleName(), field.getName())
                            .isEqualTo(EnumType.STRING);
                }
                if (field.getType().equals(Double.class) || field.getType().equals(double.class)
                        || field.getType().equals(Float.class) || field.getType().equals(float.class)) {
                    throw new AssertionError("Floating-point type used in " + entityClass.getSimpleName() + "." + field.getName());
                }
                if (field.getType().equals(BigDecimal.class)) {
                    Column column = field.getAnnotation(Column.class);
                    assertThat(column).isNotNull();
                    assertThat(column.precision()).isGreaterThan(0);
                    assertThat(column.scale()).isEqualTo(2);
                }
            }

            assertThat(hasLongId)
                    .as("%s should have a Long @Id field", entityClass.getSimpleName())
                    .isTrue();
        }
    }
}
