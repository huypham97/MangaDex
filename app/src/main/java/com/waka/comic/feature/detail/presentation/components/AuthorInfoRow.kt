package com.waka.comic.feature.detail.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.model.AuthorRef

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthorInfoRow(
    authors: List<AuthorRef>,
    onAuthorClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (authors.isEmpty()) return
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Outlined.PersonOutline,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(Modifier.weight(1f)) {
            Text(
                text = "${stringResource(R.string.detail_author)}: ",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            authors.forEachIndexed { index, author ->
                Text(
                    text = if (index < authors.lastIndex) "${author.name}, " else author.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WakaHomeAccent,
                    modifier = Modifier.clickable { onAuthorClick(author.id) },
                )
            }
        }
    }
}

private val sampleAuthors = listOf(
    AuthorRef("author-1", "Tác giả Một"),
    AuthorRef("author-2", "Tác giả Hai"),
)

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 120)
@Composable
private fun AuthorInfoRowPreview() {
    WakaTheme { AuthorInfoRow(authors = sampleAuthors, onAuthorClick = {}) }
}