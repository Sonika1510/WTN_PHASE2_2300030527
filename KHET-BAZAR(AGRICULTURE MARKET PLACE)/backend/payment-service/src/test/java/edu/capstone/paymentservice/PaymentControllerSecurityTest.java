package edu.capstone.paymentservice;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.SecurityContext;
import edu.capstone.security.ServiceSecurityAutoConfiguration;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
@AutoConfigureMockMvc
@Import({ServiceSecurityAutoConfiguration.class, PaymentControllerSecurityTest.TestBeans.class})
@ImportAutoConfiguration({SecurityAutoConfiguration.class, ServletWebSecurityAutoConfiguration.class})
@TestPropertySource(properties =
        "spring.security.oauth2.resourceserver.jwt.secret=payment-auth-test-secret-at-least-32-bytes")
class PaymentControllerSecurityTest {
    private static final String RETAILER_ID = "retailer-user";
    private static final String FARMER_ID = "farmer-user";
    private static final String TEST_SECRET = "payment-auth-test-secret-at-least-32-bytes";
    private static final NimbusJwtEncoder TOKEN_ENCODER = tokenEncoder();

    @Autowired MockMvc mvc;
    @Autowired PaymentService service;

    @BeforeEach
    void setUp() {
        reset(service);
        when(service.testMode()).thenReturn(new PaymentResponses.TestMode(true,
                "TEST MODE — simulated payments only",
                List.of(PaymentMethod.UPI, PaymentMethod.CARD, PaymentMethod.NET_BANKING),
                List.of(DemoOutcome.SUCCESS, DemoOutcome.FAILURE)));
    }

    @Test
    void anonymousAndForgedHeadersCannotReadTestMode() throws Exception {
        mvc.perform(get("/payments/test-mode")
                        .header("X-User-Id", RETAILER_ID)
                        .header("X-User-Role", "RETAILER"))
                .andExpect(status().isUnauthorized());

        verify(service, never()).testMode();
    }

    @Test
    void farmerCannotReadBuyerOnlyTestMode() throws Exception {
        mvc.perform(get("/payments/test-mode")
                        .header("Authorization", bearerToken(FARMER_ID, "FARMER"))
                        .header("X-User-Id", FARMER_ID)
                        .header("X-User-Role", "FARMER"))
                .andExpect(status().isForbidden());

        verify(service, never()).testMode();
    }

    @Test
    void retailerCanReadTestMode() throws Exception {
        mvc.perform(get("/payments/test-mode")
                        .header("Authorization", bearerToken(RETAILER_ID, "RETAILER"))
                        .header("X-User-Id", RETAILER_ID)
                        .header("X-User-Role", "RETAILER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.testMode").value(true))
                .andExpect(jsonPath("$.methods.length()").value(3));

        verify(service).testMode();
    }

    @Test
    void mismatchedIdentityOrRoleHeadersAreRejected() throws Exception {
        mvc.perform(get("/payments/test-mode")
                        .header("Authorization", bearerToken(RETAILER_ID, "RETAILER"))
                        .header("X-User-Id", FARMER_ID)
                        .header("X-User-Role", "RETAILER"))
                .andExpect(status().isForbidden());

        mvc.perform(get("/payments/test-mode")
                        .header("Authorization", bearerToken(RETAILER_ID, "RETAILER"))
                        .header("X-User-Id", RETAILER_ID)
                        .header("X-User-Role", "FARMER"))
                .andExpect(status().isForbidden());

        verify(service, never()).testMode();
    }

    private static String bearerToken(String userId, String role) {
        var now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .issuer("payment-service-test")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(60))
                .subject(userId)
                .claim("role", role)
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).keyId("payment-test").build();
        return "Bearer " + TOKEN_ENCODER.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private static NimbusJwtEncoder tokenEncoder() {
        var key = new OctetSequenceKey.Builder(TEST_SECRET.getBytes(StandardCharsets.UTF_8))
                .keyID("payment-test")
                .build();
        return new NimbusJwtEncoder(new ImmutableJWKSet<SecurityContext>(new JWKSet(key)));
    }

    @TestConfiguration
    static class TestBeans {
        @Bean
        @Primary
        PaymentService paymentService() {
            return org.mockito.Mockito.mock(PaymentService.class);
        }
    }
}
