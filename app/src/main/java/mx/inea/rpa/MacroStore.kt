package mx.inea.rpa

import android.content.Context
import java.io.File

/** Macros en JSON local: filesDir/macros/<nombre>.json (sin red, sin cuentas). */
object MacroStore {
    private fun dir(ctx: Context): File =
        File(ctx.filesDir, "macros").apply { mkdirs() }

    fun save(ctx: Context, macro: Macro): File {
        val safe = macro.name.replace(Regex("[^A-Za-z0-9_-]"), "_")
        return File(dir(ctx), "$safe.json").apply { writeText(macro.toJson()) }
    }

    fun list(ctx: Context): List<Macro> =
        dir(ctx).listFiles { f -> f.extension == "json" }
            ?.sortedByDescending { it.lastModified() }
            ?.mapNotNull { runCatching { Macro.fromJson(it.readText()) }.getOrNull() }
            ?: emptyList()

    fun latest(ctx: Context): Macro? = list(ctx).firstOrNull()
}
