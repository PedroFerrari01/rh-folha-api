package com.pedroferrari.rhfolha.seguranca;

import com.pedroferrari.rhfolha.web.dto.LoginRequest;
import com.pedroferrari.rhfolha.web.dto.TokenResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação")
public class AuthController {

    private final AuthenticationManager autenticador;
    private final JwtEncoder codificador;
    private final SegurancaProperties props;
    private final Clock relogio;

    public AuthController(AuthenticationManager autenticador, JwtEncoder codificador,
                          SegurancaProperties props, Clock relogio) {
        this.autenticador = autenticador;
        this.codificador = codificador;
        this.props = props;
        this.relogio = relogio;
    }

    @PostMapping("/login")
    @Operation(summary = "Troca usuário e senha por um token JWT (enviar em Authorization: Bearer ...)")
    public TokenResponse login(@Valid @RequestBody LoginRequest dados) {
        var autenticado = autenticador.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(dados.usuario(), dados.senha()));

        Instant agora = relogio.instant();
        Duration validade = Duration.ofMinutes(props.tokenMinutos());
        var claims = JwtClaimsSet.builder()
                .subject(autenticado.getName())
                .issuedAt(agora)
                .expiresAt(agora.plus(validade))
                .claim("papeis", autenticado.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority).map(a -> a.substring("ROLE_".length())).toList())
                .build();
        var token = codificador.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims));
        return new TokenResponse(token.getTokenValue(), "Bearer", validade.toSeconds());
    }

    /** Mesma mensagem para usuário inexistente e senha errada, para não revelar quais usuários existem. */
    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail credenciaisInvalidas() {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos.");
        p.setTitle("Não autenticado");
        return p;
    }
}
