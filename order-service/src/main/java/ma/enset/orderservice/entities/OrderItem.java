package ma.enset.orderservice.entities;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Le prix est celui du jour de la commande. Le produit, lui, appartient à inventory-service. */
@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    private String productId;
    private BigDecimal price;
    private int quantity;
}
