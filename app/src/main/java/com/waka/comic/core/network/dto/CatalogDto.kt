package com.waka.comic.core.network.dto

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Response của `GET /manga/tag`. Tái dùng [TagDto] (id + name + group). */
@Serializable
data class TagListResponseDto(val data: List<TagDto> = emptyList())

/** Response của `GET /author`. */
@Serializable
data class AuthorListResponseDto(
    val data: List<AuthorDto> = emptyList(),
    val total: Int = 0,
)

@Serializable
data class AuthorDto(
    val id: String,
    val attributes: AuthorAttributesDto = AuthorAttributesDto(),
)

/** Response của `GET /author/{id}`. */
@Serializable
data class AuthorEntityResponseDto(val data: AuthorDto)

/**
 * **AuthorAttributesDto (Mô hình đóng gói thông tin Tác giả)**
 *
 * **Giải quyết bài toán thực tế:**
 * Theo tài liệu cấu trúc của MangaDex, trường tiểu sử tác giả (`biography`) là một `LocalizedString`,
 * bản chất là một JSON Object gồm các cặp dữ liệu Ngôn ngữ - Văn bản (Ví dụ: `{"en": "Hello", "vi": "Xin chào"}`).
 *
 * Tuy nhiên, hệ thống dữ liệu lớn của MangaDex mắc một lỗi kinh điển: Khi một tác giả chưa có bất kỳ thông tin tiểu sử nào,
 * thay vì trả về một Object rỗng `{}` thì máy chủ lại trả về một mảng rỗng dạng dấu ngoặc vuông `[]`.
 * Nếu dùng bộ giải mã mặc định, ứng dụng nhìn thấy dấu `[]` trong khi đang đợi dấu `{}` sẽ lập tức ném lỗi hệ thống và gây sập ứng dụng (Crash).
 *
 * **Giải pháp phòng thủ:** Gắn bộ lọc tùy biến [TolerantStringMapSerializer]. Nếu gặp mảng rỗng `[]` hoặc các kiểu dữ liệu lạ dạng
 * số/mã độc do nhập liệu sai, bộ lọc sẽ tự động nuốt lỗi và trả về một bản đồ trống `emptyMap()`, bảo vệ ứng dụng an toàn tuyệt đối.
 */
@Serializable
data class AuthorAttributesDto(
    val name: String = "",
    val imageUrl: String? = null,
    @Serializable(with = TolerantStringMapSerializer::class)
    val biography: Map<String, String> = emptyMap(),
)

/**
 * **TolerantStringMapSerializer (Bộ giải mã chịu lỗi siêu việt cho Map<String, String>)**
 *
 * Chuyên trị các trường hợp dữ liệu JSON trả về bị bất đồng nhất hoặc sai lệch kiểu cấu trúc từ API của bên thứ ba.
 */
object TolerantStringMapSerializer : KSerializer<Map<String, String>> {
    // Mượn tạm bộ khung Map dạng String - String mặc định để hệ thống nhận diện cấu trúc
    private val delegate = MapSerializer(String.serializer(), String.serializer())
    override val descriptor: SerialDescriptor = delegate.descriptor

    override fun serialize(
        encoder: Encoder,
        value: Map<String, String>
    ) {
        delegate.serialize(encoder, value)
    }

    override fun deserialize(decoder: Decoder): Map<String, String> {
        // Nếu không phải là định dạng giải mã dữ liệu JSON thông thường -> Trả quyền xử lý về cho bộ mặc định
        val json = decoder as? JsonDecoder ?: return delegate.deserialize(decoder)

        // BÓC TÁCH AN TOÀN: Kiểm tra xem đoạn JSON thô có đúng cấu trúc Object dấu ngoặc nhọn `{}` hay không
        // Nếu Server trả về mảng rỗng dạng dấu ngoặc vuông `[]` -> Lệnh ép kiểu thất bại, lập tức trả về emptyMap() an toàn, chống sập app!
        val element = json.decodeJsonElement() as? JsonObject ?: return emptyMap()

        // LỌC SẠCH DỮ LIỆU RÁC: Duyệt qua từng phần tử bên trong Object
        return element.entries.mapNotNull { (key, value) ->
            // Giá trị value bắt buộc phải là kiểu Primitive VÀ phải là String
            // Nếu ai đó nhập liệu sai khiến trường biến thành số hoặc biến thành Boolean -> Bị loại bỏ hoàn toàn
            (value as? JsonPrimitive)?.takeIf { it.isString }?.let { key to it.content }
        }.toMap() // Đóng gói các cặp dữ liệu sạch sẽ trở lại thành cấu trúc Map chuẩn
    }

}
