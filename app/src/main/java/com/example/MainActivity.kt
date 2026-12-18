package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ThemeColorOption
import com.example.data.ThemeModeOption
import com.example.data.VyaparRepository
import com.example.ui.AuthScreen
import com.example.ui.PasscodeLockScreen
import com.example.ui.VyaparAppShell
import com.example.ui.VyaparUiState
import com.example.ui.VyaparViewModel
import com.example.ui.theme.VyaparTheme
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
        enableEdgeToEdge()
        setContent {
            AppContent()
        }
    }
}

@Composable
fun AppContent() {
    val uid = "local_vyapar_user_id"
    key(uid) {
        val viewModel: VyaparViewModel = viewModel(
            key = uid,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY]) {
                        "APPLICATION_KEY missing from CreationExtras"
                    }
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    VyaparViewModel(
                        repository = VyaparRepository(db = db),
                        currentUserId = uid
                    )
                }
            }
        )
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val controls by viewModel.controls.collectAsStateWithLifecycle()
        val settings = (uiState as? VyaparUiState.Success)?.settings

        VyaparTheme(
            themeColor = settings?.resolvedThemeColor() ?: ThemeColorOption.VYAPAR_RED,
            themeMode = settings?.resolvedThemeMode() ?: ThemeModeOption.LIGHT
        ) {
            val requiresLock = settings != null &&
                settings.passcodeEnabled &&
                settings.passcodePin.isNotBlank() &&
                !controls.isAppUnlocked

            if (requiresLock) {
                PasscodeLockScreen(
                    businessName = settings.businessName,
                    expectedPin = settings.passcodePin,
                    onUnlocked = { viewModel.unlockApp() }
                )
            } else {
                VyaparAppShell(
                    viewModel = viewModel,
                    uiState = uiState,
                    controls = controls
                )
            }
        }
    }
}
