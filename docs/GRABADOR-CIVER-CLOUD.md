# Integración en grabador.civer.cloud

Orden de Rubén: 2026-12-30 13:03 MST. Integración verificada en vivo
2026-12-30 13:10 MST.

## Dónde vive grabador.civer.cloud

- **Despliegue:** app DiscoveryWeb HMI en el Honor X7c, con servidor
  embebido en la LAN del equipo; el dominio público
  https://grabador.civer.cloud/ responde 200 con Cloudflare delante.
- **Versión viva al verificar:** v2.87.0 (la captura de Rubén de las
  13:02 MST mostraba v2.86.0; subió entre la captura y la medición).
  Login apagado, acceso directo, por decisión del equipo.
- **Fuente de datos:** la propia app en el teléfono (batería, RAM, disco,
  permisos y automatizaciones del dispositivo).
- **API pública:** `/api/health`, `/api/sections`, `/api/workflows`,
  `/api/openapi.json`, `/api/docs` (Swagger), `POST /automations` y
  `/api/backup/export|import`.
- **Código fuente del servidor:** no localizado en GitHub ni en el
  workspace de la VM; lo tiene Ricardito (el Honor X7 está con él) y se
  le pidió por la conexión del equipo el 2026-12-30 13:07 MST.

Despliegue, versión y fuente de datos son tres cosas distintas y se
nombran por separado.

## Qué quedó integrado

Ocho automatizaciones RPA creadas vía `POST /automations`, visibles en
`GET https://grabador.civer.cloud/api/workflows` (27 automatizaciones en
total; chip de Workflows en la pestaña correspondiente):

| ID | Contenido |
|---|---|
| `rpa-repo` | Enlace a este repositorio |
| `rpa-release` | Release `rpa-20261230-105927` con los APK |
| `rpa-apk-rubencito` | APK flavor rubencito (`mx.inea.rpa.rubencito`) |
| `rpa-apk-ricardito` | APK flavor ricardito (`mx.inea.rpa.ricardito`) |
| `rpa-apk-estebitan` | APK flavor estebitan (`mx.inea.rpa.estebitan`) |
| `rpa-apk-nubecita` | APK flavor nubecita (`mx.inea.rpa.nubecita`) |
| `rpa-apk-planets` | APK flavor planets (`mx.inea.rpa.planets`) |
| `rpa-apk-felipito` | APK flavor felipito (`mx.inea.rpa.felipito`) |

Cada APK mide 45,749,536 bytes, con hashes verificados y firma v2/v3.
Las tarjetas existentes y el login apagado quedaron intactos.

## Pendiente honesto

- Tarjeta o pestaña RPA visual en la interfaz con enlaces clicables:
  exige el código fuente del servidor (Ricardito) o que la interfaz
  renderice los workflows como tarjetas; hoy solo muestra el conteo.
- Prueba del APK en dispositivo real: pendiente, el Honor X7 está con
  Ricardito y el Honor X8 no se toca por orden de Rubén.

## Reversión

Borrar las ocho automatizaciones `rpa-*` o importar el respaldo previo
a la integración vía `/api/backup/import`. Nada más se tocó.
