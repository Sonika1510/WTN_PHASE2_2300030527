package edu.capstone.authservice;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Map;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer.AuthorizedUrl;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class AuthSecurityConfig {
   @Bean
   PasswordEncoder passwordEncoder() {
      return new BCryptPasswordEncoder();
   }

   @Bean
   SecretKeySpec jwtSecretKey(@Value("${spring.security.oauth2.resourceserver.jwt.secret}") String secret) {
      return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
   }

   @Bean
   JwtEncoder jwtEncoder(SecretKeySpec jwtSecretKey) {
      return new NimbusJwtEncoder(new ImmutableSecret(jwtSecretKey));
   }

   @Bean
   JwtDecoder jwtDecoder(SecretKeySpec jwtSecretKey) {
      return NimbusJwtDecoder.withSecretKey(jwtSecretKey).macAlgorithm(MacAlgorithm.HS256).build();
   }

   @Bean
   SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectMapper objectMapper) throws Exception {
      return (SecurityFilterChain)http.csrf(csrf -> csrf.disable())
         .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
         .authorizeHttpRequests(
            auth -> ((AuthorizedUrl)((AuthorizedUrl)auth.requestMatchers(new String[]{"/auth/register", "/auth/login", "/auth/logout", "/actuator/health"})).permitAll().anyRequest())
               .authenticated()
         )
         .exceptionHandling(
            errors -> errors.authenticationEntryPoint(
               (request, response, exception) -> {
                  response.setStatus(401);
                  response.setContentType("application/json");
                  objectMapper.writeValue(
                     response.getOutputStream(),
                     new ApiExceptionHandler.ApiError(OffsetDateTime.now(), 401, "Authentication required", request.getRequestURI(), Map.of())
                  );
               }
            )
         )
         .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()))
         .build();
   }
}
