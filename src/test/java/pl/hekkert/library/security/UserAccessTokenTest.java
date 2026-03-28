package pl.hekkert.library.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.data.util.Pair;

import java.nio.file.Path;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserAccessTokenTest {

    @TempDir
    Path tempDir;

    Path pubPath;
    Path privPath;

    UserAccessToken userAccessToken;

    final long EXPIRATION_MS = 3600;
    final String ISSUER = "test-library-issuer";
    UUID testUserId;


    @BeforeEach
    void setUp() {
        pubPath = tempDir.resolve("access_public.pem");
        privPath = tempDir.resolve("access_private.pem");
        testUserId = UUID.randomUUID();

        userAccessToken = new UserAccessToken(EXPIRATION_MS, ISSUER, privPath, pubPath);
    }

    @Test
    void generateAccessToken() {
        Pair<String, Date> result = userAccessToken.generateAccessToken(testUserId);

        assertNotNull(result, "Result pair should not be null");
        assertNotNull(result.getFirst(), "JWT Token should not be null");
        assertNotNull(result.getSecond(), "Expiration date should not be null");

        assertTrue(result.getSecond().after(new Date()), "Expiration date should be in the future");
    }

    @Test
    void getUserId() {
        Pair<String, Date> result = userAccessToken.generateAccessToken(testUserId);
        String token = result.getFirst();

        UUID extractedUserId = userAccessToken.getUserId(token);

        assertNotNull(extractedUserId, "Extracted user ID should not be null");
        assertEquals(testUserId, extractedUserId, "Extracted user ID should match the original");
    }

    @Test
    void getUserIdInvalidToken() {
        String invalidToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.invalid.payload";
        UUID extractedUserId = userAccessToken.getUserId(invalidToken);
        assertNull(extractedUserId, "Extracted user ID should be null for invalid token");
    }

    @Test
    void getUserIdExpiredToken() {
        UserAccessToken expiredTokenProvider = new UserAccessToken(-1000L, ISSUER, privPath, pubPath);

        Pair<String, Date> result = expiredTokenProvider.generateAccessToken(testUserId);
        String expiredToken = result.getFirst();

        UUID extractedUserId = userAccessToken.getUserId(expiredToken);

        assertNull(extractedUserId, "Should return null for an expired token");
    }

    @Test
    void getUserIdDifferentIssuer() {
        UserAccessToken differentIssuer = new UserAccessToken(EXPIRATION_MS, "different-issuer", privPath, pubPath);

        Pair<String, Date> result = userAccessToken.generateAccessToken(testUserId);
        String token = result.getFirst();

        UUID extractedUserId = differentIssuer.getUserId(token);

        assertNull(extractedUserId, "Should return null for a token issued by a different issuer");
    }

    @Test
    void constructorInvalidKeyPaths() {
        Path invalidPath = tempDir;

        assertThrows(RuntimeException.class, () -> new UserAccessToken(EXPIRATION_MS, ISSUER, invalidPath, invalidPath));
    }
}