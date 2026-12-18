package com.tenhenry.myapplication.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.tenhenry.myapplication.R
import com.tenhenry.myapplication.data.MIN_BIRTH_YEAR
import com.tenhenry.myapplication.data.isoToDisplay
import com.tenhenry.myapplication.data.isoToMillis
import com.tenhenry.myapplication.data.millisToIso
import com.tenhenry.myapplication.data.todayIso

@Composable
fun BirthDateInput(
    value: String,
    @StringRes error: Int?,
    modifier: Modifier,
    onChange: (String) -> Unit
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val interactions = remember { MutableInteractionSource() }

    LaunchedEffect(interactions) {
        interactions.interactions.collect {
            if (it is PressInteraction.Release) showPicker = true
        }
    }

    OutlinedTextField(
        value = isoToDisplay(value),
        onValueChange = {},
        modifier = modifier,
        readOnly = true,
        label = { Text(stringResource(R.string.birth_date)) },
        trailingIcon = {
            IconButton(onClick = { showPicker = true }) {
                Icon(painterResource(R.drawable.ic_calendar), stringResource(R.string.pick_date))
            }
        },
        isError = error != null,
        supportingText = error?.let { { Text(stringResource(it)) } },
        singleLine = true,
        interactionSource = interactions
    )

    if (showPicker) {
        BirthDatePicker(value, onPick = onChange, onClose = { showPicker = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDatePicker(value: String, onPick: (String) -> Unit, onClose: () -> Unit) {
    val today = remember { todayIso() }
    val currentYear = today.take(4).toInt()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = isoToMillis(value),
        yearRange = MIN_BIRTH_YEAR..currentYear,
        selectableDates = remember {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) =
                    millisToIso(utcTimeMillis) <= today
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(
                enabled = state.selectedDateMillis != null,
                onClick = {
                    state.selectedDateMillis?.let { onPick(millisToIso(it)) }
                    onClose()
                }
            ) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = {
            TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) }
        }
    ) {
        DatePicker(state)
    }
}
