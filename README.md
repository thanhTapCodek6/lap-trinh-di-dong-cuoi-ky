# Lyfta

Ứng dụng Android cho đồ án cuối kỳ môn Lập trình di động. App dùng Java và XML để duyệt bài tập theo nhóm cơ, đánh dấu yêu thích và ghi lại lịch sử tập. Firebase Authentication quản lý đăng nhập bằng email và mật khẩu. Cloud Firestore lưu danh mục và dữ liệu tập theo từng tài khoản.

## Chạy dự án

1. Clone repo và mở thư mục gốc bằng Android Studio hỗ trợ Android SDK 37 và Android Gradle Plugin 9.5.
2. Cài Android SDK Platform 37. Dự án dùng Gradle Wrapper 9.6.0 và JDK 25 cho Gradle daemon. Mã nguồn Java dùng mức ngôn ngữ 17.
3. Đặt tệp `google-services.json` của app Android `com.example.lyfta` vào thư mục `app/`. Nhận tệp cấu hình dự án Firebase của nhóm từ người quản lý dự án.
4. Đồng bộ Gradle, chọn thiết bị chạy Android 8.0 trở lên rồi bấm **Run**.

Có thể build APK debug trên Windows bằng `.\gradlew.bat :app:assembleDebug` hoặc trên macOS/Linux bằng `./gradlew :app:assembleDebug`.

## Firebase

- `catalog/current` chứa danh mục bài tập, nhóm cơ, chương trình và huấn luyện viên mẫu. Dữ liệu ban đầu có trong `firebase/catalog.json`.
- `users/{uid}` và các collection con lưu hồ sơ, bài tập yêu thích, buổi tập và từng hiệp.
- Nếu dùng dự án Firebase riêng, đăng ký app Android cùng package, bật **Email/Password**, tạo Cloud Firestore ở chế độ production, áp dụng `firebase/firestore.rules` và nạp danh mục vào `catalog/current`. Script `python firebase/seed_catalog.py <project-id>` dùng token Firestore được cấp quyền trong biến môi trường `FIREBASE_ACCESS_TOKEN`.

## Nguồn tài nguyên

- Dữ liệu và ảnh bài tập dựa trên [free-exercise-db](https://github.com/yuhonas/free-exercise-db).
- Hình nhóm cơ được tạo từ [Rich Body Highlighter](https://github.com/crmapache/js-rich-body-highlighter). Bản sao giấy phép MIT nằm trong `app/src/main/assets/licenses/`.
