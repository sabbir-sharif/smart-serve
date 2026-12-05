package com.smartserve.order.entity;

import com.smartserve.common.entity.BaseEntity;
import com.smartserve.common.enums.OrderType;
import com.smartserve.diningtable.entity.DiningTable;
import com.smartserve.restaurant.entity.Restaurant;
import com.smartserve.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Customer order containing permanent identity, daily queue metadata, fulfillment type, and total amount.
 */
@Entity
@Table(
        name = "orders",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_order_number",
                        columnNames = "order_number"
                ),
                @UniqueConstraint(
                        name = "uk_order_restaurant_date_serial",
                        columnNames = {"restaurant_id", "queue_business_date", "queue_serial"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Order extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "restaurant_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_order_restaurant")
    )
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "customer_id",
            foreignKey = @ForeignKey(name = "fk_order_customer")
    )
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "dining_table_id",
            foreignKey = @ForeignKey(name = "fk_order_dining_table")
    )
    private DiningTable diningTable;

    @Column(name = "order_number", nullable = false, length = 30)
    private String orderNumber;

    @Column(name = "queue_serial", length = 20)
    private String queueSerial;

    @Column(name = "queue_business_date")
    private LocalDate queueBusinessDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false, length = 20)
    private OrderType orderType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PLACED;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "notes", length = 500)
    private String notes;
}
