package ma.enset.inventoryservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Le décodeur est simulé : les tests n'ont pas besoin de Keycloak, mais passent par la vraie lecture des rôles. */
@SpringBootTest
@AutoConfigureMockMvc
class ProductSecurityTest {
    @Autowired
    MockMvc mvc;
    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void refusesRequestsWithoutToken() throws Exception {
        mvc.perform(get("/api/products")).andExpect(status().isUnauthorized());
    }

    @Test
    void userReadsOneProductButNotTheList() throws Exception {
        givenToken("USER");
        mvc.perform(get("/api/products").header("Authorization", "Bearer jeton")).andExpect(status().isForbidden());
        mvc.perform(get("/api/products/P01").header("Authorization", "Bearer jeton"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Ordinateur"));
        mvc.perform(get("/api/products/inconnu").header("Authorization", "Bearer jeton"))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminReadsTheList() throws Exception {
        givenToken("USER", "ADMIN");
        mvc.perform(get("/api/products").header("Authorization", "Bearer jeton"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
    }

    private void givenToken(String... roles) {
        when(jwtDecoder.decode("jeton")).thenReturn(Jwt.withTokenValue("jeton").header("alg", "RS256")
                .claim("preferred_username", "test").claim("realm_access", Map.of("roles", List.of(roles))).build());
    }
}
