package lorenzomariapiscolla.filmdex.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lorenzomariapiscolla.filmdex.entities.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.UUID;

@Component
public class JWTTools {

    private final String secret;

    public JWTTools(@Value("${jwt.secret}") String secret) {
        this.secret = secret;
    }

    public String createToken(User user) {
        return Jwts.builder()
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24))
                .subject(String.valueOf(user.getId()))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    // Nessun try-catch interno: eventuali eccezioni di firma o scadenza risalgono a JWTAuthFilter
    public void verifyToken(String accessToken) {
        Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .build()
                .parse(accessToken);
    }

    public UUID getIdFromToken(String accessToken) {
        String subject = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .build()
                .parseSignedClaims(accessToken)
                .getPayload()
                .getSubject();
        return UUID.fromString(subject);
    }
}
