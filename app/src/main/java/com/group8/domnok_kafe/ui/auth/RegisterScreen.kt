package com.group8.domnok_kafe.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.ui.draw.clip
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
import com.group8.domnok_kafe.core.components.DomNokTopBar
import com.group8.domnok_kafe.core.components.TermsPrivacyDialog
import com.group8.domnok_kafe.core.util.UiState
import com.group8.domnok_kafe.data.model.User
import com.group8.domnok_kafe.ui.theme.DomNokColors

@Composable
fun RegisterScreen(
    authState: UiState<User>,
    onRegister: (String, String, String, String) -> Unit,
    onBack: () -> Unit,
    onDismissMessages: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+855 ") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(true) }
    var showTermsDialog by remember { mutableStateOf(false) }

    val isLoading = authState is UiState.Loading
    val errorMessage = (authState as? UiState.Error)?.message

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DomNokColors.CreamBackground)
    ) {
        DomNokTopBar(title = "Create account", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Your coffee, your way.",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Normal,
                    color = DomNokColors.EspressoDark
                )
                Text(
                    text = "Join DomNok and make your next pickup effortless.",
                    fontSize = 13.sp,
                    color = DomNokColors.MutedTaupe
                )
            }

            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DomNokColors.ErrorRed.copy(alpha = 0.1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onDismissMessages)
                ) {
                    Text(
                        text = errorMessage,
                        color = DomNokColors.ErrorRed,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                DomNokTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Full name",
                    placeholder = "Enter your full name",
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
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
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Phone number",
                    placeholder = "+855 · Phone number",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    )
                )
                DomNokTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    placeholder = "Create a password",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { if (acceptedTerms && !isLoading) onRegister(name, email, phone, password) }
                    ),
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle password",
                                tint = DomNokColors.MutedTaupe,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                )
                Text(
                    text = "Use at least 6 characters.",
                    fontSize = 11.sp,
                    color = DomNokColors.MutedTaupe
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (acceptedTerms) DomNokColors.EspressoDark else DomNokColors.BorderWarm)
                        .clickable { acceptedTerms = !acceptedTerms },
                    contentAlignment = Alignment.Center
                ) {
                    if (acceptedTerms) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Accepted",
                            tint = DomNokColors.CreamBackground,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Text(
                    text = "I agree to the Terms of service and Privacy policy.",
                    fontSize = 12.sp,
                    color = DomNokColors.RoastBrown,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showTermsDialog = true }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                DomNokPrimaryButton(
                    text = "Create account",
                    enabled = acceptedTerms,
                    isLoading = isLoading,
                    onClick = { onRegister(name, email, phone, password) }
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Already have an account?  Sign in",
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
                text = "A little coffee. A little happiness. Every day.",
                fontSize = 11.sp,
                color = DomNokColors.MutedTaupe,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            )
        }
    }

    if (showTermsDialog) {
        TermsPrivacyDialog(onDismiss = { showTermsDialog = false })
    }
}
