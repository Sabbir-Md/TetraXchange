package com.tetraxchange.moderation.config;

import jakarta.servlet.DispatcherType;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.interfaces.RSAPublicKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

 @Value("${jwt.public-key-path}")
 private String keyPath;

 @Value("${jwt.issuer:tetraxchange-identity}")
 private String issuer;

 @Value("${jwt.audience:tetraxchange-api}")
 private String audience;

 @Bean
 JwtDecoder jwtDecoder() throws Exception {

  RSAPublicKey key;

  try (InputStream in = Files.newInputStream(Path.of(keyPath))) {
   key = RsaKeyConverters.x509().convert(in);
  }

  NimbusJwtDecoder decoder = NimbusJwtDecoder
          .withPublicKey(key)
          .signatureAlgorithm(SignatureAlgorithm.RS256)
          .build();

  OAuth2TokenValidator<Jwt> audienceValidator = jwt ->
          jwt.getAudience() != null
                  && jwt.getAudience().contains(audience)
                  ? OAuth2TokenValidatorResult.success()
                  : OAuth2TokenValidatorResult.failure(
                  new OAuth2Error(
                          "invalid_token",
                          "Invalid audience",
                          null
                  )
          );

  decoder.setJwtValidator(
          new DelegatingOAuth2TokenValidator<>(
                  JwtValidators.createDefaultWithIssuer(issuer),
                  audienceValidator
          )
  );

  return decoder;
 }

 @Bean
 JwtAuthenticationConverter converter() {

  JwtGrantedAuthoritiesConverter authorities =
          new JwtGrantedAuthoritiesConverter();

  authorities.setAuthoritiesClaimName("role");
  authorities.setAuthorityPrefix("ROLE_");

  JwtAuthenticationConverter converter =
          new JwtAuthenticationConverter();

  converter.setJwtGrantedAuthoritiesConverter(authorities);

  return converter;
 }

 @Bean
 SecurityFilterChain chain(HttpSecurity http) throws Exception {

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

                  .requestMatchers(
                          HttpMethod.GET,
                          "/actuator/health"
                  ).permitAll()

                  .requestMatchers(
                          "/moderation/Admin",
                          "/moderation/Admin/**"
                  ).hasRole("ADMIN")

                  .requestMatchers(
                          "/moderation/**"
                  ).hasAnyRole("BUYER", "SELLER", "ADMIN")

                  .anyRequest().denyAll()
          )

          .oauth2ResourceServer(oauth ->
                  oauth.jwt(jwt ->
                          jwt.jwtAuthenticationConverter(converter())
                  )
          );

  return http.build();
 }
}