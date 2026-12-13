
package com.tetraxchange.identity.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;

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
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Set;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${jwt.private-key-path}")
    private String privateKeyPath;

    @Value("${jwt.public-key-path}")
    private String publicKeyPath;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.audience}")
    private String audience;

    private static final Set<String> VALID_ROLES =
            Set.of("ADMIN", "BUYER", "SELLER");

    // ========================================
    // Load RSA Private Key
    // ========================================

    private RSAPrivateKey loadPrivateKey() throws Exception {

        try (InputStream input =
                     Files.newInputStream(Path.of(privateKeyPath))) {

            return RsaKeyConverters.pkcs8().convert(input);
        }
    }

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
    // JWT Encoder
    // ========================================

    @Bean
    public JwtEncoder jwtEncoder() throws Exception {

        RSAPrivateKey privateKey = loadPrivateKey();
        RSAPublicKey publicKey = loadPublicKey();

        if (privateKey == null || publicKey == null) {

            throw new IllegalStateException(
                    "Unable to load RSA keys"
            );
        }

        if (!privateKey.getModulus()
                .equals(publicKey.getModulus())) {

            throw new IllegalStateException(
                    "RSA key pair does not match"
            );
        }

        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .build();

        return new NimbusJwtEncoder(
                new ImmutableJWKSet<>(
                        new JWKSet(rsaKey)
                )
        );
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

                String role =
                        jwt.getClaimAsString("role");

                boolean validIdentity =
                        identityId > 0;

                boolean validRole =
                        role != null
                                && VALID_ROLES.contains(role);

                boolean validExpiration =
                        jwt.getExpiresAt() != null;

                boolean validAudience =
                        jwt.getAudience() != null
                                && jwt.getAudience().contains(audience);

                if (validIdentity
                        && validRole
                        && validExpiration
                        && validAudience) {

                    return OAuth2TokenValidatorResult.success();
                }

            } catch (NumberFormatException ignored) {

                // Invalid identity ID.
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
    // JWT Role and Authority Conversion
    // ========================================

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authorities =
                new JwtGrantedAuthoritiesConverter();

        authorities.setAuthoritiesClaimName("role");

        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authorities
        );

        converter.setPrincipalClaimName("sub");

        return converter;
    }

    // ========================================
    // HTTP Security Configuration
    // ========================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter authenticationConverter
    ) throws Exception {

        http

                // Stateless bearer-token API
                .csrf(csrf -> csrf.disable())

                // Disable HTTP sessions
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // Endpoint authorization
                .authorizeHttpRequests(auth -> auth

                        // Allow internal error dispatches
                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        // Public authentication endpoints
                        .requestMatchers(
                                HttpMethod.POST,
                                "/identity/Register",
                                "/identity/Login"
                        ).permitAll()

                        // Administrative account endpoints
                        .requestMatchers(
                                "/identity/admin/**"
                        ).hasRole("ADMIN")

                        // Protected identity endpoints
                        .requestMatchers(
                                HttpMethod.GET,
                                "/identity/Find/*",
                                "/identity/Me"
                        ).authenticated()

                        // Protected account settings endpoints
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/identity/password",
                                "/identity/username"
                        ).authenticated()

                        // Deny all unspecified endpoints
                        .anyRequest().denyAll()
                )

                // JWT authentication and role conversion
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        authenticationConverter
                                )
                        )
                )

                // Disable traditional authentication
                .formLogin(form -> form.disable())

                .httpBasic(basic -> basic.disable())

                .logout(logout -> logout.disable())

                .requestCache(cache -> cache.disable());

        return http.build();
    }
}
