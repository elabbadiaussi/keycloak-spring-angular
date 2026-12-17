package ma.enset.orderservice;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderSecurityTest {
    private static final Queue<String> receivedTokens = new ConcurrentLinkedQueue<>();
    private static HttpServer inventory;

    @Autowired
    MockMvc mvc;
    @MockitoBean
    JwtDecoder jwtDecoder;

    /** Faux inventory-service, qui note le jeton reçu. */
    @DynamicPropertySource
    static void inventory(DynamicPropertyRegistry registry) throws IOException {
        inventory = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        inventory.createContext("/", exchange -> {
            receivedTokens.add(String.valueOf(exchange.getRequestHeaders().getFirst("Authorization")));
            byte[] body = "{\"id\":\"P01\",\"name\":\"Ordinateur\"}".getBytes();
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        inventory.start();
        registry.add("inventory.url", () -> "http://localhost:" + inventory.getAddress().getPort());
    }

    @AfterAll
    static void stop() {
        inventory.stop(0);
    }

    @Test
    void refusesRequestsWithoutToken() throws Exception {
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
    }

    @Test
    void refusesUsersWithoutTheRole() throws Exception {
        givenToken("AUTRE");
        mvc.perform(get("/api/orders").header("Authorization", "Bearer jeton")).andExpect(status().isForbidden());
    }

    @Test
    void userReadsOrdersAndTheTokenIsForwarded() throws Exception {
        givenToken("USER");
        receivedTokens.clear();
        mvc.perform(get("/api/orders").header("Authorization", "Bearer jeton"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].total").value(10900.0))
                .andExpect(jsonPath("$[0].items[0].product.name").value("Ordinateur"));
        assertThat(receivedTokens).hasSize(3).containsOnly("Bearer jeton");
    }

    private void givenToken(String... roles) {
        when(jwtDecoder.decode("jeton")).thenReturn(Jwt.withTokenValue("jeton").header("alg", "RS256")
                .claim("preferred_username", "test").claim("realm_access", Map.of("roles", List.of(roles))).build());
    }
}
