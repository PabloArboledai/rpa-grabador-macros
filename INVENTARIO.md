# Inventario — lo existente reutilizable (2026-12-30, Carril A, owner_chat: principal)

Buscado antes de crear, para reusar y no duplicar:

| Qué | Resultado | Ruta / evidencia |
|---|---|---|
| Carpeta RPA/macro/grabador previa | ❌ No existe (`*rpa*`, `*macro*`, `*grabador*`, `*RPA*` en raíz de `~/workspace/`: sin coincidencias) | Verificado 2026-12-30 ~03:40 MST |
| Skill RPA/macro/Android/accesibilidad | ❌ Ninguna en `~/workspace/custom-skills/` (grep rpa/macro/grabador/android/accessib: vacío) | Listado de custom-skills revisado |
| Precedente Android compilado en nube | ✅ Dashboarr APK v1.25.0 compilado en GitHub Actions (ubuntu-latest, Java 17 Temurin, Gradle, artifact + Release, firma propia, verificación aapt/apksigner + sha256). Nada compilado en locales de Rubén | `~/workspace/dashboarr-build-2026-12-16/BUILD.md` |
| Patrón de firma | Keystore PKCS12 fuera de git (700/600) + Actions secrets; reutilizar el patrón, NO la llave de Dashboarr para otra app sin orden | `~/workspace/dashboarr-build-2026-12-16/private-signing/` (solo ruta, valores nunca) |
| Skill de despliegue/push | ✅ `despliegue-push-recibo`: commit+push, `git ls-remote` == HEAD, escaneo de secretos, bypass GIT_EXEC_PATH | `~/workspace/custom-skills/despliegue-push-recibo/SKILL.md` |
| Skill Kaggle | ✅ `kaggle-lab` / `kaggle-controls`: límites 12 h sesión, ~30 h GPU/sem, sin inbound; token solo por ruta/env transitorio | `~/workspace/custom-skills/kaggle-lab/SKILL.md` |
| Graficación evidencia | ✅ Skill `graficacion-graphify-archify` para diagramas; aquí se deja diagrama Mermaid en `docs/ARQUITECTURA.md` listo para graficar | `~/workspace/custom-skills/graficacion-graphify-archify/SKILL.md` |
| Honor X8 | ⛔ No tocar en este carril (orden del brief) | — |
| CiverCode | ⛔ No tocar configuraciones (orden permanente) | — |
| JDK/Gradle en la VM | ❌ No hay `java`/`gradle`/`kotlin` en PATH → no se compila local; proyecto listo para nube | Verificado 2026-12-30 |

## Conclusión
No había Grabador Macros/RPA previo: se crea desde cero en esta carpeta, reusando el
patrón probado de Dashboarr (GitHub Actions + Java 17 + Gradle + artifact/hash) y dejando
alternativa Kaggle documentada. Sin duplicar nada.
