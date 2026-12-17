package com.pedroferrari.rhfolha.seguranca;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

/**
 * API stateless protegida por JWT. Papéis: RH (lê e escreve) e CONSULTA (só lê).
 * CSRF fica desligado de propósito: não há sessão nem cookie, o token vai no cabeçalho Authorization.
 */
@Configuration
@EnableWebSecurity
public class SegurancaConfig {

    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/api/auth/login", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("RH", "CONSULTA")
                        .requestMatchers("/api/**").hasRole("RH")
                        .anyRequest().denyAll())
                .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(conversorDePapeis())))
                .headers(h -> h.contentTypeOptions(Customizer.withDefaults()));
        return http.build();
    }

    @Bean
    PasswordEncoder codificadorDeSenha() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService usuarios(SegurancaProperties props, PasswordEncoder codificador) {
        return new InMemoryUserDetailsManager(
                User.withUsername(props.usuarioRh()).password(codificador.encode(props.senhaRh())).roles("RH").build(),
                User.withUsername(props.usuarioConsulta()).password(codificador.encode(props.senhaConsulta())).roles("CONSULTA").build());
    }

    @Bean
    AuthenticationManager gerenteDeAutenticacao(UserDetailsService usuarios, PasswordEncoder codificador) {
        var provedor = new DaoAuthenticationProvider(usuarios);
        provedor.setPasswordEncoder(codificador);
        return new ProviderManager(provedor);
    }

    @Bean
    JwtEncoder codificadorJwt(SegurancaProperties props) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(chave(props)));
    }

    @Bean
    JwtDecoder decodificadorJwt(SegurancaProperties props) {
        return NimbusJwtDecoder.withSecretKey(chave(props)).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    Clock relogio() {
        return Clock.systemDefaultZone();
    }

    private static SecretKey chave(SegurancaProperties props) {
        return new SecretKeySpec(props.jwtSegredo().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    /** O token guarda os papéis na claim "papeis"; aqui viram ROLE_RH / ROLE_CONSULTA. */
    private static JwtAuthenticationConverter conversorDePapeis() {
        var autoridades = new JwtGrantedAuthoritiesConverter();
        autoridades.setAuthoritiesClaimName("papeis");
        autoridades.setAuthorityPrefix("ROLE_");
        var conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(autoridades);
        return conversor;
    }
}
