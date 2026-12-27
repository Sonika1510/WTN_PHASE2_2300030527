package edu.capstone.authservice;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
   private final AccountRepository accounts;
   private final PasswordEncoder passwordEncoder;
   private final JwtEncoder jwtEncoder;

   public AuthService(AccountRepository accounts, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
      this.accounts = accounts;
      this.passwordEncoder = passwordEncoder;
      this.jwtEncoder = jwtEncoder;
   }

   @Transactional
   public AuthResponses.Token register(AuthRequests.Register request) {
      String email = request.email().trim().toLowerCase(Locale.ROOT);
      if (this.accounts.existsByEmailIgnoreCase(email)) {
         throw new AuthException(HttpStatus.CONFLICT, "Email is already registered");
      }

      Account account = (Account)this.accounts
         .save(
            new Account(
               email, this.passwordEncoder.encode(request.password()), request.role(), request.name().trim(), request.phone(), request.deliveryAddress()
            )
         );
      return this.tokenFor(account);
   }

   @Transactional(readOnly = true)
   public AuthResponses.Token login(AuthRequests.Login request) {
      Account account = this.accounts
         .findByEmailIgnoreCase(request.email().trim())
         .filter(found -> this.passwordEncoder.matches(request.password(), found.getPasswordHash()))
         .orElseThrow(() -> new AuthException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
      return this.tokenFor(account);
   }

   @Transactional(readOnly = true)
   public AuthResponses.Profile profile(UUID userId) {
      return AuthResponses.Profile.from(this.findAccount(userId));
   }

   @Transactional
   public AuthResponses.Profile updateProfile(UUID userId, AuthRequests.UpdateProfile request) {
      Account account = this.findAccount(userId);
      account.updateProfile(request.name().trim(), request.phone(), request.deliveryAddress());
      return AuthResponses.Profile.from(account);
   }

   private Account findAccount(UUID userId) {
      return (Account)this.accounts.findById(userId).orElseThrow(() -> new AuthException(HttpStatus.NOT_FOUND, "Account not found"));
   }

   private AuthResponses.Token tokenFor(Account account) {
      Instant now = Instant.now();
      String userId = account.getId().toString();
      JwtClaimsSet claims = JwtClaimsSet.builder()
         .issuer("agriculture-marketplace")
         .issuedAt(now)
         .expiresAt(now.plus(12L, ChronoUnit.HOURS))
         .subject(userId)
         .claim("userId", userId)
         .claim("role", account.getRole().name())
         .build();
      JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
      return new AuthResponses.Token(
         this.jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue(), "Bearer", account.getId(), account.getRole()
      );
   }
}
