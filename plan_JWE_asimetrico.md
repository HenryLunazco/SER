# Plan de Presentación — JWE Asimétrico (Team 3)

**Equipo:** Hilary · Angie · Juan · Henry  
**Tema:** JSON Web Encryption (JWE) — Cifrado Asimétrico  
**Tiempo total:** 15 minutos  
**Modalidad:** Demo en vivo (Backend a Backend)

---

## Criterios de evaluación

| Sección | Puntaje |
|---|---|
| Conceptos (definiciones clave) | 0/4 pts |
| Cuándo utilizarlo | 0/1 pt |
| Demo — cifrado y descifrado | 0/14 pts (5 pts funciona + 5 pts correcto + pts configuración) |
| Tiempo (≤ 15 min) | penalización si se pasa |

> **Nota clave:** 0 pts si la demo no funciona. 5 pts si funciona correctamente. 5 pts adicionales por entender las configuraciones y los términos vistos en clase.

---

## Estructura de la presentación (15 min)

### 1. Conceptos — ¿Qué es JWE Asimétrico? `(~3 min)`

Cubrir exactamente **4 conceptos** para el puntaje completo:

1. **JWE (JSON Web Encryption)**
   - Estándar RFC 7516 para representar contenido cifrado en formato JSON.
   - A diferencia de JWT (que solo firma), JWE **cifra** el payload → nadie puede leer el contenido sin la clave privada.
   - Estructura: 5 partes separadas por puntos `.`

   ```
   BASE64(Header) . BASE64(CEK cifrado) . BASE64(IV) . BASE64(Ciphertext) . BASE64(Tag)
   ```

2. **Cifrado Asimétrico (RSA / ECDH)**
   - Usa un **par de claves**: pública para cifrar, privada para descifrar.
   - En JWE: la **Content Encryption Key (CEK)** se cifra con la clave pública del receptor.
   - Algoritmos comunes: `RSA-OAEP`, `RSA-OAEP-256`, `ECDH-ES`.

3. **CEK — Content Encryption Key**
   - Clave simétrica generada aleatoriamente para cifrar el contenido real.
   - La CEK se cifra con la clave pública → solo el receptor (con su clave privada) puede recuperarla.
   - Esto combina lo mejor del cifrado simétrico (rápido) y asimétrico (seguro para el intercambio de claves).

4. **Header JWE y algoritmos**
   - `alg`: algoritmo para cifrar la CEK (ej. `RSA-OAEP-256`)
   - `enc`: algoritmo para cifrar el contenido (ej. `A256GCM`, `A128CBC-HS256`)
   - Ejemplo de header:
   ```json
   { "alg": "RSA-OAEP-256", "enc": "A256GCM" }
   ```

---

### 2. ¿Cuándo utilizarlo? `(~1 min)`

Un solo punto, pero bien argumentado:

- Cuando dos servicios backend necesitan intercambiar **datos sensibles** y no se puede confiar en el canal de transporte solo con HTTPS.
- Casos reales:
  - Comunicación entre microservicios de diferentes organizaciones.
  - Transmisión de tokens que contienen datos PII (DNI, datos médicos, financieros).
  - APIs públicas donde el emisor no conoce la infraestructura interna del receptor.
- **Diferencia clave con JWT (JWS):** JWT firma para verificar integridad → cualquiera puede leer el payload. JWE cifra → solo el receptor autorizado puede leer el contenido.

---

### 3. Demo — Cifrado y Descifrado Backend a Backend `(~10 min)`

> ⚠️ Esta sección vale 14 pts. Prioridad máxima. **Debe funcionar el día de la presentación.**

#### Flujo a demostrar

```
Servicio A (Emisor)                    Servicio B (Receptor)
──────────────────                     ────────────────────
Tiene clave pública de B     →         Tiene su clave privada
Genera CEK aleatorio         →
Cifra payload con CEK        →
Cifra CEK con pub key de B   →
Arma el JWE compacto         →  [JWE token]  →  Descifra CEK con priv key
                                               →  Descifra payload con CEK
                                               →  Retorna JSON limpio
```

#### Requisitos técnicos (según la rúbrica)

- Usar **librerías reales** con implementación lo más real posible — no implementar cifrado desde cero.
- **No exponer credenciales/claves privadas** directamente en el código o config (usar variables de entorno).
- Demostrar que se entiende la comunicación: el evaluador puede preguntar sobre las configuraciones.

#### Librerías recomendadas

| Lenguaje | Librería |
|---|---|
| Java / Spring Boot | `nimbus-jose-jwt` |
| Python | `python-jose` o `joserfc` |
| Node.js | `jose` (panva) |

#### Checklist de la demo

- [ ] Generación del par de claves RSA (mostrar o mencionar cómo se generaron)
- [ ] Endpoint en Servicio A: recibe datos → genera JWE → envía al Servicio B
- [ ] Endpoint en Servicio B: recibe JWE → descifra → retorna payload claro
- [ ] Mostrar el token JWE en tránsito (payload ilegible)
- [ ] Mostrar el resultado descifrado (payload legible)
- [ ] Configuraciones en variables de entorno (no hardcoded)

#### Comandos útiles para preparar

```bash
# Generar par de claves RSA (2048 bits) con OpenSSL
openssl genrsa -out private_key.pem 2048
openssl rsa -in private_key.pem -pubout -out public_key.pem

# Verificar la clave pública
openssl rsa -in public_key.pem -pubin -text -noout
```

---

## Distribución de responsabilidades sugerida

| Integrante | Rol en la presentación |
|---|---|
| Angie | Conceptos 1 y 2 (JWE + Cifrado Asimétrico) |
| Hilary | Conceptos 3 y 4 (CEK + Header/algoritmos) |
| Juan | Cuándo utilizarlo + introducción a la demo |
| Henry | Demo en vivo (driver del código) |

> Todos deben conocer el código para responder preguntas del evaluador.

---

## Slide de diapositiva mínimo (referencia pág. 82/83)

Revisar el slide de criptografía del curso para asegurarse de cubrir los términos exactos que el evaluador espera. Al menos incluir:

- Diagrama del flujo JWE (emisor → receptor)
- Tabla comparativa JWE Simétrico vs Asimétrico
- Código de ejemplo del header JWE
- Captura de la demo funcionando

---

## Consideraciones finales

- **Ensayar la demo** al menos una vez completa antes de la presentación.
- Tener un **plan B** (capturas de pantalla o video) por si hay problemas de red.
- El evaluador puede pedir que expliquen una configuración específica → todos deben saber responder.
- Si se pasan del tiempo → penalización automática.
