package vg.cfb.Demo_AES_CFB.crypto;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.util.Base64;

@Service
public class AesCfbService {

    private static final Logger log = LoggerFactory.getLogger(AesCfbService.class);
    private static final String ALGORITHM = "AES/CFB8/NoPadding";
    // CFB8 = segmento de 8 bits (byte a byte), ideal para streams
    // También puedes usar "AES/CFB/NoPadding" para segmento de 128 bits

    private final SecretKey secretKey;
    private final IvParameterSpec ivParameterSpec;

    public AesCfbService(SecretKey secretKey, IvParameterSpec ivParameterSpec) {
        this.secretKey = secretKey;
        this.ivParameterSpec = ivParameterSpec;
    }

    /**
     * Cifra un texto plano con AES-CFB.
     * Retorna el resultado en Base64 para que sea legible.
     */
    public String encrypt(String plainText) throws Exception {
        log.info("[CRYPTO] Iniciando cifrado AES/CFB8/NoPadding");
        log.info("[PARAM] Texto original: {}", plainText);
        
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivParameterSpec);
        
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        String base64Result = Base64.getEncoder().encodeToString(encryptedBytes);
        
        log.info("[RESULT] Base64 generado: {}", base64Result);
        return base64Result;
    }

    /**
     * Descifra un texto cifrado en Base64 y devuelve el texto original.
     */
    public String decrypt(String cipherText) throws Exception {
        log.info("[CRYPTO] Iniciando descifrado AES/CFB8/NoPadding");
        log.info("[PARAM] Base64 recibido: {}", cipherText);
        
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParameterSpec);
        
        byte[] decodedBytes = Base64.getDecoder().decode(cipherText);
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);
        String result = new String(decryptedBytes, StandardCharsets.UTF_8);
        
        log.info("[RESULT] Texto recuperado: {}", result);
        return result;
    }
}