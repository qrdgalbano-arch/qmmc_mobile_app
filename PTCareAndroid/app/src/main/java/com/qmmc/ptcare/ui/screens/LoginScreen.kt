package com.qmmc.ptcare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.qmmc.ptcare.R
import com.qmmc.ptcare.ui.components.PtCareActionButton
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onAboutClick: () -> Unit
) {
    val colors = PtCareTheme.colors
    var email by rememberSaveable { mutableStateOf("demo.patient@qmmc.ph") }
    var password by rememberSaveable { mutableStateOf("ptcare2026") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    fun attemptLogin() {
        when {
            email.isBlank() || !email.contains("@") -> {
                errorMessage = "Please enter a valid email address."
            }
            password.length < 4 -> {
                errorMessage = "Please enter your password (at least 4 characters)."
            }
            else -> {
                errorMessage = null
                onLoginSuccess()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = PtCareDimens.ScreenHorizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top-right About App info icon (Page 23) — 48dp minimum touch target
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            IconButton(
                onClick = onAboutClick,
                modifier = Modifier.size(PtCareDimens.MinTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "About PT-CARE App",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Official QMMC + PT-CARE + TIP brand header graphic
        Image(
            painter = painterResource(id = R.drawable.img_brand_ptcare_header),
            contentDescription = "QMMC Department of Physical Medicine and Rehabilitation, PT-CARE Mobile Physical Therapy Application, in partnership with T.I.P.",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .heightIn(max = 260.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Login Form Card (Page 23)
        Surface(
            shape = RoundedCornerShape(PtCareDimens.CardCornerRadius),
            color = colors.surface,
            border = BorderStroke(
                width = if (colors.isHighContrast) PtCareDimens.HighContrastBorderWidth else 1.dp,
                color = colors.border
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Email field with visible persistent label (WCAG 3.3.2)
                Text(
                    text = "Email",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    placeholder = { Text("Enter Email", color = colors.textSecondary) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(PtCareDimens.InputCornerRadius),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.borderStrong,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Password field with show/hide toggle (WCAG 3.3.8 Accessible Authentication)
                Text(
                    text = "Password",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    placeholder = { Text("Enter Password", color = colors.textSecondary) },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.size(PtCareDimens.MinTouchTarget)
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = colors.textPrimary
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { attemptLogin() }),
                    shape = RoundedCornerShape(PtCareDimens.InputCornerRadius),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.borderStrong,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Accessible live error region (WCAG 3.3.1 & 4.1.3)
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.dangerRed,
                        modifier = Modifier.semantics {
                            liveRegion = LiveRegionMode.Polite
                        }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Login + Reset Password row (Page 23)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PtCareActionButton(
                        text = "Login",
                        onClick = { attemptLogin() },
                        containerColor = colors.darkAction,
                        contentColor = colors.onDarkAction,
                        modifier = Modifier.weight(1f)
                    )

                    TextButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .heightIn(min = PtCareDimens.MinTouchTarget)
                            .semantics { contentDescription = "Reset Password" }
                    ) {
                        Text(
                            text = "Reset Password",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Password") },
            text = {
                Text(
                    "To reset your patient password, please contact the QMMC Department of Physical Medicine and Rehabilitation or wait until backend account recovery is connected."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.heightIn(min = PtCareDimens.MinTouchTarget)
                ) {
                    Text("Close")
                }
            }
        )
    }
}
