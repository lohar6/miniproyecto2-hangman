# Registro de corrección 02 · Mensaje del historial recortado

| Campo | Valor |
|---|---|
| **ID** | COR-02 |
| **Fecha** | 29 de noviembre de 2026 |
| **Responsable** | Lohar Stiwar Rivas Asprilla |
| **Módulo afectado** | `com.ahorcado.vista` |
| **Archivos** | `src/main/resources/com/ahorcado/vista/ahorcado.fxml` |
| **Severidad** | Media (mensaje incompleto, no bloqueaba el juego) |
| **Estado** | Corregido y verificado |
| **Commit** | `https://github.com/lohar6/miniproyecto2-hangman/commit/285fe94ca487f6b674219d8525c2f19be2ca8459` |

---

## 1. Síntoma

Al pulsar **Ver historial** sin que existiera `historial.txt`, el panel derecho
mostraba el texto cortado con puntos suspensivos:

```text
Aún no existe historial.txt: no hay partidas guardad…
```

El mensaje era el correcto, pero el usuario no podía leerlo completo. El mismo
riesgo existía en los mensajes largos del panel de juego (por ejemplo, el aviso de
que no se pudo guardar el resultado).

## 2. Reproducción

1. Borrar `historial.txt` (o renombrarlo).
2. Ejecutar la aplicación.
3. Pulsar **Ver historial**.
4. Observar el texto recortado en la parte inferior de la tarjeta derecha.

**Resultado observado:** el `Label` mostraba una sola línea y terminaba en “…”.

## 3. Causa raíz

En `ahorcado.fxml`, los mensajes usaban `wrapText="true"`, pero no tenían ancho
preferido ni altura mínima reservada:

```xml
<Label fx:id="lblEstadoHistorial"
       text="Pulsa Ver historial para consultar las partidas."
       styleClass="mensaje"
       wrapText="true"/>
```

El contenedor calculaba la altura con una sola línea. Al recibir un texto más
largo, JavaFX aplicaba el recorte con puntos suspensivos (`ellipsis`) en lugar de
crecer. El problema se agravaba porque el mensaje del historial compite por
espacio con la tabla y el botón.

## 4. Corrección aplicada

Se reservó ancho y altura para dos líneas en ambos mensajes, de modo que el texto
se ajuste y el layout no lo recorte.

**`lblMensaje` (panel de juego)**

```xml
<Label fx:id="lblMensaje"
       text="Escribe tu nombre y pulsa Nueva partida."
       styleClass="mensaje"
       wrapText="true"
       prefWidth="540"
       maxWidth="540"
       minHeight="56"/>
```

**`lblEstadoHistorial` (panel de historial)**

```xml
<Label fx:id="lblEstadoHistorial"
       text="Pulsa Ver historial para consultar las partidas."
       styleClass="mensaje"
       wrapText="true"
       prefWidth="310"
       maxWidth="310"
       minHeight="56"/>
```

`minHeight="56"` cubre dos líneas con el tamaño de fuente usado (13 px y
interlineado). `prefWidth`/`maxWidth` obligan a que el texto se ajuste dentro del
ancho real de la tarjeta en lugar de desbordarse.

## 5. Pruebas

La corrección es de maquetación, por lo que se verificó con inspección visual
comparando el antes y el después en la aplicación real.

| Caso | Antes | Después |
|---|---|---|
| Historial inexistente | Texto cortado con “…” | Texto completo en dos líneas |
| Mensaje de victoria/derrota | Una línea | Se ajusta sin recortes |
| Error de guardado | Riesgo de recorte | Se muestra completo |

Las 39 pruebas automatizadas siguen aprobadas; la suite no depende del layout.

```text
Tests run: 39, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## 6. Evidencias

| Antes | Después |
|---|---|
| ![Antes](../evidencias/15-historial-inexistente-antes.png) | ![Después](../evidencias/15-historial-inexistente.png) |

- `docs/evidencias/15-historial-inexistente-antes.png`: mensaje terminado en “…”.
- `docs/evidencias/15-historial-inexistente.png`: mensaje completo tras el ajuste.

## 7. Lecciones aprendidas

- `wrapText="true"` no garantiza que un `Label` crezca: el contenedor también
  necesita altura disponible.
- Los mensajes variables (errores, nombres de archivo, resultados) deben probarse
  con el texto más largo posible, no solo con el texto por defecto del FXML.
- Las correcciones visuales requieren evidencia de antes y después para poder
  evaluarse objetivamente.
