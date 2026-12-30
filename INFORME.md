# Informe Carril A — RPA Grabador Macros (2026-12-30, MST)

owner_chat: principal · equipo Ricardito · órdenes Rubén 2026-12-29 21:47 MST
(aplicar todo sin preguntar) y Ricardo 2026-12-30 03:36 MST (frente RPA
Kaggle/nube, Gradle + ML Kit, una app por agente, artefacto/hash/enlace,
Graphify/Archify evidencia).

## Hecho
- Inventario previo sin duplicar: `INVENTARIO.md` (sin carpeta/skill RPA previa;
  precedente Dashboarr GitHub Actions reusado como patrón).
- App Android real y mínima en esta carpeta: grabar toques/gestos con overlay,
  guardar JSON local, reproducir con `dispatchGesture`, ML Kit Text Recognition
  on-device para localizar texto en captura y tocarlo.
- Una app por agente: 6 product flavors (rubencito, ricardito, estebitan,
  nubecita, planets, felipito) con applicationId/nombre propios.
- Build solo en nube: workflow GitHub Actions con matriz de 6 + artefactos +
  SHA256SUMS; alternativa Kaggle en `kaggle/build_kernel.py`; diagrama Mermaid
  en `docs/ARQUITECTURA.md` para Graphify/Archify.
- No compilado local (VM sin JDK/Gradle), nada en /tmp, sin tocar CiverCode ni
  Honor X8, credenciales: ninguna usada ni escrita.

## PASS / CHECK
- ✅ PASS estructura: 20 archivos, 41 001 bytes de fuentes (antes de este informe).
- ✅ PASS XML bien formado (manifest, config accesibilidad, strings) y Python
  de Kaggle parsea; 6 flavors contados en `app/build.gradle.kts`.
- ✅ PASS ML Kit declarado en Gradle y usado en código (OCR → toque), no adorno.
- 🟡 CHECK compilar: falta crear repo + push con recibo y correr el workflow
  (o kernel Kaggle) para obtener los 6 APK + hashes + enlace de artefacto.
  Sin JDK en VM no se pudo validar compilación aquí; posibles ajustes menores
  de primer build (p. ej. `canTakeScreenshot` en config, API 30+).
- 🟡 CHECK dispositivo: falta prueba real (activación manual de accesibilidad
  y overlay por el usuario, grabar/reproducir, textTap) tras el primer APK.

## Siguiente paso (coordinador)
Repo nuevo + push (skill `despliegue-push-recibo`) → workflow_dispatch →
descargar artefactos, verificar SHA256SUMS, publicar enlace/hash → prueba en
un teléfono que no sea el Honor X8 sin orden expresa.
