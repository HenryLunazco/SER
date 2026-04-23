# 🎓 Guía de Preparación para la Exposición — Henry Lunazco

Este documento contiene las respuestas a las preguntas más probables que el profesor hará sobre la implementación técnica de la Demo AES-CFB.

## 1. Conceptos Clave del Algoritmo

### ¿Qué significa CFB y cómo funciona?
**Respuesta:** Significa **Cipher Feedback**. A diferencia del modo ECB o CBC, CFB convierte un cifrado de bloque (como AES) en un **cifrado de flujo** (stream cipher). 
*   **Funcionamiento:** En lugar de cifrar el texto plano directamente, se cifra el bloque anterior (o el IV) y el resultado se combina (XOR) con el texto plano para generar el texto cifrado.

### ¿Por qué usamos `AES/CFB8/NoPadding`?
*   **CFB8:** Indica que el segmento de retroalimentación es de **8 bits (1 byte)**. Esto significa que podemos procesar el mensaje byte a byte, lo cual es ideal para transmisiones en tiempo real donde no queremos esperar a llenar un bloque de 128 bits.
*   **NoPadding:** Los modos de flujo como CFB no requieren "relleno" (padding) porque el XOR se aplica bit a bit o byte a byte sobre el tamaño exacto del mensaje.

## 2. Parámetros Técnicos

### ¿Qué es el IV (Vector de Inicialización)?
**Respuesta:** Es un bloque de datos aleatorios (en AES son 16 bytes) que se usa para iniciar el proceso de encadenamiento. Su objetivo es asegurar que, si ciframos el mismo mensaje dos veces con la misma clave, el resultado sea **diferente** cada vez (siempre que el IV cambie).
*   *Nota para Henry:* En nuestra demo es estático para facilitar la visualización, pero en producción debe ser aleatorio.

### ¿Cuál es el tamaño de la clave y del bloque?
*   **Bloque:** AES siempre usa bloques de **128 bits** (16 bytes) internamente.
*   **Clave:** Estamos usando una clave de 16 caracteres, lo que equivale a **128 bits** (AES-128).

## 3. Implementación en Java

### ¿Por qué usamos `javax.crypto.Cipher` y no librerías externas?
**Respuesta:** Para demostrar el uso del **JCA (Java Cryptography Architecture)** nativo. Esto garantiza que no dependemos de terceros y que entendemos cómo configurar los algoritmos base que vienen con el JDK.

### ¿Por qué la aplicación es Reactiva (WebFlux + R2DBC)?
**Respuesta:** Para manejar la concurrencia de forma eficiente. En lugar de bloquear un hilo por cada petición, usamos flujos de datos (`Mono` y `Flux`). **R2DBC** nos permite que incluso la comunicación con la base de datos H2 sea no bloqueante.

## 4. Diferencias con otros modos

| Modo | Característica Principal |
|---|---|
| **ECB** | Inseguro, bloques iguales dan cifrados iguales. |
| **CBC** | Requiere bloques completos y Padding. |
| **CFB** | Modo de flujo, procesa byte a byte, no requiere Padding. |

---

### Pro-Tip para Henry:
Si el profesor te pregunta: *"¿Qué pasa si un bit se corrompe en la transmisión usando CFB?"*
**Respuesta:** "En CFB, un error en un bit del texto cifrado corrompe el byte actual y se propaga al siguiente bloque, pero el sistema eventualmente se recupera (self-synchronizing)."
