# Matriz de pruebas · Miniproyecto 2 Hangman

**Fecha de ejecución:** 29 de noviembre de 2026
**Comando:** `mvnw.cmd test`
**Resultado global:** **39 pruebas ejecutadas, 39 aprobadas, 0 fallos, 0 errores, 0 omitidas.**

```text
Tests run: 17, Failures: 0, Errors: 0, Skipped: 0  JuegoControllerTest
Tests run:  9, Failures: 0, Errors: 0, Skipped: 0  PartidaTest
Tests run:  7, Failures: 0, Errors: 0, Skipped: 0  HistorialArchivoTest
Tests run:  6, Failures: 0, Errors: 0, Skipped: 0  PalabrasArchivoTest
Tests run: 39, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## 1. Trazabilidad requisito → prueba

| ID | Requisito | Pruebas automatizadas | Evidencia manual |
|---|---|---|---|
| RF-01 | Nombre obligatorio y sin comas, validado al iniciar | `rechazaNombreVacio`, `rechazaNombreConComa`, `iniciaPartidaConCasillasVaciasYSeisIntentos` | 13, 14 |
| RF-02 | Leer `palabras.txt` en cada partida | `iniciaPartidaConCasillasVaciasYSeisIntentos`, `informaSiPalabrasTxtNoSePuedeCargar` | 02 |
| RF-03 | Manejar archivo ausente, vacío o ilegible | `informaSiElArchivoNoExiste`, `informaSiElArchivoEstaVacio`, `informaSiNoHayPalabrasValidas`, `informaSiLaRutaNoSePuedeLeerComoArchivo`, `informaSiLaListaDePalabrasEstaVacia` | 11, 12 |
| RF-04 | Elegir una palabra al azar | `iniciaPartidaConCasillasVaciasYSeisIntentos` (semilla fija) | 02 |
| RF-05 | Seis intentos; letra nueva incorrecta descuenta uno | `letraIncorrectaDescuentaUnSoloIntento`, `letraIncorrectaDescuentaYRepetidaNoDescuenta`, `pierdeAlSextoErrorYRevelaLaPalabra` | 04, 09 |
| RF-06 | Letra repetida o dato inválido no descuenta | `letraRepetidaNoDescuentaIntento`, `datoInvalidoNoDescuentaIntento`, `datoInvalidoNoDescuentaIntento` (controlador) | 05, 06 |
| RF-07 | Teclado directo, sin campo de confirmación | `revelaTodasLasPosicionesDeLaLetraAcertada` (flujo de letra) | 03–07 |
| RF-08 | Revelar todas las posiciones de la letra acertada | `revelaTodasLasPosicionesDeUnaLetraRepetida`, `revelaTodasLasPosicionesDeLaLetraAcertada` | 03 |
| RF-09 | Victoria / Derrota, revelar palabra y bloquear jugadas | `ganaAlDescubrirTodasLasLetras`, `pierdeAlSextoErrorYRevelaLaPalabra`, `noProcesaJugadasDespuesDeTerminar`, `victoriaGuardaUnaSolaLineaYNoProcesaMasJugadas` | 07, 09 |
| RF-10 | Una línea por partida, formato y append | `agregaUnaLineaPorPartidaYConservaLasAnteriores`, `creaElArchivoAlGuardarElPrimerRegistro`, `serializaYReconstruyeElFormatoExacto`, `dosPartidasAgreganDosLineasSinBorrarLaPrimera` | 08, 10 |
| RF-11 | Ver historial; indicar si no existe; error de lectura | `informaCuandoNoExisteElHistorial`, `muestraLosRegistrosDelHistorial`, `informaSiNoPuedeLeerElHistorial`, `devuelveListaVaciaSiElArchivoNoExiste` | 08, 10, 15 |
| RF-12 | Si falla el guardado, el resultado sigue visible | `siFallaElGuardadoMantieneVisibleElResultado` | — |

---

## 2. Pruebas automatizadas

### 2.1 Modelo (`PartidaTest`, 9 pruebas)

| # | Método | Qué verifica | Resultado |
|---|---|---|---|
| A-01 | `revelaTodasLasPosicionesDeUnaLetraRepetida` | La letra `a` revela las tres posiciones de `palabra` y no descuenta intento | Aprobada |
| A-02 | `letraIncorrectaDescuentaUnSoloIntento` | `z` genera `FALLO`, un error y cinco intentos | Aprobada |
| A-03 | `letraRepetidaNoDescuentaIntento` | Repetir `z` devuelve `YA_PROBADA` sin alterar errores | Aprobada |
| A-04 | `datoInvalidoNoDescuentaIntento` | `1`, espacio y `@` devuelven `INVALIDA` sin errores | Aprobada |
| A-05 | `ganaAlDescubrirTodasLasLetras` | `s`, `o`, `l` producen `VICTORIA` y revelan todo | Aprobada |
| A-06 | `pierdeAlSextoErrorYRevelaLaPalabra` | Cinco fallos dejan un intento; el sexto produce `DERROTA` | Aprobada |
| A-07 | `noProcesaJugadasDespuesDeTerminar` | Tras ganar, una letra nueva devuelve `PARTIDA_FINALIZADA` | Aprobada |
| A-08 | `normalizaLaPalabraRecibida` | `"  Sol  "` se guarda como `sol` | Aprobada |
| A-09 | `rechazaPalabrasVaciasONoAlfabeticas` | Rechaza `null`, vacía, con dígitos o con espacios | Aprobada |

### 2.2 Controlador (`JuegoControllerTest`, 17 pruebas)

| # | Método | Qué verifica | Resultado |
|---|---|---|---|
| B-01 | `rechazaNombreVacio` | No carga palabras ni crea partida con nombre en blanco | Aprobada |
| B-02 | `rechazaNombreConComa` | Rechaza `Ana, María` antes de leer el archivo | Aprobada |
| B-03 | `iniciaPartidaConCasillasVaciasYSeisIntentos` | Recorta el nombre, crea 7 casillas y 6 intentos | Aprobada |
| B-04 | `revelaTodasLasPosicionesDeLaLetraAcertada` | Actualiza la vista con todas las posiciones de `a` | Aprobada |
| B-05 | `letraIncorrectaDescuentaYRepetidaNoDescuenta` | Integra el descuento y la repetición en la vista | Aprobada |
| B-06 | `datoInvalidoNoDescuentaIntento` | Mensaje de entrada inválida sin perder intento | Aprobada |
| B-07 | `victoriaGuardaUnaSolaLineaYNoProcesaMasJugadas` | Guarda una vez y bloquea jugadas posteriores | Aprobada |
| B-08 | `derrotaAlSextoErrorGuardaElRegistro` | Registra `Luis,sol,Derrota,6` al sexto fallo | Aprobada |
| B-09 | `siFallaElGuardadoMantieneVisibleElResultado` | El mensaje de victoria permanece junto al error de guardado | Aprobada |
| B-10 | `nuevaPartidaReiniciaCasillasLetrasEIntentos` | Reinicia casillas, letras y errores | Aprobada |
| B-11 | `dosPartidasAgreganDosLineasSinBorrarLaPrimera` | Conserva el orden y las líneas anteriores | Aprobada |
| B-12 | `informaCuandoNoExisteElHistorial` | Muestra “no hay partidas guardadas” sin marcar error | Aprobada |
| B-13 | `muestraLosRegistrosDelHistorial` | Entrega los dos registros a la vista | Aprobada |
| B-14 | `informaSiNoPuedeLeerElHistorial` | Informa el fallo de lectura y marca error | Aprobada |
| B-15 | `informaSiPalabrasTxtNoSePuedeCargar` | Propagación de `ArchivoPalabrasException` a la vista | Aprobada |
| B-16 | `informaSiLaListaDePalabrasEstaVacia` | No inicia si la lista está vacía | Aprobada |
| B-17 | `noPermiteJugarSinIniciarPartida` | Devuelve `PARTIDA_FINALIZADA` y pide iniciar | Aprobada |

### 2.3 Persistencia de palabras (`PalabrasArchivoTest`, 6 pruebas)

| # | Método | Qué verifica | Resultado |
|---|---|---|---|
| C-01 | `leePalabrasIgnorandoLineasVaciasEInvalidas` | Normaliza mayúsculas/espacios e ignora `123` y líneas vacías | Aprobada |
| C-02 | `leeArchivoConBomAlInicio` | **Regresión:** un BOM UTF-8 no invalida la primera palabra | Aprobada |
| C-03 | `informaSiElArchivoNoExiste` | Mensaje “No se encontró” | Aprobada |
| C-04 | `informaSiElArchivoEstaVacio` | Distingue archivo vacío de archivo sin palabras válidas | Aprobada |
| C-05 | `informaSiNoHayPalabrasValidas` | Mensaje “no contiene palabras válidas” | Aprobada |
| C-06 | `informaSiLaRutaNoSePuedeLeerComoArchivo` | Convierte `IOException` en error legible | Aprobada |

### 2.4 Persistencia del historial (`HistorialArchivoTest`, 7 pruebas)

| # | Método | Qué verifica | Resultado |
|---|---|---|---|
| D-01 | `agregaUnaLineaPorPartidaYConservaLasAnteriores` | Dos partidas producen dos líneas exactas y en orden | Aprobada |
| D-02 | `devuelveListaVaciaSiElArchivoNoExiste` | `existe()` es falso y `leer()` devuelve lista vacía | Aprobada |
| D-03 | `creaElArchivoAlGuardarElPrimerRegistro` | Crea carpetas y archivo en el primer guardado | Aprobada |
| D-04 | `informaSiNoPuedeEscribir` | Convierte `IOException` en `ArchivoHistorialException` | Aprobada |
| D-05 | `ignoraLineasCorruptasSinPerderLasValidas` | Una línea corrupta no oculta los registros válidos | Aprobada |
| D-06 | `leePrimeraLineaConBom` | **Regresión:** el BOM no impide leer el primer registro | Aprobada |
| D-07 | `serializaYReconstruyeElFormatoExacto` | Ida y vuelta de `nombre,palabra,resultado,errores` | Aprobada |

---

## 3. Pruebas manuales de interfaz

Todas se ejecutaron sobre la aplicación real (`mvnw.cmd javafx:run`) con la palabra
`palabra` para que los resultados fueran reproducibles. Las capturas están en
[`docs/evidencias`](evidencias).

| # | Caso | Pasos | Resultado esperado | Evidencia | Estado |
|---|---|---|---|---|---|
| M-01 | Pantalla inicial | Abrir la aplicación | Interfaz completa, sin partida activa, 6 corazones | `01-inicio.png` | Aprobada |
| M-02 | Iniciar partida | Escribir `Sara` y pulsar **Nueva partida** | Casillas ocultas, 6/6 intentos, foco en el juego | `02-partida-iniciada.png` | Aprobada |
| M-03 | Acierto con varias posiciones | Teclear `a` | Se revelan las tres `A`, sin descontar intento | `03-acierto-letra-a.png` | Aprobada |
| M-04 | Primer fallo | Teclear `z` | Dibujo de la cabeza, 5/6 intentos | `04-primer-fallo.png` | Aprobada |
| M-05 | Letra repetida | Teclear `z` otra vez | Mensaje “ya fue probada”; sigue 5/6 | `05-letra-repetida.png` | Aprobada |
| M-06 | Entrada inválida | Teclear `1` | Mensaje de entrada inválida; sigue 5/6 | `06-entrada-invalida.png` | Aprobada |
| M-07 | Victoria | Completar `palabra` con `p`, `l`, `b`, `r` | “¡Victoria!”, palabra revelada, jugadas bloqueadas | `07-victoria.png` | Aprobada |
| M-08 | Historial con una partida | Pulsar **Ver historial** | Una fila `Sara,palabra,Victoria,1` | `08-historial-victoria.png` | Aprobada |
| M-09 | Derrota | Nueva partida con `Luis` y seis fallos | “Derrota”, palabra revelada, 0/6 | `09-derrota.png` | Aprobada |
| M-10 | Historial con dos partidas | Pulsar **Ver historial** | Dos filas, se conserva la primera | `10-historial-dos-partidas.png` | Aprobada |
| M-11 | Archivo de palabras ausente | Renombrar `palabras.txt` e iniciar | Mensaje “No se encontró el archivo palabras.txt” | `11-error-archivo-ausente.png` | Aprobada |
| M-12 | Archivo de palabras vacío | Dejar `palabras.txt` vacío e iniciar | Mensaje “El archivo palabras.txt está vacío” | `12-error-archivo-vacio.png` | Aprobada |
| M-13 | Nombre vacío | Borrar el nombre e iniciar | Mensaje “El nombre del jugador no puede estar vacío” | `13-error-nombre-vacio.png` | Aprobada |
| M-14 | Nombre con coma | Escribir `Ana, Maria` e iniciar | Mensaje “no puede contener comas” | `14-error-nombre-coma.png` | Aprobada |
| M-15 | Historial inexistente | Borrar `historial.txt` y pulsar **Ver historial** | Mensaje completo, sin recortes: “Aún no existe historial.txt…” | `15-historial-inexistente.png` | Aprobada |

### Evidencia de la corrección del mensaje recortado

| Antes | Después |
|---|---|
| `15-historial-inexistente-antes.png` (texto terminado en “…”) | `15-historial-inexistente.png` (texto completo en dos líneas) |

### Evidencia de la corrección del BOM

| Antes | Después |
|---|---|
| `16-correccion-bom-antes.png` (mensaje “no contiene palabras válidas”) | `02-partida-iniciada.png` (partida iniciada con el mismo archivo) |

---

## 4. Conclusión de la ejecución

- No se presentaron fallos ni errores.
- Los dos defectos encontrados durante el desarrollo (BOM en archivos UTF-8 y
  mensaje de historial recortado) cuentan con prueba de regresión y registro de
  corrección.
- La interfaz se verificó de forma manual; el controlador y la persistencia se
  verifican de forma automatizada.
