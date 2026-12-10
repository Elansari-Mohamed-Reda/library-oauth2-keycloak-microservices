package ma.enset.library.catalog;

import ma.enset.library.catalog.security.JwtAuthConverter;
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
                .claim("preferred_username", "librarian")
                .claim("realm_access", Map.of("roles", List.of("LIBRARIAN", "MEMBER")))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();

        var authentication = new JwtAuthConverter().convert(jwt);

        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("LIBRARIAN")));
        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("MEMBER")));
        assertTrue(authentication.getName().equals("librarian"));
    }
}
