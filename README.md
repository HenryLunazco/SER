# 🔐 Demo AES-CFB: Criptografía Avanzada con Spring Boot

<p align="center">
  <img src="https://img.shields.io/badge/Spring_Boot-3.2+-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java" />
  <img src="https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white" alt="Maven" />
  <img src="https://img.shields.io/badge/H2_Database-00447C?style=for-the-badge&logo=database&logoColor=white" alt="H2" />
</p>

---

## 🚀 Descripción del Proyecto

Este proyecto es una implementación profesional del algoritmo de cifrado simétrico **AES** en modo **CFB (Cipher Feedback)** utilizando exclusivamente las librerías nativas de Java (`javax.crypto`). 

Diseñado con una arquitectura **reactiva y no bloqueante**, el sistema permite cifrar y descifrar mensajes en tiempo real, garantizando la persistencia de cada operación en una base de datos embebida para fines de auditoría técnica.

---

## ✨ Características Principales

- **Modo CFB8:** Cifrado de flujo que permite procesar datos byte a byte sin necesidad de *padding*.
- **Arquitectura Reactiva:** Construido sobre **Spring WebFlux** para una alta eficiencia en el manejo de peticiones.
- **Interfaz Premium:** Frontend moderno con diseño de vanguardia, modo oscuro y iconos vectoriales.
- **Auditoría Técnica:** Registro automático de todas las operaciones (texto original, cifrado y fecha) en **H2 Database**.
- **Logs Detallados:** Monitoreo en tiempo real de los parámetros criptográficos en la consola del servidor.

---

## 🛠️ Stack Tecnológico

- **Backend:** Java 21 + Spring Boot 3
- **Criptografía:** JCA (Java Cryptography Architecture) - `AES/CFB8/NoPadding`
- **Frontend:** HTML5, CSS3 (Glassmorphism), JavaScript Vanilla + Lucide Icons
- **Base de Datos:** H2 (R2DBC Driver)

---

## 📸 Demo Visual

*(Sugerencia: Inserta aquí capturas de pantalla de tu aplicación)*

| Interfaz de Usuario | Logs de Consola |
|:---:|:---:|
| ![UI Demo](docs/IMG/Dashboard.png) | ![Logs Demo](docs/IMG/Terminal.png) |

---

## ⚙️ Instalación y Uso

### Requisitos
- JDK 17 o superior (Recomendado Java 21)
- Maven 3.x

### Pasos para Ejecutar
1. Clonar el repositorio.
2. Limpiar e instalar dependencias:
   ```bash
   mvn clean install
   ```
3. Ejecutar la aplicación:
   ```bash
   mvn spring-boot:run
   ```
4. Acceder a la interfaz web:
   `http://localhost:8085/index.html`

---

## 👥 Equipo de Desarrollo (Team 3)

- **Chacon Aparcana, Angie** (Cómo funciona CFB)
- **Vivanco Ramos, Hilary** (Cuándo utilizarlo)
- **Hilares Ardiles, Juan** (Debilidades)
- **Lunazco Condoray, Henry** (Implementación Java / Demo)

---

<p align="center">
  <i>Desarrollado para el curso de Criptografía - 2024</i>
</p>
