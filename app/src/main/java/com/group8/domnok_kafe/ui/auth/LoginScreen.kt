package com.group8.domnok_kafe.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group8.domnok_kafe.core.components.DomNokPrimaryButton
import com.group8.domnok_kafe.core.components.DomNokTextField
import com.group8.domnok_kafe.core.components.LatteHeroArtwork
import com.group8.domnok_kafe.core.components.PasswordRecoveryDialog
import com.group8.domnok_kafe.core.util.UiState
import com.group8.domnok_kafe.data.model.User
import com.group8.domnok_kafe.ui.theme.DomNokBrandHeader
import com.group8.domnok_kafe.ui.theme.DomNokColors

@Composable
fun LoginScreen(
    authState: UiState<User>,
    infoMessage: String?,
    onSignIn: (String, String) -> Unit,
    onForgotPassword: (String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onDismissMessages: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showRecoveryDialog by remember { mutableStateOf(false) }

    val isLoading = authState is UiState.Loading
    val errorMessage = (authState as? UiState.Error)?.message

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DomNokColors.CreamBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            DomNokBrandHeader()
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            LatteHeroArtwork(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp),
                cornerRadius = 20.dp
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Welcome back.",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Normal,
                    color = DomNokColors.EspressoDark
                )
                Text(
                    text = "Good coffee. Familiar faces. Your daily ritual.",
                    fontSize = 13.sp,
                    color = DomNokColors.MutedTaupe
                )
            }

            if (errorMessage != null || infoMessage != null) {
                val isError = errorMessage != null
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isError) DomNokColors.ErrorRed.copy(alpha = 0.1f) else DomNokColors.CompletedBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onDismissMessages)
                ) {
                    Text(
                        text = errorMessage ?: infoMessage.orEmpty(),
                        color = if (isError) DomNokColors.ErrorRed else DomNokColors.CompletedText,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                DomNokTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email address",
                    placeholder = "Enter your email",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                DomNokTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    placeholder = "Enter your password",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { if (!isLoading) onSignIn(email, password) }
                    ),
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle password visibility",
                                tint = DomNokColors.MutedTaupe,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Forgot password?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DomNokColors.RoastBrown,
                        modifier = Modifier.clickable { showRecoveryDialog = true }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DomNokPrimaryButton(
                    text = "Sign in",
                    isLoading = isLoading,
                    onClick = { onSignIn(email, password) }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clickable(onClick = onNavigateToRegister),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "New to DomNok?  Create account",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DomNokColors.RoastBrown
                    )
                }
            }
        }

        Surface(
            color = DomNokColors.PaperWhite,
            border = BorderStroke(1.dp, DomNokColors.BorderWarm),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Your next coffee is just a few taps away.",
                fontSize = 11.sp,
                color = DomNokColors.MutedTaupe,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            )
        }
    }

    if (showRecoveryDialog) {
        PasswordRecoveryDialog(
            onFillDemoAccount = {
                email = "dara@domnok.cafe"
                password = "Coffee123!"
            },
            onFillAdminDemoAccount = {
                email = "admin@domnok.cafe"
                password = "Admin123!"
            },
            onSendResetEmail = {
                onForgotPassword(email.ifBlank { "dara@domnok.cafe" })
            },
            onDismiss = { showRecoveryDialog = false }
        )
    }
}
