# Guion del video · Miniproyecto 2 Hangman

**Autor:** Lohar Stiwar Rivas Asprilla · Código 2536938
**Curso:** Programación Orientada a Eventos · Universidad del Valle
**Docente:** Paola J. Rodríguez Carrillo
**Video publicado:** <https://youtu.be/Q_aZA2dHk_s>
**Duración objetivo:** 7:00 a 7:30
**Formato:** 1920 × 1080, 30 fps, audio claro, **cámara encendida** (lo exige el enunciado).
**Preparación:** `palabras.txt` con una sola línea: `palabra`. Sin `historial.txt`.
La aplicación abierta en 1200 × 620, el diagrama UML listo y el editor de texto preparado.

> **Consejo:** ensaya una vez completo. Graba primero la demo sin audio, comprueba
> que los mensajes y el archivo se leen bien, y luego narra sobre el video.

---

## Antes de grabar (checklist)

- [ ] Cámara encendida y encuadrada; micrófono probado.
- [ ] `palabras.txt` contiene solo `palabra`.
- [ ] `historial.txt` no existe.
- [ ] La aplicación abre completa, sin ventanas encima.
- [ ] `docs/uml/clases.png` abierto para el minuto 0:25.
- [ ] `VistaJuegoController.java`, `JuegoController.java` y `Partida.java` abiertos.
- [ ] Terminal abierta en la raíz del proyecto.
- [ ] Bloc de notas cerrado (se abrirá durante el video).
- [ ] Notificaciones y pestañas del escritorio cerradas.
- [ ] Guion leído una vez.

---

## Mapa del video

| Tiempo | Qué se ve | Qué demuestra |
|---|---|---|
| 0:00–0:25 | Cámara + título | Presentación |
| 0:25–1:05 | UML final | Organización y MVC |
| 1:05–1:25 | Pantalla inicial | Nombre y arranque |
| 1:25–2:25 | Partida con `Sara` | Acierto, fallo, repetida, inválida |
| 2:25–3:00 | Victoria | Fin de partida y bloqueo |
| 3:00–3:40 | `historial.txt` abierto | Formato y *append* |
| 3:40–4:25 | Partida con `Luis` | Derrota al sexto error |
| 4:25–5:00 | Dos líneas + reconsulta | Se conserva y no se duplica |
| 5:00–5:45 | Errores de archivo y nombre | La app no se cierra |
| 5:45–6:30 | Código | Recorrido del evento y persistencia |
| 6:30–6:55 | `mvnw.cmd test` | 39 pruebas |
| 6:55–7:20 | Correcciones y aporte | BOM, mensaje y aprendizaje |
| 7:20–7:30 | Cierre | Enlaces y despedida |

---

## 0:00 – 0:25 · Presentación

**Pantalla:** cámara encendida; al lado, el título del proyecto.

**Narración:**

> “Hola, soy Lohar Stiwar Rivas Asprilla, código 2536938. Este es el Miniproyecto 2
> de Programación Orientada a Eventos: el juego del ahorcado en JavaFX. Voy a
> mostrar el juego, la arquitectura MVC, el recorrido de un evento de teclado, las
> pruebas y las dos correcciones documentadas.”

---

## 0:25 – 1:05 · Organización y diagrama de clases final

**Pantalla:** `docs/uml/clases.png` a pantalla completa.

**Narración:**

> “Antes de programar dividí el trabajo en tareas verificables. Primero extraje los
> requisitos y los escenarios de prueba; después implementé el modelo `Partida` y
> sus pruebas; luego la persistencia en archivos; después el controlador; y al
> final la vista JavaFX y la documentación. Cada tarea la cerraba con una
> verificación antes de pasar a la siguiente.
>
> Este es el diagrama de clases final. El modelo aplica las reglas y no conoce
> JavaFX ni los archivos. La persistencia está detrás de interfaces:
> `PalabrasArchivo` e `HistorialArchivo` implementan los repositorios. El
> controlador coordina y tampoco depende de JavaFX, por eso se puede probar con
> JUnit. La vista está en FXML y dibuja el ahorcado en un `Canvas`. El diagrama
> completo está en los anexos del informe.”

**Señalar:** `Partida`, `JuegoController`, `VistaJuego`, `PalabrasArchivo`,
`HistorialArchivo`.

---

## 1:05 – 1:25 · Pantalla inicial

**Acción:** escribir `Sara` y pulsar **Nueva partida**.

**Narración:**

> “Escribo Sara y pulso Nueva partida. El nombre es obligatorio y no puede contener
> comas, porque el historial usa la coma como separador. Al iniciar se lee
> `palabras.txt`, se elige una palabra al azar y aparecen seis intentos.”

---

## 1:25 – 2:25 · Acierto, fallo, letra repetida y entrada inválida

**Acción:** teclear `a`.

> “Tecleo la A directamente, sin escribirla en un campo ni pulsar Enter. Aparece en
> todas sus posiciones: en `palabra`, las posiciones 2, 4 y 7. No se descuenta
> intento porque es un acierto.”

**Acción:** teclear `z`.

> “La Z no está. Se descuenta un intento: quedan 5 de 6 y el ahorcado dibuja la
> cabeza.”

**Acción:** teclear `z` otra vez.

> “Si repito la Z, el sistema avisa que ya fue probada y no descuenta otro intento.
> Sigue en 5.”

**Acción:** teclear `1`.

> “Si escribo un carácter que no es letra, como el 1, aparece un mensaje de entrada
> inválida y tampoco se descuenta intento.”

---

## 2:25 – 3:00 · Victoria y bloqueo

**Acción:** teclear `p`, `l`, `b`, `r` hasta completar `palabra`.

> “Al descubrir todas las letras, el estado cambia a Victoria. Se revela la palabra
> secreta y la partida deja de procesar jugadas.”

**Acción:** teclear `x` para mostrar el bloqueo.

> “Si tecleo otra letra, el sistema indica que la partida ya terminó. El resultado
> se guarda una sola vez en `historial.txt`.”

---

## 3:00 – 3:40 · Historial y archivo

**Acción:** pulsar **Ver historial** y luego abrir `historial.txt` en el Bloc de notas.

> “La tabla muestra las partidas guardadas. Cada fila tiene nombre, palabra,
> resultado y errores. Abro `historial.txt` para mostrar el archivo real: aquí está
> la línea `Sara,palabra,Victoria,1`. Se escribió al final, sin borrar nada. El
> archivo se abre en modo *append*, por eso las líneas anteriores se conservan.”

---

## 3:40 – 4:25 · Derrota al sexto error

**Acción:** escribir `Luis`, pulsar **Nueva partida** y teclear `c`, `d`, `e`, `f`,
`g`, `h`.

> “Juego otra partida con Luis y fallo seis veces con letras que no están en la
> palabra: c, d, e, f, g y h. Al sexto error el estado es Derrota, se revela la
> palabra y se guarda el registro con seis errores.”

---

## 4:25 – 5:00 · Dos partidas: se conserva y no se duplica

**Acción:** abrir `historial.txt` en el Bloc de notas.

> “Ahora el archivo tiene dos líneas: la de Sara y la de Luis. La primera se
> conservó. El formato es exactamente `nombre,palabra,resultado,errores`.”

**Acción:** volver a la aplicación y pulsar **Ver historial**.

> “Vuelvo a consultar el historial y aparecen dos filas, no tres. La partida se
> guardó una sola vez, aunque después de terminar se hayan tecleado más letras.”

---

## 5:00 – 5:45 · Errores de archivo y de nombre

**Acción:** en el Explorador, renombrar `palabras.txt` a `palabras.bak` y pulsar
**Nueva partida**.

> “Si el archivo de palabras no existe, la partida no inicia y se muestra un
> mensaje claro. La aplicación no se cierra y Nueva partida queda disponible para
> reintentar.”

**Acción:** restaurar `palabras.txt`, borrar el nombre y pulsar **Nueva partida**.

> “El nombre vacío se rechaza antes de leer el archivo.”

**Acción:** escribir `Ana, Maria` y pulsar **Nueva partida**.

> “Y un nombre con coma también se rechaza, para no romper el formato del historial.
> Los casos de archivo vacío y sin palabras válidas están en la matriz de pruebas y
> en las capturas.”

---

## 5:45 – 6:30 · Recorrido del evento y código

**Pantalla:** `VistaJuegoController.java`, luego `JuegoController.java`, luego
`Partida.java`.

**Narración:**

> “Este es el recorrido de una tecla. En `VistaJuegoController.initialize()`
> registré un filtro de escena con `addEventFilter(KeyEvent.KEY_TYPED,
> this::procesarTecla)`. Cuando tecleo una letra, JavaFX genera el evento,
> `procesarTecla` toma el carácter, lo consume para que no se escriba en el campo y
> llama a `JuegoController.manejarLetra`.
>
> El controlador delega la regla en `Partida.probarLetra`, que valida si es letra,
> controla las repetidas y descuenta solo los fallos nuevos. El resultado vuelve al
> controlador, que llama a `mostrarEstado`. La vista construye un `EstadoJuego` y
> redibuja: `dibujarCasillas` actualiza los `Label` de cada letra,
> `dibujarAhorcado` pinta el `Canvas` y el contador de intentos cambia. Ese es el
> recorrido completo: evento de JavaFX, controlador, modelo y vuelta a la vista.
>
> `palabras.txt` se lee en `iniciarPartida`: el controlador llama a
> `repositorioPalabras.cargar()` y `PalabrasArchivo` abre el archivo en UTF-8 y
> elimina el BOM.
>
> El resultado se agrega una sola vez porque `guardarResultadoUnaVez()` comprueba
> la bandera `registroGuardado`: la primera vez escribe y la marca; las jugadas
> posteriores no vuelven a escribir. Y las líneas anteriores se conservan porque
> `HistorialArchivo.agregar` usa `StandardOpenOption.CREATE` y
> `StandardOpenOption.APPEND`.”

---

## 6:30 – 6:55 · Pruebas automatizadas

**Acción:** en la terminal, ejecutar `mvnw.cmd test` y mostrar el resumen.

> “Las pruebas se ejecutan con Maven Wrapper. Son 39: 9 del modelo, 17 del
> controlador y 13 de persistencia. Todas aprueban, sin fallos. El controlador se
> prueba con dobles de la vista y de los repositorios, sin abrir JavaFX. La matriz
> completa, con los 15 casos manuales, está en `docs/matriz-pruebas.md`.”

---

## 6:55 – 7:20 · Correcciones, aporte y aprendizaje

**Pantalla:** `docs/correcciones/registro-01-bom-palabras.md` o la página del
informe. Luego, el método `guardarResultadoUnaVez()` en `JuegoController.java`.

> “Documenté dos correcciones reales. La primera: un archivo UTF-8 con BOM hacía
> que la primera palabra se descartara; agregué la limpieza del BOM y dos pruebas
> de regresión. La segunda: el mensaje del historial se recortaba; ajusté el layout
> y guardé la evidencia de antes y después.
>
> Mi aporte principal fue la garantía de guardado único y las reglas en `Partida`:
> el controlador no vuelve a escribir la partida y el modelo concentra los
> intentos, las repetidas y las entradas inválidas. Está enlazado en el informe,
> sección 1.6.
>
> Lo que mejor comprendí fue el recorrido de un evento de JavaFX y el efecto de la
> codificación en los archivos. Una mejora pendiente es agregar la fecha al
> registro del historial y permitir filtrarlo.”

---

## 7:20 – 7:30 · Cierre

**Pantalla:** pantalla inicial o diapositiva final con los enlaces.

> “El proyecto incluye el código, `palabras.txt`, el diagrama UML, la matriz de
> pruebas, los dos registros de corrección, el informe en PDF y este video. El
> código está en github.com/lohar6/miniproyecto2-hangman. Gracias por su atención.”

---

## Tomas de apoyo (opcional)

| Toma | Duración | Uso |
|---|---|---|
| UML con zoom a cada capa | 8 s | Explicar MVC y persistencia |
| `historial.txt` abierto en el editor | 6 s | Mostrar el formato y el *append* |
| Reporte de Surefire | 5 s | Respaldo de las 39 pruebas |
| Captura `16-correccion-bom-antes.png` | 4 s | Antes de la corrección del BOM |

---

## Frases que no se deben olvidar

- “Letra repetida o dato inválido **no** descuenta intento.”
- “Al acertar se revelan **todas** las posiciones.”
- “El historial se escribe con *append*: nunca se borra lo anterior.”
- “El controlador no depende de JavaFX.”
- “La persistencia está detrás de interfaces.”
- “39 pruebas automatizadas, 0 fallos.”
- “La partida se guarda una sola vez.”

---

## Si preguntan por qué hay persistencia si el patrón es MVC

> “MVC organiza la interfaz, el modelo y el control. La persistencia no es una
> cuarta letra: es la infraestructura que implementa los repositorios que usa el
> controlador. Está detrás de interfaces para que el modelo no dependa de los
> archivos y las pruebas no necesiten disco.”

---

## Publicación y cierre

1. Subir el video a YouTube como **no listado**.
2. Copiar el enlace.
3. Enviarlo para actualizar el informe, el README y este documento.
4. Regenerar el PDF con `docs/generar-informe.ps1`.

---

## Después de grabar (importante)

Al grabar se usa un `palabras.txt` de prueba con una sola palabra. Antes de
entregar hay que dejarlo como estaba:

1. Restaurar `palabras.txt` con las **20 palabras** del proyecto (una por línea,
   UTF-8 sin BOM).
2. Borrar `historial.txt` (se crea al jugar; no se entrega).
3. Ejecutar `probar.bat` y confirmar `Tests run: 39`.
4. Abrir `ejecutar.bat` una vez para comprobar que la partida inicia con el
   archivo completo.
5. Regenerar el PDF si se cambió algún dato del informe.
