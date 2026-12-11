package com.tetraxchange.auction.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class JwtConfig {

    @Value("${jwt.public-key-path}")
    private String publicKeyPath;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.audience}")
    private String audience;

    private RSAPublicKey loadPublicKey() throws Exception {

        try (InputStream input =
                     Files.newInputStream(Path.of(publicKeyPath))) {

            return RsaKeyConverters.x509().convert(input);
        }
    }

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
}