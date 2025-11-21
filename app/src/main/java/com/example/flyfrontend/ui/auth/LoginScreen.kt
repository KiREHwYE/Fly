package com.example.flyfrontend.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flyfrontend.Constants
import com.example.flyfrontend.ui.common.FlyButton
import com.example.flyfrontend.ui.theme.Background
import com.example.flyfrontend.ui.theme.BodySize
import com.example.flyfrontend.ui.theme.FlyTextStyle
import com.example.flyfrontend.ui.theme.HeadingSize
import com.example.flyfrontend.ui.theme.MagicGreen
import com.example.flyfrontend.ui.theme.Secondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onAccountAbsence: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // form state
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // Show snackbars when message updates
    LaunchedEffect(message) {
        message?.let {
            if (it == "Logged in") {
                onLoginSuccess()
                return@LaunchedEffect
            }
            snackbarHostState.showSnackbar(it)
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Вход в личный кабинет",
                        style = FlyTextStyle.heading(HeadingSize.Sm1),
                        color = Color.Black
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors().copy(
                    containerColor = Background
                )
            )
        },
        containerColor = Background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center),
                verticalArrangement = Constants.Dimens.largeArrangement
            ) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Никнейм") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    ),
                    shape = Constants.Shapes.smallShape,
                    modifier = Modifier
                        .fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Пароль") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    shape = Constants.Shapes.smallShape,
                    modifier = Modifier
                        .fillMaxWidth()
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = "Еще нет аккаунта?",
                        style = FlyTextStyle.body(BodySize.Sm1),
                        color = Secondary,
                        modifier = Modifier
                            .clickable {
                                onAccountAbsence()
                            }
                    )
                }

                FlyButton(
                    text = "Войти",
                    enabled = !loading,
                    onClick = {
                        if (username.isBlank() || password.isBlank()) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    "Введите никнейм и пароль, чтобы войти",
                                    duration = SnackbarDuration.Short
                                )
                            }
                            return@FlyButton
                        }
                        viewModel.login(username.trim(), password)
                    }
                )
            }

            // Loading overlay
            if (loading) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.6f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            color = MagicGreen,
                            modifier = Modifier
                                .size(48.dp)
                        )
                    }
                }
            }
        }
    }
}
