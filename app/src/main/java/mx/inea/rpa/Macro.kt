package mx.inea.rpa

import org.json.JSONArray
import org.json.JSONObject

/** Un paso de macro: toque, pulsación larga, deslizamiento o "buscar texto y tocar". */
data class MacroStep(
    val type: String,                 // "tap" | "long" | "swipe" | "textTap"
    val x: Float = 0f,
    val y: Float = 0f,
    val x2: Float = 0f,
    val y2: Float = 0f,
    val durationMs: Long = 80,
    val delayBeforeMs: Long = 0,      // espera antes de este paso (ritmo grabado)
    val text: String = ""             // solo para textTap (ML Kit OCR)
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("type", type); put("x", x.toDouble()); put("y", y.toDouble())
        put("x2", x2.toDouble()); put("y2", y2.toDouble())
        put("durationMs", durationMs); put("delayBeforeMs", delayBeforeMs)
        put("text", text)
    }

    companion object {
        fun fromJson(o: JSONObject) = MacroStep(
            type = o.optString("type", "tap"),
            x = o.optDouble("x", 0.0).toFloat(),
            y = o.optDouble("y", 0.0).toFloat(),
            x2 = o.optDouble("x2", 0.0).toFloat(),
            y2 = o.optDouble("y2", 0.0).toFloat(),
            durationMs = o.optLong("durationMs", 80),
            delayBeforeMs = o.optLong("delayBeforeMs", 0),
            text = o.optString("text", "")
        )
    }
}

data class Macro(
    val name: String,
    val agentId: String,
    val createdAtMs: Long,
    val screenWidth: Int,
    val screenHeight: Int,
    val steps: List<MacroStep>
) {
    fun toJson(): String = JSONObject().apply {
        put("name", name); put("agentId", agentId); put("createdAtMs", createdAtMs)
        put("screenWidth", screenWidth); put("screenHeight", screenHeight)
        put("steps", JSONArray().also { arr -> steps.forEach { arr.put(it.toJson()) } })
    }.toString(2)

    companion object {
        fun fromJson(json: String): Macro {
            val o = JSONObject(json)
            val arr = o.optJSONArray("steps") ?: JSONArray()
            return Macro(
                name = o.optString("name", "macro"),
                agentId = o.optString("agentId", BuildConfig.AGENT_ID),
                createdAtMs = o.optLong("createdAtMs", 0),
                screenWidth = o.optInt("screenWidth", 0),
                screenHeight = o.optInt("screenHeight", 0),
                steps = List(arr.length()) { MacroStep.fromJson(arr.getJSONObject(it)) }
            )
        }
    }
}
