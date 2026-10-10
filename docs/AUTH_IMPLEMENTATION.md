# WAKA Comic – Session / Authentication (PBI-01, 04, 05, 06, 07, 20) – bản v6

> **Trạng thái kiểm chứng:** code CHƯA được biên dịch hay chạy test (sandbox không tới được Maven/Google/Gradle repo, không có Android SDK).
> Phiên bản thư viện trong `gradle/libs.versions.toml` là baseline chưa kiểm chứng. Việc đầu tiên: `./gradlew testDebugUnitTest` và sửa lỗi biên dịch nếu có.

## 0. Cấu hình bắt buộc để đăng nhập được
Sao `local.properties.example` thành `local.properties` (không commit) rồi điền `OAUTH_CLIENT_ID`, `OAUTH_CLIENT_SECRET`
của Personal Client MangaDex (hoặc đặt cùng tên là biến môi trường CI). Thiếu → màn Login báo lỗi cấu hình ứng dụng, không gọi mạng.
Chỉ tài khoản chủ của client đăng nhập được (hướng P1, R1/R2 trong ARCHITECTURE).

## 1. Thay đổi so với bản trước (theo ARCHITECTURE v6 + PBI v6)
| Hạng mục | Trước | Bây giờ |
|---|---|---|
| Đăng nhập | `POST /auth/login` JSON | `POST auth.mangadex.org/.../openid-connect/token`, form-urlencoded, `grant_type=password` + `client_id/secret` (`AuthServerApi`, `PasswordGrantAuthProvider`) |
| Token | `session` / `refresh` | `accessToken` (15 phút) / `refreshToken`; refresh token có thể xoay vòng, không trả thì giữ token cũ |
| Refresh | `POST /auth/refresh` | cùng token endpoint, `grant_type=refresh_token`; 400/401/403 → hết phiên (`SessionExpired`), 5xx/mạng → giữ phiên |
| Logout | `POST /auth/logout` | chỉ xoá local (token + Room), luôn thành công; không revoke |
| Khởi động | `GET /auth/check` + `/user/me` | chỉ `GET /user/me` (401 → tự refresh qua Authenticator) |
| Validate Login | pwd 8–1024, username 1–64 | chỉ bắt buộc không để trống (PBI-01 v6); username được trim, mật khẩu không trim |
| Gửi Bearer | mọi request | chỉ method có `@RequiresAuth` và đúng host API; chưa đăng nhập → `Unauthorized` ngay, không gọi mạng |
| OkHttp | 1 client | 2 client: `@ApiServer` (Interceptor + Authenticator, log BASIC che Authorization) và `@AuthServer` (trần, không log) |
| Lỗi | – | thêm `InvalidCredentials`, `ClientConfig`, `SessionExpired`; lỗi OAuth đọc `error`/`error_description` |
| Hết phiên | – | `SessionManager.authEvents` phát `SessionExpired` → Toast (PBI-04 "thông báo hết phiên") |

## 2. Ảnh Login (MangaDex.zip) – vẫn áp dụng
Nền tối; nút X; chữ WAKA; lời chào + mô tả; ô tên đăng nhập (nút xoá tròn) và mật khẩu (icon mắt); dòng lỗi đỏ; nút "ĐĂNG NHẬP" gradient xanh ngọc #01C3A0→#00D6A3.
Không implement (không có API/đích): Hỗ trợ, Đăng ký, Quên mật khẩu (PBI-02/03 Not implementable), social login, số điện thoại.

## 3. Cấu trúc
Giữ feature-first theo yêu cầu implement ban đầu (`feature/auth/{data,domain,presentation}`, `core/{auth,network,session,database,di}`), thêm `core/auth` (AuthProvider, AuthServerApi, ClientConfig, PasswordGrantAuthProvider) đúng tên trong ARCHITECTURE.
Test: `app/src/test` (ErrorMapper, AuthInterceptor, TokenAuthenticator, PasswordGrantAuthProvider, SessionManager, EncryptedSessionStorage, SessionCleaner, LoginUseCase, LogoutUseCase, LoginViewModel, integration/AuthFlowIntegrationTest) và `app/src/androidTest` (LoginScreenTest, AuthGateTest, MainShellTest).

## 4. Điểm lệch / cần biết
1. ARCHITECTURE v6 vẽ cây `domain/`, `data/` cấp trên cùng; code giữ feature-first (xem [CẦN CHỐT] 1).
2. `AuthProvider` chỉ có 1 cài đặt (ARCHITECTURE D4 yêu cầu; vi phạm quy tắc "≥2 nơi dùng" của brief) – xem [CẦN CHỐT] 2.
3. `SessionManagerImpl` (core) phụ thuộc interface `AuthRepository` của `feature/auth/domain`.
4. `LogoutUseCase` chỉ chuyển `Result`→`Resource`, `RestoreSessionUseCase` mỏng – giữ vì spec liệt kê.
5. Client `image` (không bao giờ gắn token) chưa tạo: thuộc PBI hiển thị ảnh.
6. Không làm: revoke token, captcha, Register/Forgot, chế độ P2 (người dùng tự nhập client), PKCE.

## 5. [CẦN CHỐT]
1. Cấu trúc thư mục: feature-first (hiện tại) hay `domain/`+`data/` cấp trên cùng như ARCHITECTURE v6.
2. Giữ `AuthProvider` (chuẩn bị PKCE) hay bỏ cho tới khi có cài đặt thứ hai.
3. P1/P2/P3 (phạm vi tài khoản); `client_secret` nằm trong APK → không phát hành rộng.
4. Phiên bản thư viện/AGP/Kotlin (chưa kiểm chứng); tên field `OAUTH_CLIENT_*` và cách lấy từ CI.
5. Auth Server: mã HTTP/định dạng lỗi thực tế (sai mật khẩu, sai client, không phải chủ client), TTL refresh token, có xoay vòng không, có captcha không.
6. Username hay email trong ô đăng nhập (hiện gửi nguyên văn vào `username`; hint "Tên đăng nhập"); trim.
7. Revoke token khi logout (hiện không gọi → refresh token còn sống ở server tới khi hết hạn).
8. Refresh 403: hiện coi là hết phiên cùng 400/401.
9. `GET /statistics/manga/{uuid}` có dùng được khi Logged Out không (R3).
10. Kiểu thông báo hết phiên (Toast tạm thời); design màn "Yêu cầu đăng nhập" (placeholder).
11. R6/R7 chưa được PO xác nhận.
12. Chính sách khi Keystore lỗi/mất khoá; lỗi xoá Room khi logout (hiện bỏ qua lỗi); migration Room.
13. Màu nhấn xanh ngọc vs cam; nền Home #000 vs #121212; font/logo/ảnh nền lưới bìa.
14. Điều kiện enable nút Đăng nhập; trạng thái focus/error ô nhập.
15. R8/proguard; timeout riêng khi khởi động.
