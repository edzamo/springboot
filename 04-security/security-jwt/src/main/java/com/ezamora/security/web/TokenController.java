package com.ezamora.security.web;

import com.ezamora.security.config.JwtProperties;
import java.time.Instant;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
class TokenController {

    private final JwtEncoder encoder;      // inyección por constructor: un solo constructor, sin @Autowired
    private final JwtProperties props;

    TokenController(JwtEncoder encoder, JwtProperties props) {
        this.encoder = encoder;
        this.props = props;
    }

    @PostMapping("/token")
    Map<String, Object> token(Authentication auth) {
        Instant now = Instant.now();
        var roles = auth.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .map(a -> a.replaceFirst("^ROLE_", ""))
            .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(props.issuer())
            .subject(auth.getName())
            .issuedAt(now)
            .expiresAt(now.plus(props.ttl()))
            .claim("roles", roles)
            .build();

        String jwt = encoder.encode(JwtEncoderParameters.from(
            JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();

        return Map.of("access_token", jwt, "token_type", "Bearer", "expires_in", props.ttl().toSeconds());
    }
}
