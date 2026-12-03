# Registro de corrección 01 · BOM UTF-8 en los archivos de texto

| Campo | Valor |
|---|---|
| **ID** | COR-01 |
| **Fecha** | 29 de noviembre de 2026 |
| **Responsable** | Lohar Stiwar Rivas Asprilla |
| **Módulo afectado** | `com.ahorcado.persistencia` |
| **Clases** | `PalabrasArchivo`, `HistorialArchivo` |
| **Severidad** | Alta (impedía iniciar partidas) |
| **Estado** | Corregido y verificado |
| **Commit** | `https://github.com/lohar6/miniproyecto2-hangman/commit/285fe94ca487f6b674219d8525c2f19be2ca8459` |

---

## 1. Síntoma

Al pulsar **Nueva partida** con un `palabras.txt` que sí contenía palabras, la
aplicación mostraba:

```text
No se pudo iniciar la partida. El archivo palabras.txt no contiene palabras válidas.
```

El archivo se veía correcto en el explorador y en el editor, y el mismo contenido
funcionaba si se volvía a guardar desde otro editor. El fallo apareció al preparar
las evidencias: se generó el archivo con Windows PowerShell usando
`Set-Content -Encoding UTF8`, que en PowerShell 5.1 escribe **UTF-8 con BOM**.

## 2. Reproducción

1. Crear `palabras.txt` con una sola palabra:

   ```powershell
   Set-Content -Path palabras.txt -Value "palabra" -Encoding UTF8
   ```

2. Verificar los primeros bytes: `239,187,191` (BOM UTF-8).
3. Ejecutar `mvnw.cmd javafx:run`.
4. Escribir un nombre y pulsar **Nueva partida**.

**Resultado observado:** mensaje “no contiene palabras válidas” y la partida no
inicia.

## 3. Causa raíz

`PalabrasArchivo.cargar()` leía el archivo con `Files.readAllLines(...UTF_8)`.
La primera línea llegaba como `"\uFEFFpalabra"`. La validación era:

```java
if (!palabra.isEmpty() && palabra.chars().allMatch(Character::isLetter)) {
    palabras.add(palabra);
}
```

`Character.isLetter('\uFEFF')` es `false`, por lo que la primera palabra se
descartaba. Con un archivo de una sola palabra, la lista quedaba vacía y se
lanzaba `ArchivoPalabrasException("... no contiene palabras válidas.")`.

El mismo problema podía afectar la primera línea de `historial.txt`: el BOM se
incluía en el campo `nombre` y el registro se mostraba como `\uFEFFSara`.

## 4. Corrección aplicada

Se agregó una limpieza explícita del BOM al inicio de cada línea, sin depender del
editor que haya creado el archivo.

**`PalabrasArchivo.java`**

```java
for (String linea : lineas) {
    String palabra = quitarBom(linea).trim().toLowerCase(Locale.ROOT);
    if (!palabra.isEmpty() && palabra.chars().allMatch(Character::isLetter)) {
        palabras.add(palabra);
    }
}

/**
 * Algunos editores guardan UTF-8 con BOM. Ese carácter no es una letra y
 * haría que la primera palabra se descartara.
 */
private static String quitarBom(String linea) {
    return linea.startsWith("\uFEFF") ? linea.substring(1) : linea;
}
```

**`HistorialArchivo.java`**

```java
for (String linea : lineas) {
    String lineaLimpia = linea.startsWith("\uFEFF") ? linea.substring(1) : linea;
    if (lineaLimpia.isBlank()) {
        continue;
    }
    try {
        registros.add(RegistroHistorial.desdeLinea(lineaLimpia));
    } catch (IllegalArgumentException e) {
        // Una línea corrupta no debe impedir mostrar el resto del historial.
    }
}
```

La solución es retrocompatible: los archivos sin BOM se procesan igual que antes.

## 5. Pruebas de regresión

| Prueba | Archivo | Qué demuestra |
|---|---|---|
| `leeArchivoConBomAlInicio` | `PalabrasArchivoTest` | Un archivo con BOM devuelve `[palabra, sol]` |
| `leePrimeraLineaConBom` | `HistorialArchivoTest` | El primer registro se lee con nombre `Sara`, sin BOM |

Ambas pruebas **fallan** si se elimina la limpieza del BOM, por lo que protegen
la corrección ante futuras refactorizaciones.

Resultado de la suite completa después del cambio:

```text
Tests run: 39, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## 6. Verificación funcional

- `palabras.txt` con BOM y una sola palabra → la partida inicia correctamente.
- `historial.txt` con BOM → la tabla muestra el nombre limpio.
- `palabras.txt` sin BOM → comportamiento sin cambios.

## 7. Evidencias

- Antes: [`docs/evidencias/16-correccion-bom-antes.png`](../evidencias/16-correccion-bom-antes.png)
  muestra el mensaje exacto con el código sin la limpieza del BOM; el archivo
  contenía `palabra` guardada con BOM (bytes `EF BB BF`).
- Después: [`docs/evidencias/02-partida-iniciada.png`](../evidencias/02-partida-iniciada.png)
  muestra la partida iniciada con el mismo archivo ya limpio.
- Pruebas: reporte de Surefire en `target/surefire-reports/`; las dos pruebas de
  regresión fallan si se elimina la limpieza del BOM.

## 8. Lecciones aprendidas

- Los archivos de texto compartidos entre sistemas deben tolerar BOM, incluso si
  el formato recomendado es UTF-8 sin BOM.
- Una validación estricta de “solo letras” debe limpiar primero caracteres
  invisibles de codificación.
- Toda corrección de persistencia debe acompañarse de una prueba que fije el
  caso exacto que falló.
