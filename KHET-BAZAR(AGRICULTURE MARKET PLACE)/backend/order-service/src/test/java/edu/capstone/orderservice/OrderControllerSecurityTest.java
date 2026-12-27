package edu.capstone.orderservice;

import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import edu.capstone.security.ServiceSecurityAutoConfiguration;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc
@Import({ServiceSecurityAutoConfiguration.class, OrderControllerSecurityTest.TestBeans.class})
@ImportAutoConfiguration(ServletWebSecurityAutoConfiguration.class)
@TestPropertySource(properties =
        "spring.security.oauth2.resourceserver.jwt.secret=order-auth-test-secret-at-least-32-bytes")
class OrderControllerSecurityTest {
    private static final String RETAILER_ID = "10000000-0000-0000-0000-000000000001";
    private static final String FARMER_ID = "20000000-0000-0000-0000-000000000002";
    private static final String TEST_SECRET = "order-auth-test-secret-at-least-32-bytes";

    @Autowired MockMvc mvc;
    @Autowired OrderService service;

    @BeforeEach
    void setUp() {
        reset(service);
        when(service.checkout(any(UUID.class), anyString())).thenReturn(List.of());
    }

    @Test
    void anonymousAndHeaderOnlyRequestsAreRejected() throws Exception {
        mvc.perform(post("/orders/checkout")
                        .header("X-User-Id", RETAILER_ID)
                        .header("X-User-Role", "RETAILER"))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/orders")
                        .header("X-User-Id", RETAILER_ID)
                        .header("X-User-Role", "RETAILER"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    @Test
    void mismatchedIdentityHeadersAreRejected() throws Exception {
        mvc.perform(post("/orders/checkout")
                        .header("Authorization", bearerToken(RETAILER_ID, "RETAILER"))
                        .header("X-User-Id", FARMER_ID)
                        .header("X-User-Role", "RETAILER"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/orders/checkout")
                        .header("Authorization", bearerToken(RETAILER_ID, "RETAILER"))
                        .header("X-User-Id", RETAILER_ID)
                        .header("X-User-Role", "FARMER"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(service);
    }

    @Test
    void retailerCanUseBuyerCheckoutAndFarmerCannot() throws Exception {
        mvc.perform(post("/orders/checkout")
                        .header("Authorization", bearerToken(RETAILER_ID, "RETAILER"))
                        .header("X-User-Id", RETAILER_ID)
                        .header("X-User-Role", "RETAILER"))
                .andExpect(status().isOk());

        mvc.perform(post("/orders/checkout")
                        .header("Authorization", bearerToken(FARMER_ID, "FARMER"))
                        .header("X-User-Id", FARMER_ID)
                        .header("X-User-Role", "FARMER"))
                .andExpect(status().isForbidden());

        verify(service).checkout(UUID.fromString(RETAILER_ID), "RETAILER");
    }

    @Test
    void cancellationStatusAndReportsEnforceRoleAndIdentity() throws Exception {
        UUID orderId = UUID.randomUUID();

        mvc.perform(post("/orders/" + orderId + "/cancel")
                        .header("Authorization", bearerToken(RETAILER_ID, "RETAILER"))
                        .header("X-User-Id", RETAILER_ID)
                        .header("X-User-Role", "RETAILER"))
                .andExpect(status().isOk());

        mvc.perform(post("/orders/" + orderId + "/cancel")
                        .header("Authorization", bearerToken(FARMER_ID, "FARMER"))
                        .header("X-User-Id", FARMER_ID)
                        .header("X-User-Role", "FARMER"))
                .andExpect(status().isForbidden());

        mvc.perform(put("/orders/" + orderId + "/status")
                        .param("status", "PACKED")
                        .header("Authorization", bearerToken(RETAILER_ID, "RETAILER"))
                        .header("X-User-Id", RETAILER_ID)
                        .header("X-User-Role", "RETAILER"))
                .andExpect(status().isForbidden());

        mvc.perform(put("/orders/" + orderId + "/status")
                        .param("status", "PACKED")
                        .header("Authorization", bearerToken(FARMER_ID, "FARMER"))
                        .header("X-User-Id", FARMER_ID)
                        .header("X-User-Role", "FARMER"))
                .andExpect(status().isOk());

        mvc.perform(get("/orders/farmer/reports")
                        .header("Authorization", bearerToken(RETAILER_ID, "RETAILER"))
                        .header("X-User-Id", RETAILER_ID)
                        .header("X-User-Role", "RETAILER"))
                .andExpect(status().isForbidden());

        mvc.perform(get("/orders/farmer/reports")
                        .header("Authorization", bearerToken(FARMER_ID, "FARMER"))
                        .header("X-User-Id", FARMER_ID)
                        .header("X-User-Role", "FARMER"))
                .andExpect(status().isOk());

        verify(service).buyerCancel(orderId, UUID.fromString(RETAILER_ID));
        verify(service).farmerStatus(orderId, UUID.fromString(FARMER_ID), OrderStatus.PACKED);
        verify(service).report(UUID.fromString(FARMER_ID));
    }

    private static String bearerToken(String userId, String role) throws Exception {
        var claims = new JWTClaimsSet.Builder()
                .subject(userId)
                .claim("role", role)
                .issueTime(Date.from(Instant.now()))
                .expirationTime(Date.from(Instant.now().plusSeconds(60)))
                .build();
        var signed = new SignedJWT(new JWSHeader(com.nimbusds.jose.JWSAlgorithm.HS256), claims);
        signed.sign(new MACSigner(TEST_SECRET));
        return "Bearer " + signed.serialize();
    }

    @TestConfiguration
    static class TestBeans {
        @Bean
        @Primary
        OrderService orderService() {
            return org.mockito.Mockito.mock(OrderService.class);
        }
    }
}
