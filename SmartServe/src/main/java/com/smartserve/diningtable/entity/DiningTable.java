package com.smartserve.diningtable.entity;

import com.smartserve.common.entity.BaseEntity;
import com.smartserve.restaurant.entity.Restaurant;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "dining_tables",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_restaurant_table_number",
                        columnNames = {"restaurant_id", "table_number"}
                ),
                @UniqueConstraint(
                        name = "uk_dining_table_qr_token",
                        columnNames = "qr_token"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class DiningTable extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "restaurant_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_dining_table_restaurant")
    )
    private Restaurant restaurant;

    @Column(name = "table_number", nullable = false, length = 20)
    private String tableNumber;

    @Column(name = "qr_token", nullable = false, length = 100)
    private String qrToken;

    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TableStatus status = TableStatus.AVAILABLE;
}
