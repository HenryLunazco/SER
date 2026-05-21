package vg.edu.pe.ms_receptor.service;

import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jwt.EncryptedJWT;
import com.nimbusds.jwt.JWTClaimsSet;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.security.interfaces.RSAPrivateKey;
import java.util.Map;

@Service
public class JweService {

    private final RSAPrivateKey privateKey;

    public JweService(RSAPrivateKey privateKey) {
        this.privateKey = privateKey;
    }

    public Mono<Map<String, Object>> descifrar(String jweToken) {
        return Mono.fromCallable(() -> {

            // 1. Parsear el token compacto (5 partes: header.cek.iv.cipher.tag)
            EncryptedJWT jwt = EncryptedJWT.parse(jweToken);

            // 2. Descifrar con la clave privada RSA
            //    → Nimbus recupera la CEK usando RSA-OAEP-256
            //    → luego descifra el payload con AES-256-GCM usando la CEK
            jwt.decrypt(new RSADecrypter(privateKey));

            // 3. Extraer claims del payload descifrado
            JWTClaimsSet claims = jwt.getJWTClaimsSet();

            System.out.println("\n========== PAYLOAD DESCIFRADO ==========");
            System.out.println("datos: " + claims.getClaim("datos"));
            System.out.println("========================================\n");

            return Map.of(
                    "jwtId",   claims.getJWTID(),
                    "emisor",  claims.getClaim("origen"),
                    "datos",   claims.getClaim("datos"),
                    "emitido", claims.getIssueTime().toString(),
                    "expira",  claims.getExpirationTime().toString(),
                    "estado",  "DESCIFRADO_CORRECTAMENTE"
            );
        });
    }
}
