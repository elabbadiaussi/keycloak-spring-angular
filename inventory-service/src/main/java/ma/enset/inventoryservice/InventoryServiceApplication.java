package ma.enset.inventoryservice;

import ma.enset.inventoryservice.entities.Product;
import ma.enset.inventoryservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.util.List;

@SpringBootApplication
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner sampleProducts(ProductRepository repository) {
        return args -> repository.saveAll(List.of(
                new Product("P01", "Ordinateur", new BigDecimal("8500"), 5),
                new Product("P02", "Imprimante", new BigDecimal("1200"), 10),
                new Product("P03", "Smartphone", new BigDecimal("4200"), 34)));
    }
}
