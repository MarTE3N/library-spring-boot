package pl.hekkert.library.security;

import io.jsonwebtoken.*;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Date;
import java.util.UUID;

@Component
public class UserAccessToken {
    private static final Logger log = LoggerFactory.getLogger(UserAccessToken.class);

    private final long expirationMs;
    private final String Issuer;
    private final KeyPair keyPair;

    public UserAccessToken(
            @Value("${access-token.expirationMs}") long accessTokenExpirationMs,
            @Value("${access-token.issuer}") String issuer,
            @Value("${access-token.private-key-path}") Path accessTokenPrivateKeyPath,
            @Value("${access-token.public-key-path}") Path accessTokenPublicKeyPath
    ) {
        this.Issuer = issuer;
        this.expirationMs = accessTokenExpirationMs;
        try {
            this.keyPair = RsaKey.loadKeyPairOrCreate(accessTokenPublicKeyPath, accessTokenPrivateKeyPath);
        } catch (IOException | NoSuchAlgorithmException | InvalidKeySpecException e) {
            log.error("Failed to load RSA key pair", e);
            throw new RuntimeException(e);
        }
    }

    public Pair<String, Date> generateAccessToken(UUID userId) {
        Date expirationDate = new Date(System.currentTimeMillis() + expirationMs);

        return Pair.of(
                Jwts.builder()
                        .subject(userId.toString())
                        .issuedAt(new Date())
                        .issuer(Issuer)
                        .audience().add(Issuer).and()
                        .expiration(expirationDate)
                        .signWith(keyPair.getPrivate(), Jwts.SIG.RS512)
                        .compact(),
                expirationDate
        );

    }

    public @Nullable UUID getUserId(String accessToken) {
        try {
            String userIdStr = Jwts.parser()
                    .verifyWith(keyPair.getPublic())
                    .requireIssuer(Issuer)
                    .requireAudience(Issuer)
                    .build()
                    .parseSignedClaims(accessToken)
                    .getPayload()
                    .getSubject();
            return UUID.fromString(userIdStr);
        } catch (IncorrectClaimException e) {
            log.error("JWT token has incorrect claim: {}", e.getMessage());
            return null;
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Error parsing JWT token: {}", e.getMessage());
        }
        return null;
    }
}
