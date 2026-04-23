# Planificación Team 3 — CFB (Cipher Feedback)

> **Curso:** Criptografía  
> **Tema asignado:** CFB (Cipher Feedback)  
> **Tiempo de exposición:** 15 minutos  
> **Integrantes:** Vivanco Ramos Hilary · Chacon Aparcana Angie · Hilares Ardiles Juan · Lunazco Condoray Henry

---

## Distribución de roles

| Integrante | Sección | Puntos | Contenido |
|---|---|---|---|
| Angie Chacon | Cómo funciona | 1/4 | Diagrama de funcionamiento (cifrado y descifrado) + descripción general del modo CFB |
| Hilary Vivanco | Cuándo utilizarlo | 1/2 | Casos de uso reales, diferencias con otros modos (CBC, CTR, OFB) |
| Juan Hilares | Debilidades | 1/3 | Vulnerabilidades, limitaciones y ataques conocidos del modo CFB |
| Henry Lunazco | Demo Java | 1/10 | Implementación cifrado + descifrado AES-CFB usando solo Cipher Java |

---

## Fase 1 — Preparación individual

Cada integrante trabaja su sección de forma independiente antes de la reunión de integración.

### Angie — Cómo funciona CFB
- Explicar el flujo de cifrado: cómo el bloque cifrado anterior se usa como entrada del siguiente.
- Explicar el flujo de descifrado: proceso inverso.
- Preparar un diagrama visual (cifrado y descifrado).
- Dar una descripción general del modo: qué lo hace diferente a CBC.

### Hilary — Cuándo utilizarlo
- Investigar en qué escenarios se recomienda CFB sobre otros modos.
- Incluir al menos 2 casos de uso concretos (por ejemplo: transmisión de datos en tiempo real, cifrado de streams).
- Comparar brevemente con CBC y CTR para justificar la elección.

### Juan — Debilidades
- Listar las principales vulnerabilidades del modo CFB.
- Mencionar limitaciones de rendimiento o implementación.
- Incluir ataques conocidos (por ejemplo: bit-flipping attack).
- Contextualizar con términos vistos en clase.

### Henry — Demo Java
- Implementar cifrado AES en modo CFB usando `javax.crypto.Cipher`.
- Implementar descifrado con la misma configuración.
- Mostrar en consola: texto original → texto cifrado (hex o base64) → texto descifrado recuperado.
- **Requisitos del profesor:**
  - Usar cifrado simétrico y descifrado.
  - Usar el módulo `Cipher` de Java con algoritmo AES.
  - NO usar librerías externas (sin JOSE, sin Bouncy Castle, sin dependencias externas).
  - Usar solo `Cipher` Java nativo.
- Prepararse para explicar los parámetros configurados (modo, IV, tamaño de bloque).

**Sugerencia de configuración:**
```java
Cipher cipher = Cipher.getInstance("AES/CFB8/NoPadding");
// O también: "AES/CFB/NoPadding"
```

---

## Fase 2 — Reunión de integración (1-2 días antes)

Reunirse como equipo para:

1. **Unificar la presentación** — revisar que las 4 secciones sean coherentes entre sí, sin repeticiones ni contradicciones.
2. **Definir transiciones** — cada integrante debe saber cómo pasar la palabra al siguiente.
3. **Ensayo completo** — cronometrar los 15 minutos y ajustar si alguna sección se pasa.
4. **Preparar posibles preguntas** del profesor y definir quién responde cada tipo.

---

## Fase 3 — Estructura de la exposición (15 min)

| Tiempo | Integrante | Sección | Duración |
|---|---|---|---|
| 0:00 – 3:00 | Angie | Cómo funciona CFB | 3 min |
| 3:00 – 5:00 | Hilary | Cuándo utilizarlo | 2 min |
| 5:00 – 7:00 | Juan | Debilidades | 2 min |
| 7:00 – 14:00 | Henry | Demo Java (cifrado y descifrado) | 7 min |
| 14:00 – 15:00 | Todo el equipo | Buffer / preguntas del profesor | 1 min |

---

## Checklist final (día de la expo)

- [ ] Diapositivas revisadas y en un solo archivo compartido
- [ ] Demo Java probada y funcionando sin errores
- [ ] Código visible en pantalla durante la demo (letra grande)
- [ ] Sin librerías externas en el proyecto Java
- [ ] Todos los integrantes entienden el tema completo (no solo su sección)
- [ ] Ensayo cronometrado completado al menos una vez

---

## Criterios de evaluación — Demo Java (Henry)

| Puntaje | Criterio |
|---|---|
| 0 pts | No funciona |
| 5 pts | Funciona correctamente |
| 5 pts adicionales | Se entienden correctamente las configuraciones realizadas; se manejan términos vistos en clase |

> El máximo es 10 pts. Dominar los parámetros del `Cipher` (modo, padding, IV, clave) es tan importante como que el código corra.