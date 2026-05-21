# Demo JWE Asimétrico — Spring Boot WebFlux (Backend a Backend)

**Stack:** Java 17 · Spring Boot 3.x · WebFlux (reactivo) · Nimbus JOSE+JWT  
**Escenario:** Servicio A cifra datos sensibles con JWE y los envía al Servicio B, que los descifra con su clave privada.

---

## Arquitectura de la demo

```
┌─────────────────────────────┐        JWE Token         ┌─────────────────────────────┐
│   ms-emisor  (puerto 8081)  │ ─────────────────────── → │  ms-receptor (puerto 8082)  │
│                             │                            │                             │
│  POST /api/enviar           │   Header.CEK.IV.Cipher.Tag │  POST /api/recibir          │
│  → cifra con RSA public key │                            │  → descifra con private key │
│  → envía JWE al receptor    │                            │  → retorna payload legible  │
└─────────────────────────────┘                            └─────────────────────────────┘
```

---

## Paso 1 — Generar el par de claves RSA

Ejecutar **una sola vez** antes de crear los proyectos.

```bash
# Crear carpeta para las claves
mkdir jwe-keys && cd jwe-keys

# Generar clave privada RSA 2048 bits
openssl genrsa -out private_key.pem 2048

# Extraer clave pública desde la privada
openssl rsa -in private_key.pem -pubout -out public_key.pem

# Verificar
cat private_key.pem   # debe iniciar con -----BEGIN RSA PRIVATE KEY-----
cat public_key.pem    # debe iniciar con -----BEGIN PUBLIC KEY-----

# Convertir a PKCS8 (requerido por Java KeyFactory)
openssl pkcs8 -topk8 -inform PEM -outform PEM -nocrypt \
  -in private_key.pem -out private_key_pkcs8.pem
```

> **Regla de seguridad:** `private_key_pkcs8.pem` solo en `ms-receptor`. `public_key.pem` solo en `ms-emisor`.

---

## Paso 2 — Crear los proyectos con Spring Initializr

### ms-emisor

```bash
curl https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion=3.2.5 \
  -d baseDir=ms-emisor \
  -d groupId=com.demo.jwe \
  -d artifactId=ms-emisor \
  -d name=ms-emisor \
  -d dependencies=webflux,lombok \
  -o ms-emisor.zip && unzip ms-emisor.zip
```

### ms-receptor

```bash
curl https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion=3.2.5 \
  -d baseDir=ms-receptor \
  -d groupId=com.demo.jwe \
  -d artifactId=ms-receptor \
  -d name=ms-receptor \
  -d dependencies=webflux,lombok \
  -o ms-receptor.zip && unzip ms-receptor.zip
```

---

## Paso 3 — Dependencia Nimbus (`pom.xml` de ambos proyectos)

Agregar dentro de `<dependencies>` en los dos proyectos:

```xml
<!-- Nimbus JOSE + JWT — librería principal para JWE/JWT -->
<dependency>
    <groupId>com.nimbusds</groupId>
    <artifactId>nimbus-jose-jwt</artifactId>
    <version>9.37.3</version>
</dependency>
```

---

## Paso 4 — ms-emisor

### Estructura de carpetas

```
ms-emisor/
├── src/main/java/com/demo/jwe/emisor/
│   ├── MsEmisorApplication.java
│   ├── config/
│   │   └── JweConfig.java
│   ├── service/
│   │   └── JweService.java
│   └── controller/
│       └── EmisorController.java
└── src/main/resources/
    ├── application.yml
    └── keys/
        └── public_key.pem          ← copiar aquí
```

### `application.yml`

```yaml
server:
  port: 8081

app:
  jwe:
    public-key-path: classpath:keys/public_key.pem
  receptor:
    url: http://localhost:8082
```

### `JweConfig.java`

```java
package com.demo.jwe.emisor.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class JweConfig {

    @Value("${app.jwe.public-key-path}")
    private Resource publicKeyResource;

    @Value("${app.receptor.url}")
    private String receptorUrl;

    @Bean
    public RSAPublicKey rsaPublicKey() throws Exception {
        String pem = publicKeyResource.getContentAsString(StandardCharsets.UTF_8)
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        byte[] decoded = Base64.getDecoder().decode(pem);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
        return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(spec);
    }

    @Bean
    public WebClient webClient() {
        return WebClient.builder().baseUrl(receptorUrl).build();
    }
}
```

### `JweService.java`

```java
package com.demo.jwe.emisor.service;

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

@Service
public class JweService {

    private final RSAPublicKey publicKey;
    private final WebClient webClient;

    public JweService(RSAPublicKey publicKey, WebClient webClient) {
        this.publicKey = publicKey;
        this.webClient = webClient;
    }

    public Mono<Map> cifrarYEnviar(Map<String, Object> payload) {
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
                    .bodyToMono(Map.class)
        );
    }
}
```

### `EmisorController.java`

```java
package com.demo.jwe.emisor.controller;

import com.demo.jwe.emisor.service.JweService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class EmisorController {

    private final JweService jweService;

    public EmisorController(JweService jweService) {
        this.jweService = jweService;
    }

    @PostMapping("/enviar")
    public Mono<Map> enviar(@RequestBody Map<String, Object> body) {
        return jweService.cifrarYEnviar(body);
    }
}
```

---

## Paso 5 — ms-receptor

### Estructura de carpetas

```
ms-receptor/
├── src/main/java/com/demo/jwe/receptor/
│   ├── MsReceptorApplication.java
│   ├── config/
│   │   └── JweConfig.java
│   ├── service/
│   │   └── JweService.java
│   └── controller/
│       └── ReceptorController.java
└── src/main/resources/
    ├── application.yml
    └── keys/
        └── private_key_pkcs8.pem   ← copiar aquí (¡solo aquí!)
```

### `application.yml`

```yaml
server:
  port: 8082

app:
  jwe:
    private-key-path: classpath:keys/private_key_pkcs8.pem
```

### `JweConfig.java`

```java
package com.demo.jwe.receptor.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

@Configuration
public class JweConfig {

    @Value("${app.jwe.private-key-path}")
    private Resource privateKeyResource;

    @Bean
    public RSAPrivateKey rsaPrivateKey() throws Exception {
        String pem = privateKeyResource.getContentAsString(StandardCharsets.UTF_8)
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");

        byte[] decoded = Base64.getDecoder().decode(pem);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decoded);
        return (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(spec);
    }
}
```

### `JweService.java`

```java
package com.demo.jwe.receptor.service;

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
```

### `ReceptorController.java`

```java
package com.demo.jwe.receptor.controller;

import com.demo.jwe.receptor.service.JweService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReceptorController {

    private final JweService jweService;

    public ReceptorController(JweService jweService) {
        this.jweService = jweService;
    }

    @PostMapping("/recibir")
    public Mono<Map<String, Object>> recibir(@RequestBody Map<String, String> body) {
        return jweService.descifrar(body.get("jwe"));
    }
}
```

---

## Paso 6 — Ejecutar y probar

### Terminal 1 — Levantar ms-receptor (primero)

```bash
cd ms-receptor
./mvnw spring-boot:run
```

### Terminal 2 — Levantar ms-emisor

```bash
cd ms-emisor
./mvnw spring-boot:run
```

### Terminal 3 — Llamada de prueba

```bash
curl -X POST http://localhost:8081/api/enviar \
  -H "Content-Type: application/json" \
  -d '{
    "dni": "12345678",
    "nombre": "Henry Alex Lunazco",
    "monto": 9500.00,
    "operacion": "TRANSFERENCIA_BANCARIA"
  }'
```

### Respuesta esperada en la terminal

```json
{
  "jwtId": "a3f1c2d4-7e8b-4f2a-9c1d-...",
  "emisor": "ms-emisor",
  "datos": {
    "dni": "12345678",
    "nombre": "Henry Alex Lunazco",
    "monto": 9500.0,
    "operacion": "TRANSFERENCIA_BANCARIA"
  },
  "emitido": "Thu May 21 2026 ...",
  "expira":  "Thu May 21 2026 ...",
  "estado":  "DESCIFRADO_CORRECTAMENTE"
}
```

### Log del emisor (token ilegible en tránsito)

```
========== JWE TOKEN EN TRÁNSITO (ilegible) ==========
eyJhbGciOiJSU0EtT0FFUC0yNTYiLCJlbmMiOiJBMjU2R0NNIn0
.Xk3YpL9fQmR2...cek_cifrada_con_rsa...Hj7m
.tVx8Qr2WaBcD...iv...
.NpKs4Fg1Lm...datos_cifrados_ilegibles...9Rz
.aB3cDe4FgH...tag_autenticacion...
=======================================================
```

---

## Resumen del flujo completo

```
ms-emisor                                     ms-receptor
─────────                                     ───────────
Recibe payload JSON plano
        ↓
Genera CEK aleatoria AES-256 (Nimbus interno)
        ↓
Cifra payload con CEK → ciphertext (AES-256-GCM)
        ↓
Cifra CEK con public_key.pem → CEK cifrada (RSA-OAEP-256)
        ↓
Serializa: Header . CEKcifrada . IV . Ciphertext . Tag
        ↓
POST /api/recibir  ──────── jweToken ────────→ Recibe jweToken
                                                      ↓
                                          Descifra CEK con private_key_pkcs8.pem
                                                      ↓
                                          Descifra ciphertext con CEK (AES-256-GCM)
                                                      ↓
                                          Retorna payload JSON legible ✓
```

---

## Preguntas que puede hacer el evaluador

**¿Qué es la CEK y en qué parte del token está?**
> La CEK (Content Encryption Key) es una clave AES-256 generada aleatoriamente por Nimbus. Queda cifrada en la **segunda parte** del token JWE. Solo el receptor con su clave privada RSA puede recuperarla.

**¿Por qué RSA-OAEP-256 y no RSA-OAEP?**
> RSA-OAEP-256 usa SHA-256 en el padding OAEP, más seguro que SHA-1 del RSA-OAEP original. Es el algoritmo recomendado en el estándar RFC 7518.

**¿Por qué AES-256-GCM como `enc`?**
> GCM (Galois/Counter Mode) provee cifrado autenticado: cifra los datos Y verifica integridad en un solo paso. Si el token fue alterado en tránsito, el descifrado falla.

**¿Qué pasa si interceptan el token JWE?**
> Sin la clave privada RSA del receptor, es imposible recuperar la CEK, y sin la CEK el ciphertext es indescifrable. El atacante solo ve datos cifrados.

**¿Por qué JWE y no solo HTTPS?**
> HTTPS protege el canal, pero el payload queda expuesto en logs del servidor, proxies intermedios y memoria en tiempo de ejecución. JWE protege el dato en sí mismo (cifrado end-to-end a nivel de aplicación).
