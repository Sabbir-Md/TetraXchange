package com.tetraxchange.notification.config;
import jakarta.servlet.DispatcherType;
import java.io.InputStream;
import java.nio.file.*;
import java.security.interfaces.RSAPublicKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
@Configuration
public class SecurityConfig {
 @Value("${jwt.public-key-path}") String keyPath;
 @Value("${jwt.issuer:tetraxchange-identity}") String issuer;
 @Value("${jwt.audience:tetraxchange-api}") String audience;
 @Bean JwtDecoder jwtDecoder() throws Exception {
  RSAPublicKey key; try(InputStream in=Files.newInputStream(Path.of(keyPath))){key=RsaKeyConverters.x509().convert(in);}
  NimbusJwtDecoder d=NimbusJwtDecoder.withPublicKey(key).signatureAlgorithm(SignatureAlgorithm.RS256).build();
  OAuth2TokenValidator<Jwt> audienceValidator=j->j.getAudience()!=null&&j.getAudience().contains(audience)?OAuth2TokenValidatorResult.success():OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","Invalid audience",null));
  d.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(issuer),audienceValidator)); return d;
 }
 @Bean JwtAuthenticationConverter jwtAuthenticationConverter(){
  JwtGrantedAuthoritiesConverter c=new JwtGrantedAuthoritiesConverter(); c.setAuthoritiesClaimName("role"); c.setAuthorityPrefix("ROLE_");
  JwtAuthenticationConverter x=new JwtAuthenticationConverter(); x.setJwtGrantedAuthoritiesConverter(c); return x;
 }
 @Bean SecurityFilterChain filterChain(HttpSecurity http)throws Exception{
  http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
    .requestMatchers(HttpMethod.POST,"/notifications/internal/events").permitAll()
    .requestMatchers("/notifications/admin/**").hasRole("ADMIN")
    .requestMatchers("/notifications/**").hasAnyRole("BUYER","SELLER","ADMIN").anyRequest().denyAll())
   .oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(jwtAuthenticationConverter())));
  return http.build();
 }
}