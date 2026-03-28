package pl.hekkert.library.security;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class RsaKey {
    public static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RsaKey.class);

    public static PublicKey loadPublicKey(Path path) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        String pem = Files.readString(path)
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(pem);
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(decoded));
    }

    public static PrivateKey loadPrivateKey(Path path) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        String pem = Files.readString(path)
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(pem);
        return KeyFactory.getInstance("RSA").generatePrivate(new java.security.spec.PKCS8EncodedKeySpec(decoded));
    }

    public static KeyPair loadKeyPair(Path publicKeyPath, Path privateKeyPath) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        return new KeyPair(loadPublicKey(publicKeyPath), loadPrivateKey(privateKeyPath));
    }

    public static KeyPair loadKeyPairOrCreate(Path publicKeyPath, Path privateKeyPath) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        if (Files.exists(publicKeyPath) && Files.exists(privateKeyPath)) {
            log.info("RSA key pair already exists");
            return loadKeyPair(publicKeyPath, privateKeyPath);
        }else {
            log.info("Generating RSA key pair");
            KeyPair keyPair = generateKeyPair();
            String publicKeyPem = "-----BEGIN PUBLIC KEY-----\n" +
                    Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()) +
                    "\n-----END PUBLIC KEY-----";
            String privateKeyPem = "-----BEGIN PRIVATE KEY-----\n" +
                    Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded()) +
                    "\n-----END PRIVATE KEY-----";
            Files.createDirectories(publicKeyPath.getParent());
            Files.createDirectories(privateKeyPath.getParent());
            Files.createFile(publicKeyPath);
            Files.createFile(privateKeyPath);

            Files.writeString(publicKeyPath, publicKeyPem);
            Files.writeString(privateKeyPath, privateKeyPem);
            return keyPair;
        }
    }

    public static KeyPair generateKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(4096);
        return keyPairGenerator.generateKeyPair();
    }
}
