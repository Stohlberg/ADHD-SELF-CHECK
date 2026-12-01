package app.selfcheck.adhd.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.selfcheck.adhd.data.Content
import app.selfcheck.adhd.data.ResultStore
import app.selfcheck.adhd.data.SavedResult
import app.selfcheck.adhd.data.Settings
import app.selfcheck.adhd.data.ThemeMode
import app.selfcheck.adhd.domain.TraitAnswer
import app.selfcheck.adhd.reminder.Reminders
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = ResultStore(app)

    val results: StateFlow<List<SavedResult>> =
        store.results.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val settings: StateFlow<Settings> =
        store.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    // ---- quick check ----
    val quick = mutableStateListOf<Int?>().apply { repeat(Content.quickQuestions.size) { add(null) } }
    var quickIndex by mutableIntStateOf(0)

    // ---- full self-check ----
    val answers = mutableStateMapOf<String, TraitAnswer>()
    var traitIndex by mutableIntStateOf(0)
    /** 0 = How often, 1 = Where, 2 = How long */
    var step by mutableIntStateOf(0)

    // ---- lifestyle ----
    val lifestyle = mutableStateListOf<Int?>().apply { repeat(Content.lifestyleQuestions.size) { add(null) } }
    var lifestyleIndex by mutableIntStateOf(0)

    /** The result shown on the Results / Strategies screens. */
    var viewing by mutableStateOf<SavedResult?>(null)

    fun resetQuick() {
        for (i in quick.indices) quick[i] = null
        quickIndex = 0
    }

    fun startSelfCheck() {
        answers.clear()
        traitIndex = 0
        step = 0
        for (i in lifestyle.indices) lifestyle[i] = null
        lifestyleIndex = 0
    }

    // ---- self-check answering ----

    val currentTrait get() = Content.traits[traitIndex]
    private fun current(): TraitAnswer? = answers[currentTrait.id]

    fun setFrequency(f: Int) {
        val prev = current()
        answers[currentTrait.id] =
            if (f <= 1) TraitAnswer.RARELY
            else TraitAnswer(f, prev?.problems.orEmpty(), prev?.duration ?: 0)
    }

    fun toggleProblem(i: Int) {
        val a = current() ?: return
        val p = if (i in a.problems) a.problems - i else a.problems + i
        answers[currentTrait.id] = a.copy(problems = p)
    }

    fun setDuration(d: Int) {
        val a = current() ?: return
        answers[currentTrait.id] = a.copy(duration = d)
    }

    /** Returns true when the whole self-check is done. */
    fun next(): Boolean {
        val a = current() ?: return false
        if (step == 0 && a.isRarely || step == 2) {
            return if (traitIndex == Content.traits.lastIndex) true
            else { traitIndex++; step = 0; false }
        }
        step++
        return false
    }

    /** Returns false when already at the very start. */
    fun back(): Boolean {
        if (step > 0) { step--; return true }
        if (traitIndex == 0) return false
        traitIndex--
        val prev = current()
        step = if (prev == null || prev.isRarely) 0 else 2
        return true
    }

    val answeredCount: Int get() = Content.traits.count { it.id in answers }

    // ---- saving ----

    fun finish(onSaved: () -> Unit) {
        val result = SavedResult(System.currentTimeMillis(), answers.toMap(), lifestyle.toList())
        viewing = result
        viewModelScope.launch {
            store.add(result)
            if (settings.value.reminderOn) Reminders.schedule(getApplication())
            onSaved()
        }
    }

    fun open(result: SavedResult) { viewing = result }

    fun delete(result: SavedResult) = viewModelScope.launch { store.delete(result.timestamp) }

    fun deleteAll() = viewModelScope.launch {
        store.clearAll()
        Reminders.cancel(getApplication())
        viewing = null
    }

    // ---- settings ----

    fun setReminder(on: Boolean) = viewModelScope.launch {
        store.setReminder(on)
        if (on) { if (store.results.first().isNotEmpty()) Reminders.schedule(getApplication()) }
        else Reminders.cancel(getApplication())
    }

    fun setTheme(mode: ThemeMode) = viewModelScope.launch { store.setTheme(mode) }
    fun markAskedNotification() = viewModelScope.launch { store.markAskedNotification() }
}
