# ID Manager (Android)

Ứng dụng Android mẫu, không yêu cầu quyền root và không cần quyền đặc biệt.

## Chức năng
- Đọc Android ID (SSAID) hiện tại bằng `Settings.Secure.ANDROID_ID` (chỉ đọc).
- Tạo và quản lý nhiều ID hồ sơ ngẫu nhiên riêng của ứng dụng.
- Chọn hồ sơ, đổi tên, xóa và sao chép ID.
- Lưu hồ sơ cục bộ bằng `SharedPreferences`.

## Giới hạn Android
Các ID hồ sơ do ứng dụng tạo chỉ có ý nghĩa bên trong ID Manager. Chọn hồ sơ KHÔNG thay đổi SSAID thật, không thay đổi ID mà ứng dụng khác đọc được, và không giả lập danh tính thiết bị trên toàn hệ thống. Trên Android hiện đại, SSAID được hệ điều hành quản lý theo phạm vi người dùng/thiết bị và khóa ký ứng dụng; ứng dụng thông thường không thể ghi đè nó.

## Mở và build APK
1. Cài Android Studio (bản hỗ trợ Android Gradle Plugin 8.7.3) và Android SDK Platform 35.
2. Mở thư mục `IDManager` bằng Android Studio.
3. Chờ Gradle Sync hoàn tất.
4. Chọn **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. APK debug sẽ nằm tại `app/build/outputs/apk/debug/app-debug.apk`.

Yêu cầu: JDK 17, Android SDK 35. Package: `com.example.idmanager`.
