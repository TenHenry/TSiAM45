package com.tenhenry.myapplication.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tenhenry.myapplication.R
import com.tenhenry.myapplication.data.Person
import com.tenhenry.myapplication.data.isoToDisplay

@Composable
fun PeopleListScreen(people: List<Person>?, onEdit: (Person) -> Unit) {
    PeopleList(people) { person ->
        IconButton(onClick = { onEdit(person) }) {
            Icon(
                painterResource(R.drawable.ic_edit),
                stringResource(R.string.edit_person, person.fullName)
            )
        }
    }
}

@Composable
fun DeletePersonScreen(people: List<Person>?, onDelete: (Person) -> Unit) {
    var selected by rememberSaveable { mutableStateOf<Person?>(null) }

    PeopleList(people) { person ->
        IconButton(onClick = { selected = person }) {
            Icon(
                painterResource(R.drawable.ic_delete),
                stringResource(R.string.delete_person, person.fullName),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }

    selected?.let { person ->
        ConfirmDialog(
            title = stringResource(R.string.delete_question),
            text = stringResource(R.string.delete_text, person.fullName),
            confirmLabel = stringResource(R.string.delete),
            onConfirm = {
                selected = null
                onDelete(person)
            },
            onDismiss = { selected = null }
        )
    }
}

@Composable
private fun PeopleList(people: List<Person>?, action: @Composable (Person) -> Unit) {
    if (people.isNullOrEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (people == null) CircularProgressIndicator()
            else Text(stringResource(R.string.empty_list))
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(people, key = { it.id }) { person ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(person.fullName, style = MaterialTheme.typography.titleMedium)
                        Detail(R.string.birth_date, isoToDisplay(person.birthDate))
                        Detail(R.string.phone, person.phone)
                        Detail(R.string.email, person.email)
                        Detail(R.string.address, person.address)
                    }
                    action(person)
                }
            }
        }
    }
}

@Composable
private fun Detail(@StringRes label: Int, value: String) {
    Text(
        stringResource(R.string.label_value, stringResource(label), value),
        style = MaterialTheme.typography.bodyMedium
    )
}
