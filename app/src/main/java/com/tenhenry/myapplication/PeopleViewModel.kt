package com.tenhenry.myapplication

import android.app.Application
import android.database.SQLException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tenhenry.myapplication.data.Person
import com.tenhenry.myapplication.data.PersonDatabase
import java.text.Collator
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Event(val message: Int) {
    ADDED(R.string.message_added),
    UPDATED(R.string.message_updated),
    DELETED(R.string.message_deleted),
    ERROR(R.string.message_error)
}

class PeopleViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PersonDatabase(application)
    private val collator = Collator.getInstance(Locale.forLanguageTag("pl"))
    private val order = Comparator<Person> { a, b ->
        collator.compare(a.lastName, b.lastName).takeIf { it != 0 }
            ?: collator.compare(a.firstName, b.firstName)
    }

    private val _people = MutableStateFlow<List<Person>?>(null)
    val people = _people.asStateFlow()

    private val _events = Channel<Event>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var job: Job? = null

    init {
        execute(null) {}
    }

    fun save(person: Person) {
        if (person.id == 0L) execute(Event.ADDED) { insert(person) }
        else execute(Event.UPDATED) { update(person) }
    }

    fun delete(person: Person) = execute(Event.DELETED) { delete(person.id) }

    private fun execute(event: Event?, action: PersonDatabase.() -> Unit) {
        if (job?.isActive == true) return
        job = viewModelScope.launch {
            try {
                _people.value = withContext(Dispatchers.IO) {
                    database.action()
                    database.getAll().sortedWith(order)
                }
                event?.let { _events.send(it) }
            } catch (_: SQLException) {
                _events.send(Event.ERROR)
            }
        }
    }

    override fun onCleared() = database.close()
}
