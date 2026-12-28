# Azorta Assistant 1.2.0 — Study prototype

## Đã viết trong bản này
- Nút nổi Overlay kéo được, chạm để mở ứng dụng.
- Xin quyền Overlay từ trang cài đặt Android.
- Chọn ảnh do người dùng cung cấp bằng trình chọn ảnh hệ thống.
- OCR tiếng Latin bằng Google ML Kit.
- Tra cứu ngân hàng câu hỏi mẫu cục bộ bằng độ tương đồng từ khóa.
- Thông báo rõ khi không có dữ liệu phù hợp.

## Chưa hoàn thành
- Chưa tích hợp AI thực tế. Cần backend HTTPS riêng để giữ API key an toàn.
- Ngân hàng dữ liệu mới có 2 câu mẫu, người dùng cần bổ sung câu ôn tập.
- Chưa biên dịch hoặc kiểm thử trên thiết bị Android.
- Không có chức năng đọc lén Azota, tự chọn đáp án hoặc nộp bài.

## Build
Cần JDK 17 và Android SDK 35. Mở dự án trong AndroidIDE hoặc môi trường Gradle Android rồi chạy:
`gradle assembleDebug`

APK dự kiến: `app/build/outputs/apk/debug/app-debug.apk`


## Build APK tự động trên GitHub Actions
1. Tạo repository GitHub mới và tải toàn bộ nội dung ZIP này lên repository (giữ nguyên thư mục `.github/workflows`).
2. Mở tab **Actions**, chọn **Build Android APK**, rồi bấm **Run workflow** (hoặc đợi build sau khi push lên nhánh `main`).
3. Khi workflow chạy thành công, mở lần chạy đó, tải mục **Artifacts → AzortaAssistant-debug-apk** về điện thoại.
4. Giải nén artifact ZIP và cài `app-debug.apk`.

Workflow này chỉ tạo APK debug để cài thử, chưa phải bản phát hành ký số. Dự án vẫn cần được kiểm thử trên thiết bị thực tế.
