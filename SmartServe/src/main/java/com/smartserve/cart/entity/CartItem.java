package com.smartserve.cart.entity;

import com.smartserve.common.entity.BaseEntity;
import com.smartserve.menu.entity.MenuItem;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Line item inside a cart referencing a single menu item and quantity.
 */
@Entity
@Table(
        name = "cart_items",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_cart_item_cart_menu_item",
                        columnNames = {"cart_id", "menu_item_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class CartItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "cart_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_cart_item_cart")
    )
    private Cart cart;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "menu_item_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_cart_item_menu_item")
    )
    private MenuItem menuItem;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;
}
