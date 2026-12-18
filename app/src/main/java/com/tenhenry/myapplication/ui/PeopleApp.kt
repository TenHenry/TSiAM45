package com.tenhenry.myapplication.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.tenhenry.myapplication.Event
import com.tenhenry.myapplication.PeopleViewModel
import com.tenhenry.myapplication.R
import com.tenhenry.myapplication.data.Person
import kotlinx.coroutines.launch

enum class Screen(@StringRes val title: Int) {
    HOME(R.string.title_home),
    ADD(R.string.title_add),
    LIST(R.string.title_list),
    DELETE(R.string.title_delete),
    EDIT(R.string.title_edit)
}

private enum class Tab(val screen: Screen, @StringRes val label: Int, @DrawableRes val icon: Int) {
    ADD(Screen.ADD, R.string.tab_add, R.drawable.ic_add),
    LIST(Screen.LIST, R.string.tab_list, R.drawable.ic_list),
    DELETE(Screen.DELETE, R.string.tab_delete, R.drawable.ic_delete)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleApp(viewModel: PeopleViewModel) {
    val people by viewModel.people.collectAsState()
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var original by rememberSaveable { mutableStateOf(Person()) }
    var draft by rememberSaveable { mutableStateOf(Person()) }
    var discardTarget by rememberSaveable { mutableStateOf<Screen?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    fun open(target: Screen, person: Person = Person()) {
        original = person
        draft = person
        screen = target
    }

    fun navigate(target: Screen) {
        if (target == screen) return
        if (draft != original) discardTarget = target else open(target)
    }

    fun goBack() = navigate(if (screen == Screen.EDIT) Screen.LIST else Screen.HOME)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event == Event.ADDED || event == Event.UPDATED) open(Screen.LIST)
            scope.launch {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar(resources.getString(event.message))
            }
        }
    }

    BackHandler(enabled = screen != Screen.HOME) { goBack() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(screen.title)) },
                navigationIcon = {
                    if (screen != Screen.HOME) {
                        IconButton(onClick = { goBack() }) {
                            Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = screen == tab.screen,
                        onClick = { navigate(tab.screen) },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(stringResource(tab.label)) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
        ) {
            when (screen) {
                Screen.HOME -> HomeScreen(onNavigate = { navigate(it) })
                Screen.ADD, Screen.EDIT -> PersonFormScreen(
                    person = draft,
                    people = people.orEmpty(),
                    onChange = { draft = it },
                    onSave = viewModel::save
                )
                Screen.LIST -> PeopleListScreen(people, onEdit = { open(Screen.EDIT, it) })
                Screen.DELETE -> DeletePersonScreen(people, onDelete = viewModel::delete)
            }
        }
    }

    discardTarget?.let { target ->
        ConfirmDialog(
            title = stringResource(R.string.discard_question),
            text = stringResource(R.string.discard_text),
            confirmLabel = stringResource(R.string.discard),
            onConfirm = {
                discardTarget = null
                open(target)
            },
            onDismiss = { discardTarget = null }
        )
    }
}
