package com.waka.comic.feature.detail.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.core.designsystem.component.CoverImage
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.model.AuthorRef
import com.waka.comic.core.model.MangaStatus
import com.waka.comic.feature.detail.presentation.model.MangaDetailUi

val DetailTopBarHeight = 56.dp
private val CoverWidth = 180.dp

/** Phần đầu: nền bìa mờ, bìa 3:4 căn giữa, tên truyện. Chừa chỗ cho status bar và thanh trên nổi. */
@Composable
fun DetailHeader(manga: MangaDetailUi, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth()) {
        DetailBackdrop(imageUrl = manga.coverUrl, modifier = Modifier.matchParentSize())
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(
                Modifier
                    .statusBarsPadding()
                    .height(DetailTopBarHeight)
            )
            CoverImage(
                url = manga.coverUrl,
                contentDescription = manga.title,
                modifier = Modifier
                    .width(CoverWidth)
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(8.dp)),
            )
            Text(
                text = manga.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Preview
@Composable
fun DetailHeaderPreview() {
    WakaTheme {
        DetailHeader(
            manga = MangaDetailUi(
                id = "1",
                title = "One Piece",
                description = "Gol D. Roger was known as the 'Pirate King'...",
                status = MangaStatus.ONGOING,
                tags = listOf("Action", "Adventure", "Comedy"),
                authors = listOf(AuthorRef(id = "1", name = "Eiichiro Oda")),
                coverUrl = "https://example.com/cover.jpg",
                lastChapter = "1110",
            ),
        )
    }
}