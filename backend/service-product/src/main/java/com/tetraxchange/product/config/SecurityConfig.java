package com.tetraxchange.product.config;

import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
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
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;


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

    // ========================================
    // Load RSA Public Key
    // ========================================

    private RSAPublicKey loadPublicKey() throws Exception {

        try (InputStream input =
                     Files.newInputStream(Path.of(publicKeyPath))) {

            return RsaKeyConverters.x509().convert(input);
        }
    }

    // ========================================
    // JWT Decoder
    // ========================================

    @Bean
    public JwtDecoder jwtDecoder() throws Exception {

        RSAPublicKey publicKey = loadPublicKey();

        if (publicKey == null) {

            throw new IllegalStateException(
                    "Unable to load RSA public key"
            );
        }

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withPublicKey(publicKey)
                .signatureAlgorithm(SignatureAlgorithm.RS256)
                .build();

        OAuth2TokenValidator<Jwt> claimsValidator = jwt -> {

            try {

                int identityId =
                        Integer.parseInt(jwt.getSubject());

                String username =
                        jwt.getClaimAsString("username");

                String email =
                        jwt.getClaimAsString("email");

                String role =
                        jwt.getClaimAsString("role");

                boolean validRole =
                        "BUYER".equals(role)
                                || "SELLER".equals(role)
                                || "ADMIN".equals(role);

                if (identityId > 0
                        && jwt.getExpiresAt() != null
                        && jwt.getAudience() != null
                        && jwt.getAudience().contains(audience)
                        && username != null
                        && !username.isBlank()
                        && username.length() <= 50
                        && email != null
                        && !email.isBlank()
                        && email.length() <= 254
                        && validRole) {

                    return OAuth2TokenValidatorResult.success();
                }

            } catch (IllegalArgumentException ignored) {
                // Invalid token claims.
            }

            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(
                            "invalid_token",
                            "Invalid required token claims",
                            null
                    )
            );
        };

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        JwtValidators.createDefaultWithIssuer(issuer),
                        claimsValidator
                )
        );

        return decoder;
    }

    // ========================================
    // JWT Role Conversion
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

        return authenticationConverter;
    }

    // ========================================
    // HTTP Security Configuration
    // ========================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        // Administrative product management
                        .requestMatchers("/product/admin/**")
                        .hasRole("ADMIN")

                        // Seller-specific listings
                        .requestMatchers(
                                HttpMethod.GET,
                                "/product/MyListings"
                        ).hasRole("SELLER")

                        // Public product endpoints
                        .requestMatchers(
                                HttpMethod.GET,
                                "/product",
                                "/product/FindAll",
                                "/product/Find/*",
                                "/product/*"
                        ).permitAll()

                        // Create product
                        .requestMatchers(
                                HttpMethod.POST,
                                "/product"
                        ).hasRole("SELLER")

                        // Update product
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/product/*"
                        ).hasRole("SELLER")

                        // Delete product
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/product/*"
                        ).hasRole("SELLER")

                        // Deny unspecified endpoints
                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                )

                .formLogin(form -> form.disable())

                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}