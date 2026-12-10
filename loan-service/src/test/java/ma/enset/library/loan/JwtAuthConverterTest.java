package ma.enset.library.loan;

import ma.enset.library.loan.security.JwtAuthConverter;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtAuthConverterTest {

    @Test
    void extractsRealmRoles() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("preferred_username", "member")
                .claim("realm_access", Map.of("roles", List.of("MEMBER")))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();

        var authentication = new JwtAuthConverter().convert(jwt);

        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("MEMBER")));
    }
}
