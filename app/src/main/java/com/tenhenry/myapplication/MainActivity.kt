package com.tenhenry.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.tenhenry.myapplication.ui.PeopleApp
import com.tenhenry.myapplication.ui.theme.TSiAM45Theme

class MainActivity : ComponentActivity() {

    private val viewModel: PeopleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TSiAM45Theme {
                PeopleApp(viewModel)
            }
        }
    }
}
