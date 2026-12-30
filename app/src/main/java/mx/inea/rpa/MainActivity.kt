package mx.inea.rpa

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Pantalla mínima (UI programática, sin Compose para compilar ligero en nube):
 * estado de permisos, panel flotante, reproducir última macro y
 * "buscar texto en pantalla (ML Kit) y tocarlo".
 */
class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var macroList: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        root.addView(TextView(this).apply {
            text = "Grabador Macros RPA — agente: ${BuildConfig.AGENT_ID}"
            textSize = 20f
        })
        status = TextView(this)
        root.addView(status)

        root.addView(Button(this).apply {
            text = "1. Activar accesibilidad (manual, en Ajustes)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        })
        root.addView(Button(this).apply {
            text = "2. Permitir ventana flotante"
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        })
        root.addView(Button(this).apply {
            text = "3. Mostrar panel flotante de grabación"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity, OverlayService::class.java))
                    toast("Panel flotante activo: ● Grabar / ■ Parar / ▶ Última")
                } else toast("Primero concede el permiso de ventana flotante (paso 2)")
            }
        })
        root.addView(Button(this).apply {
            text = "▶ Reproducir última macro"
            setOnClickListener {
                val macro = MacroStore.latest(this@MainActivity)
                val svc = MacroAccessibilityService.instance
                when {
                    macro == null -> toast("No hay macros guardadas todavía")
                    svc == null -> toast("Activa el servicio de accesibilidad (paso 1)")
                    else -> svc.play(macro) { _, msg -> runOnUiThread { toast(msg); refresh() } }
                }
            }
        })

        val query = EditText(this).apply { hint = "Texto a buscar en pantalla (ML Kit OCR)" }
        root.addView(query)
        root.addView(Button(this).apply {
            text = "🔍 Buscar texto y tocarlo (ML Kit)"
            setOnClickListener {
                val svc = MacroAccessibilityService.instance
                if (svc == null) toast("Activa el servicio de accesibilidad (paso 1)")
                else svc.buscarTextoYTocar(query.text.toString().trim()) { _, msg ->
                    runOnUiThread { toast(msg) }
                }
            }
        })

        macroList = TextView(this)
        root.addView(macroList)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val a11y = MacroAccessibilityService.instance != null
        val overlay = Settings.canDrawOverlays(this)
        status.text = "Accesibilidad: ${if (a11y) "✅ activa" else "❌ inactiva"} · " +
            "Ventana flotante: ${if (overlay) "✅ permitida" else "❌ sin permiso"}\n" +
            "Package: $packageName · versión ${BuildConfig.VERSION_NAME}"
        val macros = MacroStore.list(this)
        macroList.text = if (macros.isEmpty()) "\nSin macros guardadas."
        else "\nMacros guardadas (${macros.size}):\n" + macros.joinToString("\n") {
            "• ${it.name} — ${it.steps.size} pasos — ${it.screenWidth}x${it.screenHeight}"
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}
