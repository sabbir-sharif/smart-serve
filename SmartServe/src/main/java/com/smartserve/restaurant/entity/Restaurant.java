package com.smartserve.restaurant.entity;

import com.smartserve.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "restaurants",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_restaurant_name",
                        columnNames = "name"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Restaurant extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(length = 255)
    private String address;

    @Column(nullable = false, length = 50)
    private String timezone = "Asia/Dhaka";

    @Column(nullable = false, length = 10)
    private String queuePrefix = "A";

    @Column(nullable = false)
    private boolean active = true;
}

