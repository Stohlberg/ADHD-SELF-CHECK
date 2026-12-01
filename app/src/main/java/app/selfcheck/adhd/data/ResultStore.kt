package app.selfcheck.adhd.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.selfcheck.adhd.domain.TraitAnswer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** A saved self-check. Answers are kept so results can be recomputed if the wording or rules change. */
data class SavedResult(
    val timestamp: Long,
    val answers: Map<String, TraitAnswer>,
    val lifestyle: List<Int?>,
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class Settings(
    val reminderOn: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val askedNotificationPermission: Boolean = false,
)

private val Context.store: DataStore<Preferences> by preferencesDataStore(name = "selfcheck")

/** Everything is stored on the device with DataStore. Nothing leaves the phone. */
class ResultStore(private val context: Context) {

    private val kResults = stringPreferencesKey("results")
    private val kReminder = booleanPreferencesKey("reminder_on")
    private val kTheme = stringPreferencesKey("theme_mode")
    private val kAsked = booleanPreferencesKey("asked_notif")

    val results: Flow<List<SavedResult>> = context.store.data.map { p ->
        Codec.decodeAll(p[kResults].orEmpty())
    }

    val settings: Flow<Settings> = context.store.data.map { p ->
        Settings(
            reminderOn = p[kReminder] ?: true,
            themeMode = p[kTheme]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            askedNotificationPermission = p[kAsked] ?: false,
        )
    }

    suspend fun add(result: SavedResult) {
        context.store.edit { p ->
            val all = Codec.decodeAll(p[kResults].orEmpty()) + result
            p[kResults] = Codec.encodeAll(all)
        }
    }

    suspend fun delete(timestamp: Long) {
        context.store.edit { p ->
            val all = Codec.decodeAll(p[kResults].orEmpty()).filterNot { it.timestamp == timestamp }
            p[kResults] = Codec.encodeAll(all)
        }
    }

    suspend fun clearAll() {
        context.store.edit { it.remove(kResults) }
    }

    suspend fun setReminder(on: Boolean) = context.store.edit { it[kReminder] = on }
    suspend fun setTheme(mode: ThemeMode) = context.store.edit { it[kTheme] = mode.name }
    suspend fun markAskedNotification() = context.store.edit { it[kAsked] = true }
}

/**
 * Plain-text format, one result per line:
 *   timestamp|A1=f.mask.d,A2=...|l1,l2,l3,l4
 * mask = bitmask of problem areas; "-" = unanswered lifestyle item.
 */
object Codec {
    fun encodeAll(list: List<SavedResult>): String = list.joinToString("\n") { encode(it) }

    fun decodeAll(text: String): List<SavedResult> =
        text.lineSequence().filter { it.isNotBlank() }.mapNotNull { decode(it) }.sortedBy { it.timestamp }.toList()

    fun encode(r: SavedResult): String {
        val ans = r.answers.entries.joinToString(",") { (id, a) ->
            val mask = a.problems.fold(0) { m, i -> m or (1 shl i) }
            "$id=${a.frequency}.$mask.${a.duration}"
        }
        val life = r.lifestyle.joinToString(",") { it?.toString() ?: "-" }
        return "${r.timestamp}|$ans|$life"
    }

    fun decode(line: String): SavedResult? = runCatching {
        val parts = line.split("|")
        val ts = parts[0].toLong()
        val answers = parts.getOrElse(1) { "" }.split(",").filter { it.contains("=") }.associate { item ->
            val (id, v) = item.split("=")
            val (f, mask, d) = v.split(".").map { it.toInt() }
            id to TraitAnswer(f, (0..3).filter { mask and (1 shl it) != 0 }.toSet(), d)
        }
        val life = parts.getOrElse(2) { "" }.split(",").filter { it.isNotEmpty() }.map { it.toIntOrNull() }
        SavedResult(ts, answers, life)
    }.getOrNull()
}
