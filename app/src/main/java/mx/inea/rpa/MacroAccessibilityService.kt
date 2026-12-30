package mx.inea.rpa

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Bitmap
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executors

/**
 * Corazón RPA:
 *  - Reproduce macros con dispatchGesture (toque / largo / swipe, con ritmo grabado).
 *  - Paso "textTap": captura pantalla (takeScreenshot, API 30+), corre ML Kit
 *    Text Recognition on-device, localiza el texto y toca su centro. Esto hace
 *    las macros robustas cuando un botón cambia de posición.
 *
 * Android exige que el usuario active este servicio a mano en
 * Ajustes > Accesibilidad. No hay forma legítima de auto-activarlo.
 */
class MacroAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        instance = this
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Registro pasivo opcional: clics con bounds del nodo (respaldo de la
        // captura por overlay). No se guarda nada sin que el usuario grabe.
    }

    override fun onInterrupt() {}

    // ---------- Reproducción ----------

    fun play(macro: Macro, onDone: (Boolean, String) -> Unit) {
        playStep(macro, 0, onDone)
    }

    private fun playStep(macro: Macro, index: Int, onDone: (Boolean, String) -> Unit) {
        if (index >= macro.steps.size) {
            onDone(true, "Macro '${macro.name}' reproducida (${macro.steps.size} pasos)")
            return
        }
        val step = macro.steps[index]
        handler.postDelayed({
            when (step.type) {
                "textTap" -> buscarTextoYTocar(step.text) { ok, msg ->
                    if (ok) playStep(macro, index + 1, onDone) else onDone(false, msg)
                }
                else -> gesture(step) { ok ->
                    if (ok) playStep(macro, index + 1, onDone)
                    else onDone(false, "Gesto ${index + 1} cancelado por el sistema")
                }
            }
        }, step.delayBeforeMs.coerceIn(0, 30_000))
    }

    private fun gesture(step: MacroStep, cb: (Boolean) -> Unit) {
        val path = Path().apply {
            moveTo(step.x, step.y)
            if (step.type == "swipe") lineTo(step.x2, step.y2)
        }
        val duration = when (step.type) {
            "long" -> step.durationMs.coerceAtLeast(600)
            "swipe" -> step.durationMs.coerceAtLeast(120)
            else -> step.durationMs.coerceIn(30, 400)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, duration)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        val dispatched = dispatchGesture(
            gesture,
            object : GestureResultCallback() {
                override fun onCompleted(g: GestureDescription?) = cb(true)
                override fun onCancelled(g: GestureDescription?) = cb(false)
            },
            handler
        )
        if (!dispatched) cb(false)
    }

    fun tap(x: Float, y: Float, cb: (Boolean) -> Unit = {}) =
        gesture(MacroStep(type = "tap", x = x, y = y), cb)

    // ---------- ML Kit: buscar texto en pantalla y tocarlo ----------

    fun buscarTextoYTocar(query: String, cb: (Boolean, String) -> Unit) {
        if (query.isBlank()) { cb(false, "Texto vacío"); return }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            cb(false, "Captura de pantalla requiere Android 11+ (API 30); este equipo es API ${Build.VERSION.SDK_INT}")
            return
        }
        takeScreenshot(
            Display.DEFAULT_DISPLAY,
            Executors.newSingleThreadExecutor(),
            object : TakeScreenshotCallback {
                override fun onSuccess(result: ScreenshotResult) {
                    val bitmap = Bitmap.wrapHardwareBuffer(result.hardwareBuffer, result.colorSpace)
                        ?.copy(Bitmap.Config.ARGB_8888, false)
                    result.hardwareBuffer.close()
                    if (bitmap == null) { handler.post { cb(false, "Captura sin bitmap") }; return }
                    ocrYLocalizar(bitmap, query, cb)
                }

                override fun onFailure(errorCode: Int) {
                    handler.post { cb(false, "takeScreenshot falló (código $errorCode)") }
                }
            }
        )
    }

    private fun ocrYLocalizar(bitmap: Bitmap, query: String, cb: (Boolean, String) -> Unit) {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val image = InputImage.fromBitmap(bitmap, 0)
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val box: Rect? = visionText.textBlocks
                    .flatMap { it.lines }
                    .firstOrNull { it.text.contains(query, ignoreCase = true) }
                    ?.boundingBox
                recognizer.close()
                if (box == null) {
                    cb(false, "ML Kit no encontró '$query' en pantalla")
                } else {
                    tap(box.exactCenterX(), box.exactCenterY()) { ok ->
                        cb(ok, if (ok) "Tocando '$query' en (${box.centerX()}, ${box.centerY()})"
                               else "Texto encontrado pero el toque fue cancelado")
                    }
                }
            }
            .addOnFailureListener { e ->
                recognizer.close()
                cb(false, "ML Kit OCR falló: ${e.message}")
            }
    }

    companion object {
        @Volatile var instance: MacroAccessibilityService? = null
            private set
    }
}
