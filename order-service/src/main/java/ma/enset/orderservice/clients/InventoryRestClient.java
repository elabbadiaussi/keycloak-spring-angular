package ma.enset.orderservice.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service", url = "${inventory.url}")
public interface InventoryRestClient {

    @GetMapping("/api/products/{id}")
    Product findProductById(@PathVariable String id);
}
