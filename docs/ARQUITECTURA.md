# Arquitectura — Grabador Macros RPA (evidencia para Graphify/Archify)

```mermaid
flowchart TD
    subgraph Telefono["Teléfono Android (minSdk 26)"]
        MA[MainActivity<br/>permisos + lista + buscar texto]
        OV[OverlayService<br/>panel flotante + capa de captura]
        A11Y[MacroAccessibilityService<br/>dispatchGesture + takeScreenshot]
        ML[ML Kit Text Recognition<br/>on-device, sin red]
        STORE[(filesDir/macros/*.json)]
        MA -->|startService| OV
        OV -->|graba toques/gestos| STORE
        MA -->|reproducir última| A11Y
        OV -->|▶ última| A11Y
        STORE --> A11Y
        A11Y -->|captura API 30+| ML
        ML -->|centro del texto| A11Y
        A11Y -->|gestos| APPS[Apps destino]
    end
    subgraph Nube["Compilación en nube (nunca local)"]
        GH[GitHub Actions<br/>matriz 6 flavors]
        KG[Kaggle kernel<br/>alternativa]
        GH --> APK[6 APK debug + SHA256SUMS]
        KG --> APK
    end
    APK -->|instalar| Telefono
```

## Una app por agente (product flavors, dimensión `agente`)

| Flavor | applicationId | Nombre visible |
|---|---|---|
| rubencito | `mx.inea.rpa.rubencito` | Macros Rubencito |
| ricardito | `mx.inea.rpa.ricardito` | Macros Ricardito |
| estebitan | `mx.inea.rpa.estebitan` | Macros Estebitan |
| nubecita | `mx.inea.rpa.nubecita` | Macros Nubecita |
| planets | `mx.inea.rpa.planets` | Macros Planets |
| felipito | `mx.inea.rpa.felipito` | Macros Felipito |

Mismo código, instalables lado a lado; cada una guarda sus macros en su propio
`filesDir` (aisladas por Android). `BuildConfig.AGENT_ID` identifica al agente
en cada macro JSON.
