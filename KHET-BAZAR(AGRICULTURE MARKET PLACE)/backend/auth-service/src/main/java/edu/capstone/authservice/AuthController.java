package edu.capstone.authservice;

import jakarta.validation.Valid;
import java.time.Duration;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
   private static final String ACCESS_COOKIE = "MANDI_ACCESS_TOKEN";
   private static final String XSRF_COOKIE = "XSRF-TOKEN";
   private final AuthService authService;
   private final boolean cookieSecure;

   public AuthController(AuthService authService, @Value("${app.auth.cookie-secure:false}") boolean cookieSecure) {
      this.authService = authService;
      this.cookieSecure = cookieSecure;
   }

   @PostMapping("/register")
   public ResponseEntity<AuthResponses.Token> register(@Valid @RequestBody AuthRequests.Register request,
         @RequestHeader(value = "X-Auth-Mode", required = false) String authMode) {
      return withSessionCookies(HttpStatus.CREATED, this.authService.register(request), authMode);
   }

   @PostMapping("/login")
   public ResponseEntity<AuthResponses.Token> login(@Valid @RequestBody AuthRequests.Login request,
         @RequestHeader(value = "X-Auth-Mode", required = false) String authMode) {
      return withSessionCookies(HttpStatus.OK, this.authService.login(request), authMode);
   }

   @PostMapping("/logout")
   @ResponseStatus(HttpStatus.NO_CONTENT)
   public ResponseEntity<Void> logout() {
      return ResponseEntity.noContent()
         .header(HttpHeaders.SET_COOKIE, cookie(ACCESS_COOKIE, "", true, Duration.ZERO).toString())
         .header(HttpHeaders.SET_COOKIE, cookie(XSRF_COOKIE, "", false, Duration.ZERO).toString())
         .build();
   }

   @GetMapping("/profile")
   public AuthResponses.Profile profile(@AuthenticationPrincipal Jwt jwt) {
      return this.authService.profile(UUID.fromString(jwt.getSubject()));
   }

   @PutMapping("/profile")
   public AuthResponses.Profile updateProfile(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AuthRequests.UpdateProfile request) {
      return this.authService.updateProfile(UUID.fromString(jwt.getSubject()), request);
   }

   private ResponseEntity<AuthResponses.Token> withSessionCookies(HttpStatus status, AuthResponses.Token token, String authMode) {
      var body = "cookie".equalsIgnoreCase(authMode)
         ? new AuthResponses.Token(null, token.tokenType(), token.userId(), token.role())
         : token;
      return ResponseEntity.status(status)
         .header(HttpHeaders.SET_COOKIE, cookie(ACCESS_COOKIE, token.accessToken(), true, Duration.ofHours(24)).toString())
         .header(HttpHeaders.SET_COOKIE, cookie(XSRF_COOKIE, UUID.randomUUID().toString(), false, Duration.ofHours(24)).toString())
         .body(body);
   }

   private ResponseCookie cookie(String name, String value, boolean httpOnly, Duration maxAge) {
      return ResponseCookie.from(name, value)
         .httpOnly(httpOnly)
         .secure(this.cookieSecure)
         .sameSite("Lax")
         .path("/")
         .maxAge(maxAge)
         .build();
   }
}
