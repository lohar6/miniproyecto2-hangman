# Miniproyecto 2 · Hangman (JavaFX)

Juego del ahorcado contra la computadora, desarrollado en JavaFX con arquitectura
MVC, lectura de palabras desde archivo de texto, historial persistente y pruebas
automatizadas con JUnit 5.

> **Estado:** versión final · 39 pruebas automatizadas aprobadas · interfaz verificada
> manualmente con capturas en [`docs/evidencias`](docs/evidencias).

---

## 1. Requisitos del sistema

| Componente | Versión |
|---|---|
| JDK | 21 o superior (probado con Temurin 25) |
| JavaFX | 21.0.5 (se descarga con Maven) |
| Maven | 3.9.9 (incluido mediante Maven Wrapper) |
| JUnit | 5.11.4 |

No es necesario instalar Maven: el proyecto incluye `mvnw` / `mvnw.cmd`.

---

## 2. Cómo ejecutar

### Windows

```bat
ejecutar.bat
```

o desde una consola:

```bat
mvnw.cmd javafx:run
```

### Linux / macOS

```bash
./mvnw javafx:run
```

> La aplicación debe ejecutarse desde la carpeta raíz del proyecto, porque
> `palabras.txt` e `historial.txt` se buscan en el directorio de trabajo.

---

## 3. Cómo ejecutar las pruebas

```bat
probar.bat
```

o:

```bat
mvnw.cmd test
```

Resultado esperado:

```text
Tests run: 39, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Los reportes HTML quedan en `target/site/surefire-report.html` y los TXT en
`target/surefire-reports/`.

---

## 4. Reglas del juego

1. El jugador debe escribir su nombre (obligatorio y sin comas) y pulsar
   **Nueva partida**.
2. Al iniciar cada partida se lee `palabras.txt` y se elige una palabra al azar.
3. Se dispone de **6 intentos**.
4. Cada letra nueva incorrecta descuenta un intento.
5. Una letra repetida o un carácter que no sea letra **no** descuenta intento.
6. Las letras se escriben directamente con el teclado; no hay campo de
   confirmación.
7. Al acertar una letra se revelan **todas** sus posiciones.
8. Si se revelan todas las letras: **Victoria**. Al sexto error: **Derrota**.
9. Al terminar se revela la palabra secreta y se bloquean nuevas jugadas hasta
   iniciar otra partida.
10. Cada partida terminada agrega **una sola línea** a `historial.txt` con el
    formato `nombre,palabra,resultado,errores`, sin borrar las anteriores.

---

## 5. Estructura del proyecto

```text
Miniproyecto2Hangman/
├── palabras.txt                     # 20 palabras, una por línea, UTF-8 sin BOM
├── historial.txt                    # se crea al terminar la primera partida
├── pom.xml
├── mvnw / mvnw.cmd                  # Maven Wrapper
├── ejecutar.bat / probar.bat
├── src/main/java/com/ahorcado/
│   ├── app/AhorcadoApp.java         # punto de entrada JavaFX
│   ├── modelo/                      # Partida, RegistroHistorial, enums
│   ├── persistencia/                # interfaces + archivos de texto
│   ├── controlador/JuegoController  # reglas de aplicación y coordinación
│   └── vista/                       # FXML, CSS, VistaJuego, EstadoJuego
├── src/main/resources/com/ahorcado/vista/
│   ├── ahorcado.fxml
│   └── estilos.css
├── src/test/java/com/ahorcado/      # 39 pruebas JUnit 5
└── docs/
    ├── informe.pdf                  # informe entregable
    ├── informe.html                 # fuente del informe
    ├── generar-informe.ps1          # reemplaza datos y regenera el PDF
    ├── COMPLETAR-ANTES-DE-ENTREGAR.md
    ├── uml/                         # clases completas + vistas modelo/MVC/persistencia
    ├── matriz-pruebas.md
    ├── correcciones/                # dos registros de corrección
    ├── guion-video.md
    └── evidencias/                  # capturas del funcionamiento
```

---

## 6. Arquitectura

El proyecto aplica **MVC** y separa responsabilidades:

| Capa | Clases | Responsabilidad |
|---|---|---|
| Modelo | `Partida`, `EstadoPartida`, `TipoResultado`, `RegistroHistorial` | Reglas del juego y datos, sin JavaFX ni archivos |
| Persistencia | `RepositorioPalabras`, `RepositorioHistorial`, `PalabrasArchivo`, `HistorialArchivo` | Lectura/escritura de los `.txt` y manejo de errores |
| Controlador | `JuegoController` | Valida el nombre, inicia partidas, procesa letras, guarda el resultado y consulta el historial |
| Vista | `ahorcado.fxml`, `estilos.css`, `VistaJuegoController`, `VistaJuego`, `EstadoJuego` | Interfaz, teclado, dibujo del ahorcado y tabla de historial |
| Aplicación | `AhorcadoApp` | Carga el FXML y muestra la escena |

`JuegoController` no importa JavaFX: depende de la interfaz `VistaJuego`, lo que
permite probarlo con dobles de prueba. El diagrama completo está en
[`docs/uml/clases.png`](docs/uml/clases.png).

---

## 7. Formato de los archivos

### `palabras.txt`

- Una palabra por línea.
- Codificación UTF-8 (se tolera BOM al inicio).
- Se ignoran líneas vacías y líneas con caracteres que no sean letras.
- Si el archivo no existe, está vacío o no contiene palabras válidas, la partida
  no inicia y se muestra un mensaje de error.

### `historial.txt`

```text
Sara,palabra,Victoria,1
Luis,palabra,Derrota,6
```

- Se escribe con `StandardOpenOption.APPEND`: nunca se sobrescribe.
- Se guarda exactamente una línea por partida finalizada.
- Si el archivo no existe, **Ver historial** lo indica.
- Las líneas corruptas se ignoran sin impedir la lectura del resto.

---

## 8. Documentación y evidencias

| Documento | Enlace |
|---|---|
| Informe final (PDF) | [`docs/informe.pdf`](docs/informe.pdf) |
| Diagrama UML | [`docs/uml/clases.png`](docs/uml/clases.png) |
| Matriz de pruebas | [`docs/matriz-pruebas.md`](docs/matriz-pruebas.md) |
| Registro de corrección 1 (BOM) | [`docs/correcciones/registro-01-bom-palabras.md`](docs/correcciones/registro-01-bom-palabras.md) |
| Registro de corrección 2 (mensaje recortado) | [`docs/correcciones/registro-02-mensaje-historial.md`](docs/correcciones/registro-02-mensaje-historial.md) |
| Guion del video | [`docs/guion-video.md`](docs/guion-video.md) |
| Capturas | [`docs/evidencias`](docs/evidencias) |
| Estado de la entrega | [`docs/COMPLETAR-ANTES-DE-ENTREGAR.md`](docs/COMPLETAR-ANTES-DE-ENTREGAR.md) |

---

## 9. Enlaces de entrega

> El estado de la entrega y el paso a paso para publicar están en
> [`docs/COMPLETAR-ANTES-DE-ENTREGAR.md`](docs/COMPLETAR-ANTES-DE-ENTREGAR.md).

- **Repositorio:** `https://github.com/lohar6/miniproyecto2-hangman`
- **Video:** pendiente de publicar en YouTube

---

## 10. Autor

- Lohar Stiwar Rivas Asprilla · Código 2536938

Curso: Programación Orientada a Eventos · Docente: Paola Johanna Rodríguez

Universidad del Valle · Facultad de Ingeniería
