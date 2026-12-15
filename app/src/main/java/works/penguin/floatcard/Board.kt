package works.penguin.floatcard

import android.content.Context
import androidx.compose.runtime.*
import org.json.JSONArray

data class Task(val title: String, val done: Boolean = false)

class Board(context: Context) {
    private val prefs = context.getSharedPreferences("cards", Context.MODE_PRIVATE)
    var note by mutableStateOf(prefs.getString("note", "").orEmpty())
        private set
    var tasks by mutableStateOf(loadTasks())
        private set
    var minutes by mutableIntStateOf(prefs.getInt("minutes", 25))
        private set
    var deadline by mutableLongStateOf(prefs.getLong("deadline", 0))
        private set
    private var paused by mutableLongStateOf(prefs.getLong("paused", minutes * 60000L))

    fun write(text: String) {
        note = text
        prefs.edit().putString("note", text).apply()
    }

    private fun loadTasks(): List<Task> {
        val rows = JSONArray(prefs.getString("tasks", "[]"))
        return List(rows.length()) {
            val row = rows.getJSONArray(it)
            Task(row.getString(0), row.getBoolean(1))
        }
    }

    fun update(items: List<Task>) {
        tasks = items
        val rows = JSONArray()
        items.forEach { rows.put(JSONArray().put(it.title).put(it.done)) }
        prefs.edit().putString("tasks", rows.toString()).apply()
    }

    // An absolute deadline restores the countdown even after process death.
    fun remaining(now: Long) = if (deadline == 0L) paused else (deadline - now).coerceAtLeast(0)

    fun reset(duration: Int = minutes) {
        minutes = duration
        paused = duration * 60000L
        deadline = 0
        saveTimer()
    }

    fun toggle() {
        val now = System.currentTimeMillis()
        val left = remaining(now)
        if (deadline > now) {
            paused = left
            deadline = 0
        } else {
            deadline = now + if (left > 0) left else minutes * 60000L
        }
        saveTimer()
    }

    private fun saveTimer() {
        prefs.edit().putLong("deadline", deadline).putLong("paused", paused)
            .putInt("minutes", minutes).apply()
    }
}
