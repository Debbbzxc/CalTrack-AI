package com.chompmunk.app.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.chompmunk.app.R
import com.chompmunk.app.data.CloudSyncState
import com.chompmunk.app.ui.components.IosGroupedBackdrop
import com.chompmunk.app.ui.components.IosGroupedSection
import com.chompmunk.app.ui.components.rememberReduceMotion
import com.chompmunk.app.ui.theme.AcornDeep
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    cloudSync: CloudSyncState,
    onSignUp: suspend (String, String) -> Result<String>,
    onSignIn: suspend (String, String) -> Result<String>,
    onSignInGoogle: suspend (Context) -> Result<String>,
    onCheckEmailVerified: suspend () -> Result<String>,
    onResendVerificationEmail: suspend () -> Result<String>,
    onSignOut: () -> Unit
) {
    var isSignUpMode by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var localInfo by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()

    fun submitEmailAuth() {
        focusManager.clearFocus()
        localError = null
        localInfo = null
        scope.launch {
            val result = if (isSignUpMode) {
                onSignUp(email, password)
            } else {
                onSignIn(email, password)
            }
            result.onSuccess { msg ->
                if (isSignUpMode) {
                    localInfo = msg
                }
            }.onFailure { err ->
                localError = err.message ?: if (isSignUpMode) "Sign-up failed." else "Sign-in failed."
            }
        }
    }

    val errorMessage = localError ?: cloudSync.error

    IosGroupedBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(AcornDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_chompmunk_mark),
                        contentDescription = "Chompmunk",
                        modifier = Modifier.size(46.dp)
                    )
                }
                Text(
                    text = "Chompmunk",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Calorie and weight log",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            IosGroupedSection(shape = RoundedCornerShape(22.dp)) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!cloudSync.isConfigured) {
                        Text(
                            text = "Firebase is not configured",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Add app/google-services.json from your Firebase project and rebuild to enable account signup.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (cloudSync.pendingVerificationEmail != null) {
                        Text(
                            text = "Confirm your email",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "We sent a confirmation link to ${cloudSync.pendingVerificationEmail}. Open the link in your inbox (or spam folder), then tap below to continue.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        localInfo?.let { info ->
                            Text(
                                text = info,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        errorMessage?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                localError = null
                                localInfo = null
                                scope.launch {
                                    onCheckEmailVerified().onFailure { err ->
                                        localError = err.message ?: "Email not verified yet."
                                    }
                                }
                            },
                            enabled = !cloudSync.isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (cloudSync.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("I've Confirmed My Email", style = MaterialTheme.typography.titleMedium)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                localError = null
                                localInfo = null
                                scope.launch {
                                    onResendVerificationEmail()
                                        .onSuccess { msg -> localInfo = msg }
                                        .onFailure { err ->
                                            localError = err.message ?: "Could not resend confirmation email."
                                        }
                                }
                            },
                            enabled = !cloudSync.isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Resend Confirmation Email")
                        }

                        TextButton(
                            onClick = {
                                localError = null
                                localInfo = null
                                onSignOut()
                            },
                            enabled = !cloudSync.isSyncing,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Use a different account")
                        }
                    } else {
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                localError = null
                            },
                            label = { Text("Email") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            enabled = !cloudSync.isSyncing,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                localError = null
                            },
                            label = { Text("Password") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            enabled = !cloudSync.isSyncing,
                            visualTransformation = if (showPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showPassword = !showPassword },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showPassword) {
                                            Icons.Rounded.VisibilityOff
                                        } else {
                                            Icons.Rounded.Visibility
                                        },
                                        contentDescription = if (showPassword) "Hide password" else "Show password"
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (!cloudSync.isSyncing) submitEmailAuth()
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        errorMessage?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = { submitEmailAuth() },
                            enabled = !cloudSync.isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (cloudSync.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                AnimatedContent(
                                    targetState = isSignUpMode,
                                    transitionSpec = {
                                        fadeIn(
                                            tween(
                                                if (reduceMotion) 0 else 180,
                                                easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
                                            )
                                        ) togetherWith fadeOut(tween(if (reduceMotion) 0 else 140))
                                    },
                                    label = "authCtaLabel"
                                ) { signUp ->
                                    Text(
                                        text = if (signUp) "Create Account" else "Sign In",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            Text(
                                text = "or",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                focusManager.clearFocus()
                                localError = null
                                scope.launch {
                                    onSignInGoogle(context).onFailure { err ->
                                        if (err !is GetCredentialCancellationException) {
                                            localError = err.message ?: "Google Sign-In failed."
                                        }
                                    }
                                }
                            },
                            enabled = !cloudSync.isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Continue with Google")
                        }

                        TextButton(
                            onClick = {
                                isSignUpMode = !isSignUpMode
                                localError = null
                            },
                            enabled = !cloudSync.isSyncing,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isSignUpMode) {
                                    "Already have an account? Sign In"
                                } else {
                                    "Don't have an account? Create Account"
                                },
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
