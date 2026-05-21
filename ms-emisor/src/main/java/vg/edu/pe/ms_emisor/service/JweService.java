package vg.edu.pe.ms_emisor.service;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSAEncrypter;
import com.nimbusds.jwt.EncryptedJWT;
import com.nimbusds.jwt.JWTClaimsSet;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.security.interfaces.RSAPublicKey;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import org.springframework.core.ParameterizedTypeReference;

@Service
public class JweService {

    private final RSAPublicKey publicKey;
    private final WebClient webClient;

    public JweService(RSAPublicKey publicKey, WebClient webClient) {
        this.publicKey = publicKey;
        this.webClient = webClient;
    }

    public Mono<Map<String, Object>> cifrarYEnviar(Map<String, Object> payload) {
        return Mono.fromCallable(() -> {

            // 1. Header JWE: define los algoritmos
            //    alg = cómo se cifra la CEK (clave temporal)
            //    enc = cómo se cifra el contenido real
            JWEHeader header = new JWEHeader(
                    JWEAlgorithm.RSA_OAEP_256,  // cifra la CEK con RSA + OAEP + SHA-256
                    EncryptionMethod.A256GCM     // cifra el payload con AES-256-GCM
            );

            // 2. Claims (contenido a proteger)
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .jwtID(UUID.randomUUID().toString())
                    .issueTime(new Date())
                    .expirationTime(new Date(System.currentTimeMillis() + 5 * 60 * 1000))
                    .claim("datos", payload)
                    .claim("origen", "ms-emisor")
                    .build();

            // 3. Crear EncryptedJWT y cifrar con la clave pública RSA
            EncryptedJWT jwt = new EncryptedJWT(header, claims);
            jwt.encrypt(new RSAEncrypter(publicKey));

            String token = jwt.serialize();

            // 4. Log para mostrar en la demo (token ilegible)
            System.out.println("\n========== JWE TOKEN EN TRÁNSITO (ilegible) ==========");
            System.out.println(token);
            System.out.println("=======================================================\n");

            return token;

        }).flatMap(jweToken ->
            // 5. Enviar al receptor via WebClient reactivo
            webClient.post()
                    .uri("/api/recibir")
                    .bodyValue(Map.of("jwe", jweToken))
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
        );
    }
}
