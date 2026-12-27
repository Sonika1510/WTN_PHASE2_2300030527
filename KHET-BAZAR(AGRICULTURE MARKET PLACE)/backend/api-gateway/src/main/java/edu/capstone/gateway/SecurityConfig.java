package edu.capstone.gateway;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity.CsrfSpec;
import org.springframework.security.config.web.server.ServerHttpSecurity.AuthorizeExchangeSpec.Access;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class SecurityConfig {
   private static final String ACCESS_COOKIE = "MANDI_ACCESS_TOKEN";
   private static final String XSRF_COOKIE = "XSRF-TOKEN";
   private static final String XSRF_HEADER = "X-XSRF-TOKEN";
   private static final List<HttpMethod> SAFE_METHODS = List.of(HttpMethod.GET, HttpMethod.HEAD, HttpMethod.OPTIONS);

   @Bean
   ReactiveJwtDecoder jwtDecoder(@Value("${spring.security.oauth2.resourceserver.jwt.secret}") String secret) {
      SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
      return NimbusReactiveJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
   }

   @Bean
   CorsConfigurationSource corsConfigurationSource() {
      CorsConfiguration configuration = new CorsConfiguration();
      configuration.setAllowedOrigins(List.of("http://localhost:5173"));
      configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
      configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", XSRF_HEADER, "X-Auth-Mode"));
      configuration.setAllowCredentials(true);
      UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
      source.registerCorsConfiguration("/**", configuration);
      return source;
   }

   @Bean
   SecurityWebFilterChain security(ServerHttpSecurity http, CorsConfigurationSource cors, ObjectMapper objectMapper) {
      return http.csrf(CsrfSpec::disable)
         .cors(corsSpec -> corsSpec.configurationSource(cors))
         .addFilterBefore(cookieCsrfFilter(objectMapper), SecurityWebFiltersOrder.AUTHENTICATION)
         .exceptionHandling(
            errors -> errors.authenticationEntryPoint(
                  (exchange, exception) -> this.writeError(exchange, objectMapper, HttpStatus.UNAUTHORIZED, "Authentication required")
               )
               .accessDeniedHandler((exchange, exception) -> this.writeError(exchange, objectMapper, HttpStatus.FORBIDDEN, "Access denied"))
         )
         .authorizeExchange(
            exchanges -> ((Access)((Access)exchanges.pathMatchers(HttpMethod.POST, new String[]{"/api/auth/register", "/api/auth/login", "/api/auth/logout"}))
                  .permitAll()
                  .pathMatchers(HttpMethod.GET, "/api/products/mine").authenticated()
                  .pathMatchers(HttpMethod.GET, new String[]{"/api/products", "/api/products/**"}))
               .permitAll()
               .anyExchange()
               .authenticated()
         )
         .oauth2ResourceServer(oauth -> oauth.bearerTokenConverter(cookieOrHeaderBearerConverter()).jwt(jwt -> {}))
         .build();
   }

   private ServerAuthenticationConverter cookieOrHeaderBearerConverter() {
      return exchange -> {
         String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
         if (auth != null && auth.startsWith("Bearer ")) {
            return Mono.just(new BearerTokenAuthenticationToken(auth.substring(7)));
         }
         String path = exchange.getRequest().getURI().getPath();
         if ((HttpMethod.GET.equals(exchange.getRequest().getMethod()) && path.startsWith("/api/products") && !"/api/products/mine".equals(path)) || "/api/auth/login".equals(path)
               || "/api/auth/register".equals(path) || "/api/auth/logout".equals(path)) {
            return Mono.empty();
         }
         HttpCookie cookie = exchange.getRequest().getCookies().getFirst(ACCESS_COOKIE);
         if (cookie != null && !cookie.getValue().isBlank()) {
            return Mono.just(new BearerTokenAuthenticationToken(cookie.getValue()));
         }
         return Mono.empty();
      };
   }

   private WebFilter cookieCsrfFilter(ObjectMapper objectMapper) {
      return (exchange, chain) -> {
         ServerHttpRequest request = exchange.getRequest();
         HttpMethod method = request.getMethod();
         String path = request.getURI().getPath();
         if (SAFE_METHODS.contains(method)
               || "/api/auth/login".equals(path)
               || "/api/auth/register".equals(path)
               || "/api/auth/logout".equals(path)) {
            return chain.filter(exchange);
         }
         String auth = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
         if (auth != null && auth.startsWith("Bearer ")) {
            return chain.filter(exchange);
         }
         HttpCookie accessCookie = request.getCookies().getFirst(ACCESS_COOKIE);
         if (accessCookie == null || accessCookie.getValue().isBlank()) {
            return chain.filter(exchange);
         }
         HttpCookie xsrfCookie = request.getCookies().getFirst(XSRF_COOKIE);
         String xsrfHeader = request.getHeaders().getFirst(XSRF_HEADER);
         if (xsrfCookie == null || xsrfCookie.getValue().isBlank() || !Objects.equals(xsrfCookie.getValue(), xsrfHeader)) {
            return this.writeError(exchange, objectMapper, HttpStatus.FORBIDDEN, "Invalid or missing CSRF token");
         }
         return chain.filter(exchange);
      };
   }

   private Mono<Void> writeError(ServerWebExchange exchange, ObjectMapper objectMapper, HttpStatus status, String message) {
      ServerHttpResponse response = exchange.getResponse();
      response.setStatusCode(status);
      response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
      byte[] body = objectMapper.writeValueAsBytes(
         new SecurityConfig.GatewayError(OffsetDateTime.now(), status.value(), message, exchange.getRequest().getURI().getPath(), Map.of())
      );
      return response.writeWith(Mono.just(response.bufferFactory().wrap(body)));
   }

   @Bean
   GlobalFilter userHeaders() {
      return (exchange, chain) -> exchange.getPrincipal().flatMap(principal -> {
         ServerHttpRequest request = exchange.getRequest().mutate().headers(headers -> {
            removeClientUserHeaders(headers);
            if (principal instanceof JwtAuthenticationToken authentication) {
               Jwt jwt = (Jwt)authentication.getToken();
               headers.set("X-User-Id", jwt.getSubject());
               headers.set("X-User-Role", String.valueOf(jwt.getClaims().get("role")));
               if (!headers.containsHeader(HttpHeaders.AUTHORIZATION)) {
                  headers.setBearerAuth(jwt.getTokenValue());
               }
            }
         }).build();
         return chain.filter(exchange.mutate().request(request).build());
      }).switchIfEmpty(chain.filter(exchange.mutate().request(exchange.getRequest().mutate().headers(SecurityConfig::removeClientUserHeaders).build()).build()));
   }

   private static void removeClientUserHeaders(HttpHeaders headers) {
      List<String> names = headers.toSingleValueMap().keySet().stream().filter(name -> name.toLowerCase(Locale.ROOT).startsWith("x-user-")).toList();
      names.forEach(headers::remove);
   }

   private record GatewayError(OffsetDateTime timestamp, int status, String message, String path, Map<String, String> fieldErrors) {
   }
}
