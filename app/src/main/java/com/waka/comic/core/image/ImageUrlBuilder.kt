package com.waka.comic.core.image

import com.waka.comic.core.model.CoverRef
import javax.inject.Inject
import javax.inject.Singleton

/** Kích thước ảnh bìa do `uploads.mangadex.org` hỗ trợ (hậu tố thumbnail). */
enum class CoverSize(internal val suffix: String) {
    /** Thẻ carousel. */
    Small(".256.jpg"),

    /** Banner. */
    Medium(".512.jpg"),
}

/**
 * Gom việc ghép URL ảnh vào một chỗ. Ảnh bìa không gửi token (host khác `api.mangadex.org`).
 * [CẦN CHỐT R5: cách ghép `…/covers/{mangaId}/{fileName}` + hậu tố thumbnail không có trong `api.yaml`; đây là
 *  theo tài liệu công khai của MangaDex, cần Dev xác nhận thực tế.]
 */
@Singleton
class ImageUrlBuilder @Inject constructor() {

    fun cover(cover: CoverRef?, size: CoverSize): String? =
        cover?.let { "$COVER_HOST/covers/${it.mangaId}/${it.fileName}${size.suffix}" }

    /**
     * URL ảnh trang của chương (chất lượng `data`, D2): `{baseUrl}/data/{hash}/{fileName}`.
     * `baseUrl` của at-home đã gồm token và chỉ hợp lệ 15 phút, nên không cache URL này lâu hơn thế.
     */
    fun chapterPage(baseUrl: String, hash: String, fileName: String): String =
        "${baseUrl.trimEnd('/')}/data/$hash/$fileName"

    private companion object {
        const val COVER_HOST = "https://uploads.mangadex.org"
    }
}
