package edu.capstone.authservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;

class AuthServiceTest {
    @Test
    void registerHashesPasswordWithBcryptAndLoginVerifiesHash() {
        var accounts = mock(AccountRepository.class);
        var encoder = new BCryptPasswordEncoder();
        var jwtEncoder = mock(JwtEncoder.class);
        when(jwtEncoder.encode(any())).thenReturn(Jwt.withTokenValue("tok")
                .header("alg", "HS256")
                .claim("sub", UUID.randomUUID().toString())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build());
        when(accounts.existsByEmailIgnoreCase("buyer@test.local")).thenReturn(false);
        when(accounts.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        var service = new AuthService(accounts, encoder, jwtEncoder);
        var token = service.register(new AuthRequests.Register(
                "buyer@test.local", "Secret123!", Role.RETAILER, "Buyer", "9000000000", "Addr"));
        assertEquals("tok", token.accessToken());

        var stored = new Account("buyer@test.local", encoder.encode("Secret123!"), Role.RETAILER, "Buyer", "9000000000", "Addr");
        assertNotEquals("Secret123!", stored.getPasswordHash());
        assertTrue(encoder.matches("Secret123!", stored.getPasswordHash()));

        when(accounts.findByEmailIgnoreCase("buyer@test.local")).thenReturn(Optional.of(stored));
        assertEquals("tok", service.login(new AuthRequests.Login("buyer@test.local", "Secret123!")).accessToken());
        assertThrows(AuthException.class, () -> service.login(new AuthRequests.Login("buyer@test.local", "Wrong!")));
    }
}
