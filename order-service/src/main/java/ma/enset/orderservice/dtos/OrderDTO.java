package ma.enset.orderservice.dtos;

import ma.enset.orderservice.clients.Product;
import ma.enset.orderservice.entities.OrderState;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OrderDTO(Long id, LocalDate date, OrderState state, BigDecimal total, List<Item> items) {

    public record Item(Product product, BigDecimal price, int quantity) {
    }
}
