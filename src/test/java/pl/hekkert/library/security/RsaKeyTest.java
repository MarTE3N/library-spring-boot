package pl.hekkert.library.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;

import static org.junit.jupiter.api.Assertions.*;

class RsaKeyTest {

    @TempDir
    Path tempDir;

    Path pubPath;
    Path privPath;

    @BeforeEach
    void setUp() throws Exception {
        pubPath = tempDir.resolve("test_public.pem");
        privPath = tempDir.resolve("test_private.pem");
    }

    @Test
    void loadPublicKey() throws Exception {
        KeyPair original = RsaKey.loadKeyPairOrCreate(pubPath, privPath);

        PublicKey loadedPub = RsaKey.loadPublicKey(pubPath);

        assertArrayEquals(original.getPublic().getEncoded(), loadedPub.getEncoded());
    }

    @Test
    void loadPrivateKey() throws Exception {
        KeyPair original = RsaKey.loadKeyPairOrCreate(pubPath, privPath);

        PrivateKey loadedPriv = RsaKey.loadPrivateKey(privPath);

        assertArrayEquals(original.getPrivate().getEncoded(), loadedPriv.getEncoded());
    }

    @Test
    void loadKeyPair() throws Exception {
        KeyPair orginalKeyPair = RsaKey.loadKeyPairOrCreate(pubPath, privPath);

        KeyPair loadedKeyPair = RsaKey.loadKeyPair(pubPath, privPath);

        assertNotNull(loadedKeyPair);

        assertArrayEquals(
                orginalKeyPair.getPublic().getEncoded(),
                loadedKeyPair.getPublic().getEncoded(),
                "Public keys should match"
        );
        assertArrayEquals(
                orginalKeyPair.getPrivate().getEncoded(),
                loadedKeyPair.getPrivate().getEncoded(),
                "Private keys should match"
        );


    }

    @Test
    void loadKeyPairOrCreate() throws Exception {
        KeyPair keyPair = RsaKey.loadKeyPairOrCreate(pubPath, privPath);

        assertNotNull(keyPair);
        assertTrue(Files.exists(pubPath), "Public key file should exist");
        assertTrue(Files.exists(privPath), "Private key file should exist");

        String pubContent = Files.readString(pubPath);
        assertTrue(pubContent.contains("-----BEGIN PUBLIC KEY-----"), "Public key PEM should contain header");
    }

    @Test
    void generateKeyPair() throws Exception {
        KeyPair keyPair = RsaKey.generateKeyPair();

        assertNotNull(keyPair, "Key pair should not be null");
        assertNotNull(keyPair.getPublic(), "Public key should not be null");
        assertNotNull(keyPair.getPrivate(), "Private key should not be null");
        assertEquals("RSA", keyPair.getPublic().getAlgorithm(), "Algorithm should be RSA");
    }
}