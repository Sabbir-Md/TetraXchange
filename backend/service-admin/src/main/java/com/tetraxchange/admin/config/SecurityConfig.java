
package com.tetraxchange.admin.config;

import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.interfaces.RSAPublicKey;
import java.util.Set;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${jwt.public-key-path}")
    private String publicKeyPath;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.audience}")
    private String audience;

    private static final Set<String> VALID_ROLES =
            Set.of("ADMIN", "BUYER", "SELLER");

    // ========================================
    // Load RSA Public Key
    // ========================================

    private RSAPublicKey loadPublicKey() throws Exception {

        try (InputStream inputStream =
                     Files.newInputStream(Path.of(publicKeyPath))) {

            RSAPublicKey publicKey =
                    RsaKeyConverters.x509().convert(inputStream);

            if (publicKey == null) {
                throw new IllegalStateException(
                        "Unable to load JWT RSA public key"
                );
            }

            return publicKey;
        }
    }

    // ========================================
    // JWT Decoder and Token Validation
    // ========================================

    @Bean
    public JwtDecoder jwtDecoder() throws Exception {

        NimbusJwtDecoder decoder =
                NimbusJwtDecoder
                        .withPublicKey(loadPublicKey())
                        .signatureAlgorithm(SignatureAlgorithm.RS256)
                        .build();

        OAuth2TokenValidator<Jwt> requiredClaims = jwt -> {

            String subject = jwt.getSubject();
            String role = jwt.getClaimAsString("role");

            boolean validSubject =
                    subject != null
                            && subject.matches("[1-9][0-9]*");

            if (validSubject) {
                try {
                    Long.parseLong(subject);
                } catch (NumberFormatException exception) {
                    validSubject = false;
                }
            }

            boolean validRole =
                    role != null
                            && VALID_ROLES.contains(role);

            boolean validExpiration =
                    jwt.getExpiresAt() != null;

            boolean validAudience =
                    jwt.getAudience() != null
                            && jwt.getAudience().contains(audience);

            if (validSubject
                    && validRole
                    && validExpiration
                    && validAudience) {

                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(
                            "invalid_token",
                            "Required JWT claims are invalid",
                            null
                    )
            );
        };

        OAuth2TokenValidator<Jwt> issuerValidator =
                JwtValidators.createDefaultWithIssuer(issuer);

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        issuerValidator,
                        requiredClaims
                )
        );

        return decoder;
    }

    // ========================================
    // JWT Role and Authority Conversion
    // ========================================

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        authenticationConverter.setPrincipalClaimName("sub");

        return authenticationConverter;
    }

    // ========================================
    // HTTP Security Configuration
    // ========================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter authenticationConverter
    ) throws Exception {

        return http

                // Stateless bearer-token REST API
                .csrf(csrf -> csrf.disable())

                // Disable HTTP session creation
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // Configure endpoint authorization
                .authorizeHttpRequests(auth -> auth

                        // Allow internal error dispatch
                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        // Public service health endpoint
                        .requestMatchers(
                                HttpMethod.GET,
                                "/actuator/health"
                        ).permitAll()

                        // Protect all other actuator endpoints
                        .requestMatchers(
                                "/actuator/**"
                        ).denyAll()

                        // Require administrator privileges
                        .anyRequest().hasRole("ADMIN")
                )

                // Configure JWT authentication
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        authenticationConverter
                                )
                        )
                )

                // Disable traditional authentication mechanisms
                .formLogin(form -> form.disable())

                .httpBasic(basic -> basic.disable())

                .logout(logout -> logout.disable())

                .requestCache(cache -> cache.disable())

                .build();
    }
}
