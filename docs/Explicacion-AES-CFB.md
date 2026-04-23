# 🔐 Documentación Técnica: AES en Modo CFB (Cipher Feedback)

Esta documentación detalla el funcionamiento, la arquitectura y la implementación del sistema de cifrado simétrico desarrollado para la demostración de criptografía.

---

## 1. ¿Qué es AES-CFB?

**AES (Advanced Encryption Standard)** es el algoritmo de cifrado simétrico más utilizado en el mundo. El **Modo CFB (Cipher Feedback)** es una de las formas en que AES puede operar.

A diferencia de otros modos (como ECB o CBC), CFB convierte un cifrado de bloque en un **cifrado de flujo (stream cipher)**. Esto significa que puede cifrar datos de cualquier tamaño sin necesidad de rellenos (*padding*), procesándolos bit a bit o byte a byte.

### Conceptos Clave:
*   **Algoritmo Base:** AES-128 (usa una clave de 16 bytes).
*   **Modo de Operación:** CFB8 (retroalimentación de 8 bits/1 byte).
*   **IV (Vector de Inicialización):** Un valor inicial de 16 bytes necesario para arrancar el proceso de encadenamiento.

---

## 2. ¿Cómo funciona? (El Proceso de Retroalimentación)

En el modo CFB, el texto plano **no se pasa directamente** por el algoritmo AES. En su lugar, el resultado del cifrado anterior es lo que se cifra nuevamente.

### Diagrama de Funcionamiento (Cifrado):

```mermaid
graph TD
    IV[Vector de Inicialización / Registro de Desplazamiento] --> AES{Algoritmo AES}
    Key[Clave Secreta] --> AES
    AES --> Out[Salida Cifrada]
    Out --> Select[Seleccionar primer byte / 8 bits]
    Select --> XOR((XOR))
    Plain[Texto Plano - 1 byte] --> XOR
    XOR --> CipherText[Texto Cifrado - 1 byte]
    CipherText --> Feedback[Retroalimentar al Registro de Desplazamiento]
    Feedback --> IV
```

### Paso a paso:
1.  Se toma un **Registro de Desplazamiento** (inicialmente el IV).
2.  Se cifra ese registro usando AES y la clave secreta.
3.  Se toma el primer byte del resultado y se le aplica una operación **XOR** con el byte de texto plano.
4.  El resultado es el **Texto Cifrado**.
5.  Ese byte cifrado se introduce al final del Registro de Desplazamiento (desplazando los demás hacia la izquierda) para la siguiente iteración.

---

## 3. Características y Ventajas

| Característica | Descripción |
|---|---|
| **Cifrado de Flujo** | Permite cifrar datos en tiempo real (streams) conforme llegan, sin esperar a completar un bloque de 16 bytes. |
| **Autosincronización** | Si un byte se corrompe en la transmisión, el error solo afecta a ese byte y a los siguientes que dependan de ese bloque en el registro, pero el sistema se recupera solo tras 16 pasos. |
| **No requiere Padding** | Al trabajar byte a byte, el mensaje cifrado tiene exactamente el mismo tamaño que el mensaje original. |
| **Seguridad** | Al usar un IV, el mismo mensaje cifrado dos veces produce resultados totalmente diferentes. |

---

## 4. Detalles de la Implementación Técnica

El proyecto ha sido construido utilizando una arquitectura moderna y reactiva:

### Stack Tecnológico:
*   **Lenguaje:** Java 21 (JDK Nativo).
*   **Framework:** Spring Boot 3.2+ (WebFlux).
*   **Criptografía:** `javax.crypto.Cipher` (Sin librerías externas).
*   **Base de Datos:** H2 Database (En memoria).
*   **Persistencia:** Spring Data R2DBC (Acceso asíncrono a datos).

### Configuración del Cipher:
Se utiliza la transformación `AES/CFB8/NoPadding`.
*   **AES:** Algoritmo de cifrado de bloques base.
*   **CFB8:** Indica que la retroalimentación ocurre cada 8 bits.
*   **NoPadding:** Indica que no se añade relleno al final del mensaje.

---

## 5. Explicación del Código Principal

### Servicio de Criptografía (`AesCfbService`)
Es el corazón del sistema. Utiliza la clase `Cipher` de Java.
1.  **Init:** Se inicializa con `Cipher.ENCRYPT_MODE` o `Cipher.DECRYPT_MODE`.
2.  **SecretKeySpec:** Convierte los bytes de nuestra clave en un objeto de clave AES válido.
3.  **IvParameterSpec:** Configura el IV de 16 bytes necesario para el modo CFB.

### Flujo Reactivo (`CipherHandler`)
Las peticiones se manejan mediante **Programación Funcional**:
*   El texto llega en un JSON.
*   Se procesa de forma no bloqueante.
*   Se guarda simultáneamente en la base de datos H2.
*   Se retorna una respuesta inmediata al cliente.

---

## 6. Preguntas Frecuentes (Para la Exposición)

**¿Por qué el descifrado usa el cifrado de AES internamente?**
En CFB, para descifrar, también aplicamos XOR sobre el flujo generado por el cifrado del bloque anterior. Por eso, técnicamente, la operación AES interna siempre es "cifrar", incluso cuando estamos descifrando el mensaje completo.

**¿Qué tan segura es nuestra clave de 128 bits?**
AES-128 es el estándar gubernamental de EE.UU. Se considera seguro contra ataques de fuerza bruta actuales; un superordenador tardaría miles de millones de años en romperlo.

**¿Por qué usamos Base64?**
El resultado del cifrado son bytes binarios que no se pueden mostrar como texto normal. Base64 convierte esos bytes en caracteres ASCII legibles (A-Z, a-z, 0-9) para que puedan viajar por HTTP sin corromperse.
