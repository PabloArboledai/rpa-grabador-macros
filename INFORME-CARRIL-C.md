# Informe Carril C — compilación en nube RPA Grabador Macros (2026-12-30, MST)

owner_chat: principal · equipo Ricardito · órdenes Rubén 2026-12-29 21:47 MST
(aplicar todo sin preguntar), Ricardo 2026-12-30 03:36 MST (compilar Gradle +
ML Kit, artefacto/hash/enlace) y coordinador 03:54 MST (aplicar carril B:
build.yml release firmado + secrets).

## PASS
- 🟢 Repo creado: https://github.com/PabloArboledai/rpa-grabador-macros
  (nació privado; los jobs privados murieron sin steps en 7–23 s, run
  52733261385, sin log: minutos de Actions privados no disponibles. Se pasó a
  público como Dashboarr, escaneo de secretos previo limpio, cero gasto.)
- 🟢 Push con recibo: HEAD == `git ls-remote origin refs/heads/main` en cada
  push (00d64ef → 0a5644a → a5e99c2f7248aa32f922d364ca316c0f277302fd).
- 🟢 Debug 6/6 verde: run 52734682066 (03:51:52–03:54:00 MST) tras corregir
  `setup-android` (paquete obsoleto `tools` → packages explícitos).
- 🟢 Secrets de firma cargados con `nube/scripts/subir-secrets-firma.sh`
  (solo nombres: RUBEN_KEYSTORE_BASE64/PASSWORD/ALIAS, 03:54:22–03:54:29 MST;
  valores nunca impresos). Keystore reutilizado de Dashboarr por decisión del
  coordinador.
- 🟢 `nube/github-actions/build.yml` copiado a `.github/workflows/build.yml`;
  `build-apk.yml` retirado (reversible: queda en historial git).
- 🟢 Release firmado 6/6 + job release verde: run 52735139849
  (workflow_dispatch build_type=release publish_release=true, 03:54:48–
  03:59:54 MST). apksigner verify en CI: v2=true, v3=true en los 6 APK.
- 🟢 Release: https://github.com/PabloArboledai/rpa-grabador-macros/releases/tag/rpa-20261230-105927
  Descargado a `artefactos/rpa-20261230-105927/`; `sha256sum -c SHA256SUMS.txt`
  = 6/6 OK (04:03–04:04 MST). Cada APK 45 749 536 bytes (ML Kit empaquetado).

## SHA256 (release rpa-20261230-105927)
```
bb469034fe57035edca6cc032725ef38268745fd9b2d6c51155f25c5f1d4c138  grabador-macros-estebitan-release.apk
6988a37e80ca1cf655b29edb30bb431b78ac6252ad63839a378f3efb30c4717f  grabador-macros-felipito-release.apk
338cd08d71ee2f1568a4d66bd496683976f6a15f1c09d121884b5378e84891c1  grabador-macros-nubecita-release.apk
0e94299b331b24f029c1aa21a4a142f3fd693ee585305dedf7a5a1ec29c4038d  grabador-macros-planets-release.apk
5a3328856993e3a3faadde22ca71a0a8104751a511f967d8cd54da00d169e57c  grabador-macros-ricardito-release.apk
9e8c200bc014c3420f814c419f84fbf3b512280319569bd8ab05dce34c8adddf  grabador-macros-rubencito-release.apk
```

## Errores corregidos
1. Repo privado: jobs sin steps ni log (run 52733261385) → público, cero gasto.
2. `android-actions/setup-android@v3` instalaba paquete obsoleto `tools`,
   sdkmanager exit 1 en 6/6 (run 52734220314, workflow_dispatch) → packages
   explícitos y luego build.yml del carril B sin setup-android (SDK del runner).

## CHECK
- 🟡 apksigner local no disponible en VM (sin SDK): firma verificada en CI
  (log en `artefactos/log-run-52735139849.txt`) + digest GitHub == sha256 local.
- 🟡 Sin prueba en dispositivo (no tocar Honor X8 sin orden expresa): falta
  instalar un APK, activar accesibilidad/overlay a mano, grabar/reproducir y
  textTap ML Kit en teléfono real.
- Kaggle descartado (401 hoy, carril B); no hizo falta: Actions verde.
