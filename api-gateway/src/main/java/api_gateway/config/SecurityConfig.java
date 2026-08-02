package api_gateway.config;

import api_gateway.enums.Role;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.ReactiveAuthenticationManagerAdapter;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    public static final String API_ORDER = "/api/v1/order/**";
    public static final String API_PRODUCT = "/api/v1/product/**";
    public static final String API_INVENTORY = "/api/v1/inventory/**";

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity httpSecurity) {
        httpSecurity.csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(authorizeExchangeSpec -> authorizeExchangeSpec
                        .pathMatchers(HttpMethod.GET, API_PRODUCT).permitAll()
                        .pathMatchers(HttpMethod.GET, API_INVENTORY).permitAll()
                        .pathMatchers(API_PRODUCT).hasRole(Role.ADMIN.name())
                        .pathMatchers(API_INVENTORY).hasRole(Role.ADMIN.name())


                        .pathMatchers(HttpMethod.POST, "/api/v1/order").hasRole(Role.USER.name())

                        .pathMatchers(HttpMethod.GET, API_ORDER).hasAnyRole(Role.ADMIN.name(), Role.USER.name())
                        .pathMatchers(HttpMethod.DELETE, API_ORDER).hasRole(Role.ADMIN.name())
                        .pathMatchers(HttpMethod.PUT, API_ORDER).hasRole(Role.ADMIN.name())
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer( oauth2 -> oauth2
                        .jwt( jwt -> jwt.jwtAuthenticationConverter(reactiveJwtAuthenticationConverterAdapter()))

                );
        return httpSecurity.build();
    }

    private ReactiveJwtAuthenticationConverterAdapter reactiveJwtAuthenticationConverterAdapter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = (Map<String, Object>) jwt.getClaims().get("realm_access");
            if (realmAccess == null || realmAccess.isEmpty()) {
                return Collections.emptyList();

            }
            Collection<String> roles = (Collection<String>) realmAccess.get("roles");
            return roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .collect(Collectors.toList());
        });

        return new ReactiveJwtAuthenticationConverterAdapter(converter);

    }
}
