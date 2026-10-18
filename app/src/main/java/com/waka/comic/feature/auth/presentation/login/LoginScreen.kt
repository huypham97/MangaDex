package com.waka.comic.feature.auth.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waka.comic.R
import com.waka.comic.core.common.asMessage
import com.waka.comic.core.designsystem.theme.WakaAccentEnd
import com.waka.comic.core.designsystem.theme.WakaAccentStart
import com.waka.comic.feature.auth.domain.usecase.LoginFieldError

/** Test tag cho UI test. */
object LoginTestTags {
    const val Username = "login_username"
    const val Password = "login_password"
    const val TogglePassword = "login_toggle_password"
    const val ClearUsername = "login_clear_username"
    const val Submit = "login_submit"
    const val Loading = "login_loading"
    const val Error = "login_error"
    const val Close = "login_close"
}

/**
 * Màn Login (stateless) – map từ 2 ảnh UI trong MangaDex.zip:
 *  - Nút đóng (X) góc phải trên; logo WAKA; lời chào; mô tả; 2 ô nhập (tên đăng nhập, mật khẩu có icon mắt);
 *    dòng lỗi đỏ giữa ô nhập và nút; nút "ĐĂNG NHẬP" gradient xanh ngọc; nút X xoá nội dung ô tên đăng nhập.
 *  - KHÔNG IMPLEMENT (không có API/đích): "Hỗ trợ", "Đăng ký ngay", "Quên mật khẩu?",
 *    "Hoặc đăng nhập với" Apple/Facebook/Google/Số điện thoại.
 *  - [CẦN CHỐT: ảnh nền lưới bìa sách và logo WAKA dạng ảnh – chưa có asset; hiện dùng chữ "WAKA".]
 */
@Composable
fun LoginScreen(
    state: LoginUiState,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onClearUsername: () -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val errorText = state.fieldError?.message() ?: state.submitError?.asMessage()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.systemBars),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.login_welcome),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.login_logo),
                fontSize = 64.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))

            LoginTextField(
                value = state.username,
                onValueChange = onUsernameChange,
                placeholder = stringResource(R.string.login_username_hint),
                enabled = !state.isSubmitting,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                trailingIcon = if (state.username.isNotEmpty()) {
                    {
                        IconButton(
                            onClick = onClearUsername,
                            modifier = Modifier.testTag(LoginTestTags.ClearUsername)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        MaterialTheme.colorScheme.onBackground,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.login_clear_cd),
                                    tint = MaterialTheme.colorScheme.background,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                } else {
                    null
                },
                modifier = Modifier.testTag(LoginTestTags.Username),
            )
            Spacer(Modifier.height(16.dp))
            LoginTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                placeholder = stringResource(R.string.login_password_hint),
                enabled = !state.isSubmitting,
                visualTransformation = if (state.isPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                trailingIcon = {
                    IconButton(
                        onClick = onTogglePasswordVisibility,
                        modifier = Modifier.testTag(LoginTestTags.TogglePassword),
                    ) {
                        Icon(
                            imageVector = if (state.isPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = stringResource(
                                if (state.isPasswordVisible) R.string.login_hide_password_cd else R.string.login_show_password_cd,
                            ),
                            tint = MaterialTheme.colorScheme.outline,
                        )
                    }
                },
                modifier = Modifier.testTag(LoginTestTags.Password),
            )

            if (errorText != null) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(LoginTestTags.Error),
                )
            }

            Spacer(Modifier.height(24.dp))
            val buttonShape = RoundedCornerShape(percent = 50)
            Button(
                onClick = onSubmit,
                enabled = state.canSubmit,
                shape = buttonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = Color.Transparent,
                    // Ảnh UI: khi chưa nhập, nền nút vẫn đầy màu nhưng chữ mờ đi.
                    disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f),
                ),
                contentPadding = PaddingValues(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(buttonShape)
                    .background(Brush.horizontalGradient(listOf(WakaAccentStart, WakaAccentEnd)))
                    .testTag(LoginTestTags.Submit),
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(24.dp)
                            .testTag(LoginTestTags.Loading),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.login_button),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }

        // Vẽ SAU Column để nằm trên cùng: Column fillMaxSize + verticalScroll phủ cả góc phải và nuốt thao tác chạm.
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .testTag(LoginTestTags.Close),
        ) {
            Icon(
                Icons.Filled.Close,
                contentDescription = stringResource(R.string.login_close_cd),
                tint = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

/** Ô nhập kiểu ảnh UI: nền phẳng #2C2B30, không viền. [CẦN CHỐT: trạng thái focus/error của ô nhập.] */
@Composable
private fun LoginTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        placeholder = { Text(placeholder, color = MaterialTheme.colorScheme.outline) },
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            disabledBorderColor = Color.Transparent,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            disabledTextColor = MaterialTheme.colorScheme.onSurface,
            cursorColor = MaterialTheme.colorScheme.primary,
        ),
    )
}

@Composable
private fun LoginFieldError.message(): String = stringResource(
    when (this) {
        LoginFieldError.UsernameEmpty -> R.string.login_error_username_empty
        LoginFieldError.PasswordEmpty -> R.string.login_error_password_empty
    },
)
