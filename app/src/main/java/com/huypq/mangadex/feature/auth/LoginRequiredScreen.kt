package com.huypq.mangadex.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.huypq.mangadex.R
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.core.designsystem.MangaDexSpacing
import com.huypq.mangadex.core.designsystem.MangaDexTheme
import com.huypq.mangadex.core.designsystem.components.PrimaryButton

/**
 * Sign-in prompt that [AuthGate] shows in place of protected content.
 *
 * @param onLoginRequested called when the user asks to sign in.
 * @param modifier optional layout modifier.
 * @param message explanation shown under the title.
 */
@Composable
fun LoginRequiredScreen(
    onLoginRequested: () -> Unit,
    modifier: Modifier = Modifier,
    message: String = stringResource(R.string.auth_gate_message),
) {
    val actionLabel = stringResource(R.string.auth_gate_action)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MangaDexColors.Background)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = actionLabel,
                onClick = onLoginRequested,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = MangaDexSpacing.ScreenHorizontal,
                    vertical = MangaDexSpacing.Xl,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.auth_gate_title),
                style = MaterialTheme.typography.titleMedium,
                color = MangaDexColors.OnBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(MangaDexSpacing.Sm))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MangaDexColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(MangaDexSpacing.Xl))
            PrimaryButton(text = actionLabel, onClick = onLoginRequested)
        }
    }
}

@Preview(name = "Login required", showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun LoginRequiredScreenPreview() {
    MangaDexTheme {
        LoginRequiredScreen(onLoginRequested = {})
    }
}
