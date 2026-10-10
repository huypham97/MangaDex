package com.waka.comic.core.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.waka.comic.R

/**
 * Thông điệp hiển thị cho người dùng. Ưu tiên message do server trả (`errors[]`), nếu không có
 * thì dùng chuỗi mặc định trong strings.xml. Dùng chung cho Login và Profile.
 */
@Composable
fun AppError.asMessage(): String = serverMessage ?: when (this) {
    AppError.Network -> stringResource(R.string.error_network)
    AppError.Timeout -> stringResource(R.string.error_timeout)
    AppError.InvalidInput -> stringResource(R.string.error_invalid_input)
    AppError.InvalidCredentials -> stringResource(R.string.login_error_invalid_credentials)
    AppError.ClientConfig -> stringResource(R.string.error_client_config)
    AppError.SessionExpired, is AppError.Unauthorized -> stringResource(R.string.error_session_expired)
    is AppError.Http -> stringResource(R.string.error_server, code)
    is AppError.Unknown -> stringResource(R.string.error_unknown)
}
