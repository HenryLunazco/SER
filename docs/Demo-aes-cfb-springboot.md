# Demo AES-CFB — Spring Boot + WebFlux + H2

> **Objetivo:** Exponer un API reactivo que cifre y descifre texto usando AES en modo CFB,
> guarde los registros en H2, y muestre todo el flujo en tiempo real.
> Solo se usa `javax.crypto.Cipher` nativo — sin librerías externas de criptografía.

---

## Estructura del proyecto

```
demo-cfb/
├── src/main/java/com/demo/cfb/
│   ├── DemoCfbApplication.java
│   ├── config/
│   │   └── AesConfig.java
│   ├── crypto/
│   │   └── AesCfbService.java
│   ├── model/
│   │   └── CipherRecord.java
│   ├── repository/
│   │   └── CipherRecordRepository.java
│   └── handler/
│       └── CipherHandler.java
│   └── router/
│       └── CipherRouter.java
├── src/main/resources/
│   ├── application.yml
│   └── schema.sql
└── pom.xml
```

---

## Paso 1 — Crear el proyecto

Ir a [https://start.spring.io](https://start.spring.io) y configurar:

| Campo | Valor |
|---|---|
| Project | Maven |
| Language | Java |
| Spring Boot | 3.2.x |
| Group | com.demo |
| Artifact | cfb |
| Packaging | Jar |
| Java | 17 |

**Dependencias a agregar:**
- Spring Reactive Web *(WebFlux)*
- Spring Data R2DBC
- H2 Database
- Lombok *(opcional, reduce boilerplate)*

Descargar y descomprimir el proyecto generado.

---

## Paso 2 — pom.xml

Verificar que estas dependencias estén presentes:

```xml
<dependencies>

    <!-- WebFlux (reactivo) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>

    <!-- R2DBC reactivo para H2 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-r2dbc</artifactId>
    </dependency>

    <dependency>
        <groupId>io.r2dbc</groupId>
        <artifactId>r2dbc-h2</artifactId>
        <scope>runtime</scope>
    </dependency>

    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>

</dependencies>
```

---

## Paso 3 — application.yml

```yaml
spring:
  r2dbc:
    url: r2dbc:h2:mem:///cipherdb;DB_CLOSE_DELAY=-1
    username: sa
    password:

  sql:
    init:
      mode: always
      schema-locations: classpath:schema.sql

  h2:
    console:
      enabled: true        # Acceder en http://localhost:8085/h2-console
      path: /h2-console

server:
  port: 8085

aes:
  secret-key: "1234567890abcdef"   # 16 chars = 128 bits (solo para demo)
  iv:         "abcdef1234567890"   # 16 chars = 128 bits (solo para demo)
```

> En producción la clave y el IV se generan aleatoriamente y nunca se hardcodean.
> Para la demo está bien así para que el profesor vea los valores.

---

## Paso 4 — schema.sql

```sql
CREATE TABLE IF NOT EXISTS cipher_record (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    plain_text  VARCHAR(500)  NOT NULL,
    cipher_text VARCHAR(1000) NOT NULL,
    operation   VARCHAR(10)   NOT NULL,
    created_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);
```

---

## Paso 5 — AesConfig.java

Clase de configuración que expone la clave y el IV como beans.

```java
package com.demo.cfb.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

@Configuration
public class AesConfig {

    @Value("${aes.secret-key}")
    private String secretKey;

    @Value("${aes.iv}")
    private String iv;

    @Bean
    public SecretKey aesSecretKey() {
        return new SecretKeySpec(secretKey.getBytes(), "AES");
    }

    @Bean
    public IvParameterSpec aesIv() {
        return new IvParameterSpec(iv.getBytes());
    }
}
```

---

## Paso 6 — AesCfbService.java

El corazón de la demo: cifrado y descifrado usando solo `javax.crypto.Cipher`.

```java
package com.demo.cfb.crypto;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.util.Base64;

@Service
public class AesCfbService {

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
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivParameterSpec);
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes("UTF-8"));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    /**
     * Descifra un texto cifrado en Base64 y devuelve el texto original.
     */
    public String decrypt(String cipherText) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParameterSpec);
        byte[] decodedBytes = Base64.getDecoder().decode(cipherText);
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);
        return new String(decryptedBytes, "UTF-8");
    }
}
```

**Puntos clave para explicar al profesor:**
- `AES/CFB8/NoPadding` — AES es el algoritmo, CFB8 es el modo, NoPadding porque CFB no necesita relleno (opera como stream cipher).
- `Cipher.ENCRYPT_MODE` / `Cipher.DECRYPT_MODE` — indica la dirección de la operación.
- El IV debe ser el mismo para cifrar y descifrar; en producción se genera aleatorio y se envía junto al mensaje.

---

## Paso 7 — CipherRecord.java (modelo / entidad)

```java
package com.demo.cfb.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import java.time.LocalDateTime;

@Table("cipher_record")
public class CipherRecord {

    @Id
    private Long id;

    private String plainText;
    private String cipherText;
    private String operation;   // "ENCRYPT" o "DECRYPT"
    private LocalDateTime createdAt;

    // Constructor, getters y setters

    public CipherRecord() {}

    public CipherRecord(String plainText, String cipherText,
                        String operation, LocalDateTime createdAt) {
        this.plainText  = plainText;
        this.cipherText = cipherText;
        this.operation  = operation;
        this.createdAt  = createdAt;
    }

    public Long getId() { return id; }
    public String getPlainText() { return plainText; }
    public String getCipherText() { return cipherText; }
    public String getOperation() { return operation; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setPlainText(String plainText) { this.plainText = plainText; }
    public void setCipherText(String cipherText) { this.cipherText = cipherText; }
    public void setOperation(String operation) { this.operation = operation; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

---

## Paso 8 — CipherRecordRepository.java

```java
package com.demo.cfb.repository;

import com.demo.cfb.model.CipherRecord;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CipherRecordRepository
        extends ReactiveCrudRepository<CipherRecord, Long> {
    // Spring Data R2DBC genera los métodos CRUD reactivos automáticamente
    // Retornan Mono<T> y Flux<T> en lugar de tipos bloqueantes
}
```

---

## Paso 9 — CipherHandler.java

El handler maneja las peticiones HTTP de forma reactiva (WebFlux usa handlers en lugar de `@RestController` tradicional en el estilo funcional).

```java
package com.demo.cfb.handler;

import com.demo.cfb.crypto.AesCfbService;
import com.demo.cfb.model.CipherRecord;
import com.demo.cfb.repository.CipherRecordRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

@Component
public class CipherHandler {

    private final AesCfbService aesCfbService;
    private final CipherRecordRepository repository;

    public CipherHandler(AesCfbService aesCfbService,
                         CipherRecordRepository repository) {
        this.aesCfbService = aesCfbService;
        this.repository    = repository;
    }

    // POST /api/encrypt   body: { "text": "Hola mundo" }
    public Mono<ServerResponse> encrypt(ServerRequest request) {
        return request.bodyToMono(Map.class)
                .flatMap(body -> {
                    String plainText = (String) body.get("text");
                    try {
                        String encrypted = aesCfbService.encrypt(plainText);
                        CipherRecord record = new CipherRecord(
                                plainText, encrypted, "ENCRYPT", LocalDateTime.now());
                        return repository.save(record)
                                .flatMap(saved -> ServerResponse.ok().bodyValue(Map.of(
                                        "id",         saved.getId(),
                                        "plainText",  plainText,
                                        "cipherText", encrypted,
                                        "operation",  "ENCRYPT"
                                )));
                    } catch (Exception e) {
                        return ServerResponse.badRequest()
                                .bodyValue(Map.of("error", e.getMessage()));
                    }
                });
    }

    // POST /api/decrypt   body: { "text": "<base64 cifrado>" }
    public Mono<ServerResponse> decrypt(ServerRequest request) {
        return request.bodyToMono(Map.class)
                .flatMap(body -> {
                    String cipherText = (String) body.get("text");
                    try {
                        String decrypted = aesCfbService.decrypt(cipherText);
                        CipherRecord record = new CipherRecord(
                                decrypted, cipherText, "DECRYPT", LocalDateTime.now());
                        return repository.save(record)
                                .flatMap(saved -> ServerResponse.ok().bodyValue(Map.of(
                                        "id",         saved.getId(),
                                        "plainText",  decrypted,
                                        "cipherText", cipherText,
                                        "operation",  "DECRYPT"
                                )));
                    } catch (Exception e) {
                        return ServerResponse.badRequest()
                                .bodyValue(Map.of("error", e.getMessage()));
                    }
                });
    }

    // GET /api/history — lista todos los registros guardados
    public Mono<ServerResponse> history(ServerRequest request) {
        return ServerResponse.ok()
                .body(repository.findAll(), CipherRecord.class);
    }
}
```

---

## Paso 10 — CipherRouter.java

Define las rutas del API de forma funcional (estilo WebFlux).

```java
package com.demo.cfb.router;

import com.demo.cfb.handler.CipherHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;

@Configuration
public class CipherRouter {

    @Bean
    public RouterFunction<ServerResponse> routes(CipherHandler handler) {
        return RouterFunctions.route()
                .POST("/api/encrypt", handler::encrypt)
                .POST("/api/decrypt", handler::decrypt)
                .GET("/api/history", handler::history)
                .build();
    }
}
```

---

## Paso 11 — DemoCfbApplication.java

```java
package com.demo.cfb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoCfbApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoCfbApplication.class, args);
    }
}
```

---

## Paso 12 — Correr y probar

### Levantar la app
```bash
./mvnw spring-boot:run
```

### Probar con Postman

1. **POST /api/encrypt**
   - **URL:** `http://localhost:8085/api/encrypt`
   - **Body (raw JSON):**
     ```json
     {
       "text": "Hola Criptografia"
     }
     ```

2. **POST /api/decrypt**
   - **URL:** `http://localhost:8085/api/decrypt`
   - **Body (raw JSON):**
     ```json
     {
       "text": "<pegar_aqui_el_cipherText_obtenido>"
     }
     ```

3. **GET /api/history**
   - **URL:** `http://localhost:8085/api/history`

### Probar con curl

**Cifrar:**
```bash
curl -X POST http://localhost:8085/api/encrypt \
  -H "Content-Type: application/json" \
  -d '{"text": "Hola Criptografia"}'
```

Respuesta esperada:
```json
{
  "id": 1,
  "plainText": "Hola Criptografia",
  "cipherText": "a3Fk...base64...",
  "operation": "ENCRYPT"
}
```

**Descifrar** (pegar el `cipherText` del paso anterior):
```bash
curl -X POST http://localhost:8085/api/decrypt \
  -H "Content-Type: application/json" \
  -d '{"text": "a3Fk...base64..."}'
```

Respuesta esperada:
```json
{
  "id": 2,
  "plainText": "Hola Criptografia",
  "cipherText": "a3Fk...base64...",
  "operation": "DECRYPT"
}
```

**Ver historial:**
```bash
curl http://localhost:8085/api/history
```

**Ver base de datos H2:**
Abrir en el navegador: `http://localhost:8085/h2-console`
- JDBC URL: `jdbc:h2:mem:cipherdb`
- User: `sa`
- Password: *(vacío)*

Ejecutar: `SELECT * FROM CIPHER_RECORD;`

---

## Resumen del flujo completo

```
Cliente (curl/Postman)
        │
        │ POST /api/encrypt { "text": "Hola" }
        ▼
CipherRouter  ──►  CipherHandler
                        │
                        ├──► AesCfbService.encrypt()
                        │         │
                        │    javax.crypto.Cipher
                        │    AES/CFB8/NoPadding
                        │         │
                        │    cipherText (Base64)
                        │
                        └──► CipherRecordRepository.save()  ──►  H2 (R2DBC reactivo)
                                        │
                              Mono<CipherRecord>
                                        │
                              ServerResponse.ok() ──► Cliente
```

---

## Qué explicar al profesor durante la demo

| Pregunta probable | Respuesta clave |
|---|---|
| ¿Por qué `CFB8/NoPadding`? | CFB opera como stream cipher, no requiere relleno; CFB8 procesa byte a byte. |
| ¿Qué es el IV? | Vector de Inicialización, 16 bytes; hace que el mismo texto plano produzca diferente cifrado cada vez. |
| ¿Por qué el mismo IV para cifrar y descifrar? | El receptor necesita el mismo IV para revertir la operación; en producción se envía junto al mensaje. |
| ¿Por qué no JOSE ni Bouncy Castle? | El enunciado exige solo `Cipher` Java nativo (`javax.crypto`). |
| ¿Qué es WebFlux? | Framework reactivo de Spring; las operaciones retornan `Mono`/`Flux` en lugar de bloquear el hilo. |
| ¿Por qué R2DBC y no JPA? | JPA es bloqueante; R2DBC es el driver reactivo para bases de datos, compatible con WebFlux. |