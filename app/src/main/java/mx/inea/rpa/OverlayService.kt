package mx.inea.rpa

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import kotlin.math.hypot

/**
 * Panel flotante de grabación.
 *  - Botón flotante: ● Grabar / ■ Parar y guardar / ▶ Reproducir última / ✕ Cerrar.
 *  - Al grabar se añade una capa transparente a pantalla completa que captura
 *    los toques (posición, recorrido, duración y ritmo entre gestos).
 *
 * Límite honesto: mientras la capa de captura está activa, los toques los
 * recibe la capa y NO la app de debajo (Android no deja espiar toques ajenos).
 * Por eso se graba el gesto sobre la pantalla tal como se ve, y al reproducir
 * (sin capa) el gesto sí llega a la app destino.
 */
class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private var panel: LinearLayout? = null
    private var captureLayer: View? = null
    private var recording = false
    private val steps = mutableListOf<MacroStep>()
    private var lastStepEndMs = 0L
    private var downX = 0f; private var downY = 0f; private var downAt = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Falta permiso de ventana flotante", Toast.LENGTH_LONG).show()
            stopSelf(); return
        }
        showPanel()
    }

    override fun onDestroy() {
        removeCapture()
        panel?.let { runCatching { wm.removeView(it) } }
        super.onDestroy()
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

    private fun showPanel() {
        val btnRecord = Button(this).apply { text = "● Grabar" }
        val btnPlay = Button(this).apply { text = "▶ Última" }
        val btnClose = Button(this).apply { text = "✕" }
        panel = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.argb(200, 20, 20, 20))
            addView(btnRecord); addView(btnPlay); addView(btnClose)
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL; y = 80 }
        wm.addView(panel, params)

        btnRecord.setOnClickListener {
            if (!recording) {
                recording = true; steps.clear(); lastStepEndMs = SystemClock.uptimeMillis()
                btnRecord.text = "■ Parar y guardar"
                addCapture()
                Toast.makeText(this, "Grabando: haz los toques/gestos", Toast.LENGTH_SHORT).show()
            } else {
                recording = false; btnRecord.text = "● Grabar"
                removeCapture(); saveMacro()
            }
        }
        btnPlay.setOnClickListener {
            val macro = MacroStore.latest(this)
            val svc = MacroAccessibilityService.instance
            when {
                macro == null -> toast("No hay macros guardadas")
                svc == null -> toast("Activa el servicio de accesibilidad primero")
                else -> svc.play(macro) { _, msg -> toast(msg) }
            }
        }
        btnClose.setOnClickListener { stopSelf() }
    }

    private fun addCapture() {
        captureLayer = View(this).apply {
            setBackgroundColor(Color.argb(24, 255, 0, 0)) // velo rojo tenue = grabando
            setOnTouchListener { _, ev -> onCaptureTouch(ev); true }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        wm.addView(captureLayer, params)
        // El panel debe quedar encima de la capa para poder parar.
        panel?.let { wm.removeView(it); showPanelKeepState() }
    }

    private fun showPanelKeepState() {
        // Re-añade el mismo panel (con su estado/botones) sobre la capa.
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL; y = 80 }
        panel?.let { wm.addView(it, params) }
    }

    private fun removeCapture() {
        captureLayer?.let { runCatching { wm.removeView(it) } }
        captureLayer = null
    }

    private fun onCaptureTouch(ev: MotionEvent) {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.rawX; downY = ev.rawY; downAt = SystemClock.uptimeMillis()
            }
            MotionEvent.ACTION_UP -> {
                val now = SystemClock.uptimeMillis()
                val duration = now - downAt
                val dist = hypot(ev.rawX - downX, ev.rawY - downY)
                val delay = (downAt - lastStepEndMs).coerceIn(0, 30_000)
                steps += when {
                    dist > 48f -> MacroStep(
                        type = "swipe", x = downX, y = downY,
                        x2 = ev.rawX, y2 = ev.rawY,
                        durationMs = duration.coerceAtLeast(120), delayBeforeMs = delay
                    )
                    duration >= 600 -> MacroStep(
                        type = "long", x = downX, y = downY,
                        durationMs = duration, delayBeforeMs = delay
                    )
                    else -> MacroStep(
                        type = "tap", x = downX, y = downY,
                        durationMs = 80, delayBeforeMs = delay
                    )
                }
                lastStepEndMs = now
                toast("Paso ${steps.size} grabado")
            }
        }
    }

    private fun saveMacro() {
        if (steps.isEmpty()) { toast("Sin pasos, no se guardó nada"); return }
        val metrics = resources.displayMetrics
        val macro = Macro(
            name = "macro-${BuildConfig.AGENT_ID}-${System.currentTimeMillis()}",
            agentId = BuildConfig.AGENT_ID,
            createdAtMs = System.currentTimeMillis(),
            screenWidth = metrics.widthPixels,
            screenHeight = metrics.heightPixels,
            steps = steps.toList()
        )
        val file = MacroStore.save(this, macro)
        toast("Guardada ${macro.name} (${macro.steps.size} pasos) en ${file.name}")
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
