package com.smartserve.queue.entity;

import com.smartserve.common.entity.BaseEntity;
import com.smartserve.restaurant.entity.Restaurant;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Daily per-restaurant counter tracking the latest allocated queue serial number for a business date.
 */
@Entity
@Table(
        name = "queue_daily_counters",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_queue_counter_restaurant_date",
                        columnNames = {"restaurant_id", "business_date"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class QueueDailyCounter extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "restaurant_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_queue_counter_restaurant")
    )
    private Restaurant restaurant;

    @Column(name = "business_date", nullable = false)
    private LocalDate businessDate;

    @Column(name = "last_serial", nullable = false)
    private Integer lastSerial = 0;
}
