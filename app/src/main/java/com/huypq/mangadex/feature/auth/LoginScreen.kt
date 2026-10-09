package com.huypq.mangadex.feature.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.huypq.mangadex.R
import com.huypq.mangadex.core.designsystem.ErrorText
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.core.designsystem.MangaDexSpacing
import com.huypq.mangadex.core.designsystem.MangaDexTheme
import com.huypq.mangadex.core.designsystem.asString
import com.huypq.mangadex.core.designsystem.components.FieldIcon
import com.huypq.mangadex.core.designsystem.components.MangaDexTextField
import com.huypq.mangadex.core.designsystem.components.MangaDexTopBar
import com.huypq.mangadex.core.designsystem.components.PrimaryButton

/**
 * Login form: username and password fields, an inline error and a submit button.
 *
 * @param uiState state rendered by the form.
 * @param onUsernameChange called on every username edit.
 * @param onPasswordChange called on every password edit.
 * @param onTogglePasswordVisibility switches between hidden and clear-text password.
 * @param onClearUsername empties the username field.
 * @param onSubmit starts a sign-in attempt.
 * @param onNavigateBack leaves the screen.
 * @param modifier optional layout modifier.
 */
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onClearUsername: () -> Unit,
    onSubmit: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MangaDexColors.Background,
        topBar = {
            MangaDexTopBar(
                onNavigateBack = onNavigateBack,
                backContentDescription = stringResource(R.string.action_back),
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MangaDexSpacing.ScreenHorizontal),
        ) {
            val focusManager = LocalFocusManager.current

            // "Next" moves to the password field; "Done" dismisses the keyboard and submits.
            val usernameActions = remember(focusManager) {
                KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
            }
            val passwordActions = remember(focusManager, onSubmit) {
                KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        onSubmit()
                    }
                )
            }

            Spacer(modifier = Modifier.height(MangaDexSpacing.Xl))

            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MangaDexColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(MangaDexSpacing.FormGap))

            UsernameField(
                values = uiState.username,
                onValueChange = onUsernameChange,
                onClear = onClearUsername,
                enabled = !uiState.isLoading,
                keyboardActions = usernameActions,
            )

            Spacer(modifier = Modifier.height(MangaDexSpacing.FieldGap))

            PasswordField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                onToggleVisibility = onTogglePasswordVisibility,
                isPasswordVisible = uiState.isPasswordVisible,
                enabled = !uiState.isLoading,
                keyboardActions = passwordActions,
            )

            val error = uiState.error
            if (error != null) {
                Spacer(modifier = Modifier.height(MangaDexSpacing.FormGap))
                Text(
                    text = error.asString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MangaDexColors.Error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(MangaDexSpacing.FormGap))

            PrimaryButton(
                text = stringResource(R.string.login_submit),
                onClick = onSubmit,
                enabled = uiState.isSubmitEnabled,
                isLoading = uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(MangaDexSpacing.Xxl))
        }
    }
}

/** Username input with a clear button that appears once it has content. */
@Composable
private fun UsernameField(
    values: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    enabled: Boolean,
    keyboardActions: KeyboardActions,
) {
    MangaDexTextField(
        value = values,
        onValueChange = onValueChange,
        placeholder = stringResource(R.string.login_username_placeholder),
        enabled = enabled,
        keyboardOptions = UsernameKeyboardOptions,
        keyboardActions = keyboardActions,
        trailingIcon = if (values.isEmpty()) {
            null
        } else {
            {
                FieldIcon(
                    icon = Icons.Filled.Cancel,
                    contentDescription = stringResource(R.string.login_username_clear),
                    tint = MangaDexColors.OnBackground,
                    onClick = onClear,
                )
            }
        }
    )
}

/** Password input with a show/hide toggle. */
@Composable
fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    onToggleVisibility: () -> Unit,
    isPasswordVisible: Boolean,
    enabled: Boolean,
    keyboardActions: KeyboardActions,
) {
    MangaDexTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = stringResource(R.string.login_password_placeholder),
        enabled = enabled,
        visualTransformation = if (isPasswordVisible) {
            VisualTransformation.None
        } else {
            HiddenPassword
        },
        keyboardOptions = PasswordKeyboardOptions,
        keyboardActions = keyboardActions,
        trailingIcon = {
            FieldIcon(
                icon = if (isPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = stringResource(
                    if (isPasswordVisible) R.string.login_password_hide else R.string.login_password_show,
                ),
                tint = MangaDexColors.IconMuted,
                onClick = onToggleVisibility,
            )
        }
    )
}

/** Text keyboard whose "Next" action moves focus to the password field. */
private val UsernameKeyboardOptions = KeyboardOptions(
    keyboardType = KeyboardType.Text,
    imeAction = ImeAction.Next,
)

/** Password keyboard that disables suggestions and offers "Done". */
private val PasswordKeyboardOptions = KeyboardOptions(
    keyboardType = KeyboardType.Password,
    imeAction = ImeAction.Done,
)

/** Masks the password while it is not visible. */
private val HiddenPassword = PasswordVisualTransformation()

/** The empty form: the state both screenshots show before anything is typed. */
@Preview(name = "Login - empty", showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun LoginScreenEmptyPreview() {
    MangaDexTheme {
        LoginScreen(
            uiState = LoginUiState(),
            onUsernameChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onClearUsername = {},
            onSubmit = {},
            onNavigateBack = {},
        )
    }
}

/** The filled username and a validation error under the password field. */
@Preview(name = "Login - error", showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun LoginScreenErrorPreview() {
    MangaDexTheme {
        LoginScreen(
            uiState = LoginUiState(
                username = "waka",
                password = "secret123",
                error = ErrorText.Res(R.string.login_error_username_required),
            ),
            onUsernameChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onClearUsername = {},
            onSubmit = {},
            onNavigateBack = {},
        )
    }
}
