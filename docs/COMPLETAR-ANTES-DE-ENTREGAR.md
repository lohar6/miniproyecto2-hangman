# Estado de la entrega

**Proyecto:** Miniproyecto 2 · Hangman
**Autor:** Lohar Stiwar Rivas Asprilla · Código 2536938
**Repositorio:** <https://github.com/lohar6/miniproyecto2-hangman>
**Video:** <https://youtu.be/Q_aZA2dHk_s>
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
| Informe PDF | `docs/informe.pdf` | Listo |
| Guion del video | `docs/guion-video.md` | Listo |
| Evidencias | `docs/evidencias/` (17 capturas + muestra de historial) | Listo |
| Video | YouTube (no listado) | Listo |
| Repositorio | GitHub | Falta el `push` |

---

## 2. Publicar en GitHub

El repositorio local ya tiene la rama `main`, el remoto configurado y los
commits hechos. Solo falta subirlo:

```powershell
git push -u origin main
```

Si pide autenticación, iniciar sesión con el navegador o usar un token de GitHub.
No escribir la contraseña de la cuenta.

Commits actuales:

| Commit | Contenido |
|---|---|
| `285fe94` | Versión final del proyecto (commit de la versión del video) |
| `f76e9b7` | Enlaces al commit en el informe y los registros |
| siguiente | Enlace del video en el informe y el README |

---

## 3. Verificación final

- [x] El PDF abre y tiene 24 páginas.
- [x] No queda ningún texto «Pendiente» en el PDF.
- [x] El enlace del video está en el PDF y en el README.
- [x] `palabras.txt` tiene las 20 palabras y no tiene BOM.
- [x] `historial.txt` no se sube (está en `.gitignore`).
- [x] `target/` no se sube (está en `.gitignore`).
- [ ] El repositorio es público y muestra el README y el PDF.
- [ ] Los enlaces del PDF abren sin iniciar sesión.

---

## 4. Notas técnicas

- **Ejecutar:** `ejecutar.bat` o `mvnw.cmd javafx:run`.
- **Probar:** `probar.bat` o `mvnw.cmd test` (39 pruebas, 0 fallos).
- **Java:** 21 o superior; el proyecto compila con `release 21`.
- **Rutas:** la aplicación busca `palabras.txt` e `historial.txt` en el directorio
  de trabajo, por eso debe ejecutarse desde la raíz del proyecto.
- **Video:** no se sube el archivo a GitHub, solo el enlace.
