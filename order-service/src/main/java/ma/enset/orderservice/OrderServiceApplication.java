package ma.enset.orderservice;

import ma.enset.orderservice.entities.Order;
import ma.enset.orderservice.entities.OrderItem;
import ma.enset.orderservice.entities.OrderState;
import ma.enset.orderservice.repository.OrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@SpringBootApplication
@EnableFeignClients
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner sampleOrders(OrderRepository repository) {
        return args -> repository.saveAll(List.of(
                new Order(LocalDate.now().minusDays(3), OrderState.CONFIRMED, List.of(
                        new OrderItem("P01", new BigDecimal("8500"), 1), new OrderItem("P02", new BigDecimal("1200"), 2))),
                new Order(LocalDate.now().minusDays(1), OrderState.PENDING, List.of(
                        new OrderItem("P03", new BigDecimal("4200"), 3))),
                new Order(LocalDate.now(), OrderState.PENDING, List.of(
                        new OrderItem("P02", new BigDecimal("1150"), 1), new OrderItem("P03", new BigDecimal("4100"), 1)))));
    }
}
