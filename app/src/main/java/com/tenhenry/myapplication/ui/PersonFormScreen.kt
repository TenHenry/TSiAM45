package com.tenhenry.myapplication.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tenhenry.myapplication.R
import com.tenhenry.myapplication.data.Field
import com.tenhenry.myapplication.data.Person
import com.tenhenry.myapplication.data.PersonValidator

@Composable
fun PersonFormScreen(
    person: Person,
    people: List<Person>,
    onChange: (Person) -> Unit,
    onSave: (Person) -> Unit
) {
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var showDuplicate by rememberSaveable { mutableStateOf(false) }
    val errors = if (showErrors) PersonValidator.validate(person) else emptyMap()
    val requesters = remember { Field.entries.associateWith { FocusRequester() } }
    val focusManager = LocalFocusManager.current

    fun modifier(field: Field) = Modifier
        .fillMaxWidth()
        .focusRequester(requesters.getValue(field))

    fun submit() {
        showErrors = true
        val firstInvalid = PersonValidator.validate(person).keys.minOrNull()
        if (firstInvalid != null) {
            requesters.getValue(firstInvalid).requestFocus()
            return
        }
        focusManager.clearFocus()
        val normalized = person.normalized()
        if (people.any { normalized.isDuplicateOf(it) }) showDuplicate = true
        else onSave(normalized)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Input(
            label = R.string.first_name,
            value = person.firstName,
            error = errors[Field.FIRST_NAME],
            maxLength = 50,
            modifier = modifier(Field.FIRST_NAME),
            capitalization = KeyboardCapitalization.Words,
            onChange = { onChange(person.copy(firstName = it)) }
        )
        Input(
            label = R.string.last_name,
            value = person.lastName,
            error = errors[Field.LAST_NAME],
            maxLength = 50,
            modifier = modifier(Field.LAST_NAME),
            capitalization = KeyboardCapitalization.Words,
            onChange = { onChange(person.copy(lastName = it)) }
        )
        BirthDateInput(
            value = person.birthDate,
            error = errors[Field.BIRTH_DATE],
            modifier = modifier(Field.BIRTH_DATE),
            onChange = { onChange(person.copy(birthDate = it)) }
        )
        Input(
            label = R.string.phone,
            value = person.phone,
            error = errors[Field.PHONE],
            maxLength = 20,
            modifier = modifier(Field.PHONE),
            type = KeyboardType.Phone,
            onChange = { onChange(person.copy(phone = it)) }
        )
        Input(
            label = R.string.email,
            value = person.email,
            error = errors[Field.EMAIL],
            maxLength = 100,
            modifier = modifier(Field.EMAIL),
            type = KeyboardType.Email,
            onChange = { onChange(person.copy(email = it)) }
        )
        Input(
            label = R.string.address,
            value = person.address,
            error = errors[Field.ADDRESS],
            maxLength = 200,
            modifier = modifier(Field.ADDRESS),
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
            onChange = { onChange(person.copy(address = it)) }
        )
        Button(onClick = { submit() }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.save))
        }
    }

    if (showDuplicate) {
        ConfirmDialog(
            title = stringResource(R.string.duplicate_question),
            text = stringResource(R.string.duplicate_text),
            confirmLabel = stringResource(R.string.save),
            onConfirm = {
                showDuplicate = false
                onSave(person.normalized())
            },
            onDismiss = { showDuplicate = false }
        )
    }
}

@Composable
private fun Input(
    @StringRes label: Int,
    value: String,
    @StringRes error: Int?,
    maxLength: Int,
    modifier: Modifier,
    type: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(maxLength)) },
        modifier = modifier,
        label = { Text(stringResource(label)) },
        isError = error != null,
        supportingText = error?.let { { Text(stringResource(it)) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = capitalization,
            keyboardType = type,
            imeAction = imeAction
        )
    )
}
