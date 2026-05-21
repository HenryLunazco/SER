import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;
import java.io.FileWriter;
import java.io.File;

public class KeyGenerator {
    public static void main(String[] args) throws Exception {
        // Generate RSA key pair
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        
        PublicKey publicKey = keyPair.getPublic();
        PrivateKey privateKey = keyPair.getPrivate();
        
        // Create keys directory
        String baseDir = System.getProperty("user.dir");
        File keysDir = new File(baseDir, "jwe-keys");
        if (!keysDir.exists()) {
            keysDir.mkdirs();
        }
        
        // Save public key in PEM format
        String publicKeyPEM = "-----BEGIN PUBLIC KEY-----\n" +
                Base64.getMimeEncoder(64, "\n".getBytes())
                        .encodeToString(publicKey.getEncoded()) +
                "\n-----END PUBLIC KEY-----";
        
        FileWriter pubWriter = new FileWriter(new File(keysDir, "public_key.pem"));
        pubWriter.write(publicKeyPEM);
        pubWriter.close();
        
        // Save private key in PKCS8 PEM format
        String privateKeyPEM = "-----BEGIN PRIVATE KEY-----\n" +
                Base64.getMimeEncoder(64, "\n".getBytes())
                        .encodeToString(privateKey.getEncoded()) +
                "\n-----END PRIVATE KEY-----";
        
        FileWriter privWriter = new FileWriter(new File(keysDir, "private_key_pkcs8.pem"));
        privWriter.write(privateKeyPEM);
        privWriter.close();
        
        System.out.println("✓ RSA Key Pair Generated Successfully!");
        System.out.println("Public key: " + new File(keysDir, "public_key.pem").getAbsolutePath());
        System.out.println("Private key: " + new File(keysDir, "private_key_pkcs8.pem").getAbsolutePath());
    }
}
