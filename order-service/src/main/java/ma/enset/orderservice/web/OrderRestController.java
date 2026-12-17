package ma.enset.orderservice.web;

import lombok.RequiredArgsConstructor;
import ma.enset.orderservice.clients.InventoryRestClient;
import ma.enset.orderservice.clients.Product;
import ma.enset.orderservice.dtos.OrderDTO;
import ma.enset.orderservice.entities.Order;
import ma.enset.orderservice.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class OrderRestController {
    private final OrderRepository orderRepository;
    private final InventoryRestClient inventoryClient;

    @GetMapping
    public List<OrderDTO> orders() {
        // Chaque produit est demandé une seule fois, même s'il est dans plusieurs commandes
        Map<String, Product> products = new HashMap<>();
        return orderRepository.findAll().stream().map(order -> toDTO(order, products)).toList();
    }

    @GetMapping("/{id}")
    public OrderDTO order(@PathVariable Long id) {
        return orderRepository.findById(id).map(order -> toDTO(order, new HashMap<>()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable"));
    }

    private OrderDTO toDTO(Order order, Map<String, Product> products) {
        List<OrderDTO.Item> items = order.getItems().stream()
                .map(item -> new OrderDTO.Item(
                        products.computeIfAbsent(item.getProductId(), inventoryClient::findProductById),
                        item.getPrice(), item.getQuantity()))
                .toList();
        BigDecimal total = items.stream()
                .map(item -> item.price().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new OrderDTO(order.getId(), order.getDate(), order.getState(), total, items);
    }
}
