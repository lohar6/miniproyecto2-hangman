# Estado de la entrega

**Proyecto:** Miniproyecto 2 · Hangman
**Autor:** Lohar Stiwar Rivas Asprilla
**Repositorio:** <https://github.com/lohar6/miniproyecto2-hangman>
**Informe:** `docs/informe.pdf` (24 páginas)

---

## 1. Entregables

| Entregable | Archivo | Estado |
|---|---|---|
| Código fuente | `src/` | Listo |
| Archivo de palabras | `palabras.txt` (20 palabras) | Listo |
| Diagrama UML | `docs/uml/clases.png` + vistas `modelo`, `mvc`, `persistencia` | Listo |
| Matriz de pruebas | `docs/matriz-pruebas.md` | Listo |
| Registro de corrección 1 | `docs/correcciones/registro-01-bom-palabras.md` | Listo |
| Registro de corrección 2 | `docs/correcciones/registro-02-mensaje-historial.md` | Listo |
| Informe PDF | `docs/informe.pdf` | Listo, falta el enlace del video |
| Guion del video | `docs/guion-video.md` | Listo |
| Evidencias | `docs/evidencias/` (17 capturas + muestra de historial) | Listo |
| Repositorio | GitHub | Listo para publicar |
| Video | YouTube (no listado) | **Pendiente de grabar** |

---

## 2. Único pendiente: el video

1. Avisar antes de grabar para dejar `palabras.txt` con la palabra `palabra`.
2. Grabar siguiendo `docs/guion-video.md` (6 a 7 minutos).
3. Subirlo a YouTube como **no listado**.
4. Enviar el enlace para reemplazar el texto «Pendiente de publicar en YouTube»
   del informe, el README y este documento.
5. Regenerar el PDF:

```powershell
powershell -ExecutionPolicy Bypass -File docs\generar-informe.ps1
```

---

## 3. Publicar en GitHub

Ejecutar desde la carpeta del proyecto, una línea a la vez:

```powershell
git add .
git status
git commit -m "Miniproyecto 2 Hangman: version final"
git branch -M main
git remote add origin https://github.com/lohar6/miniproyecto2-hangman.git
git push -u origin main
```

`git status` debe mostrar solo archivos con `A` y ningún `??`. Nunca deben
aparecer `target/`, `.idea/` ni `historial.txt`.

Si el remoto ya existe, usar:

```powershell
git remote set-url origin https://github.com/lohar6/miniproyecto2-hangman.git
```

---

## 4. Verificación final

- [ ] El PDF abre y tiene 24 páginas.
- [ ] No queda ningún texto «Pendiente».
- [ ] Los enlaces del repositorio y del video abren.
- [ ] `palabras.txt` tiene las 20 palabras y no tiene BOM.
- [ ] `historial.txt` no se sube (está en `.gitignore`).
- [ ] `target/` no se sube (está en `.gitignore`).
- [ ] El repositorio es público y muestra el README y el PDF.

---

## 5. Notas técnicas

- **Ejecutar:** `ejecutar.bat` o `mvnw.cmd javafx:run`.
- **Probar:** `probar.bat` o `mvnw.cmd test` (39 pruebas, 0 fallos).
- **Java:** 21 o superior; el proyecto compila con `release 21`.
- **Rutas:** la aplicación busca `palabras.txt` e `historial.txt` en el directorio
  de trabajo, por eso debe ejecutarse desde la raíz del proyecto.
- **Video:** no se sube el archivo a GitHub, solo el enlace.
