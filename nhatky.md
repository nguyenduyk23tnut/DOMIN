# NHẬT KÝ THỰC HIỆN BÀI TẬP SỐ 2: VIBE CODING ỨNG DỤNG ANDROID VỚI AI STUDIO

| Thông tin | Nội dung |
| :--- | :--- |
| **Học phần** | Phát triển ứng dụng trên thiết bị di động (Android) · Mã TEE0419 |
| **Sinh viên thực hiện** | Nguyễn Duy |
| **Lớp** | K59KTP |
| **MSSV** | K235480106102 |
| **Sản phẩm** | Ứng dụng trò chơi **Dò Mìn (`DoMin`)** |
| **Repository** | `https://github.com/nguyenduyk23tnut/DOMIN.git` |

---

## Mục lục
1. [Bước 1: Hình thành ý tưởng, trao đổi với AI và tinh chỉnh Prompt](#bước-1-hình-thành-ý-tưởng-trao-đổi-với-ai-và-tinh-chỉnh-prompt)
2. [Bước 2: Sinh mã nguồn bằng Google AI Studio & Đưa lên GitHub](#bước-2-sinh-mã-nguồn-bằng-google-ai-studio--đưa-lên-github)
3. [Bước 3: Clone mã nguồn & Biên dịch APK bằng Android Studio](#bước-3-clone-mã-nguồn--biên-dịch-apk-bằng-android-studio)
4. [Bước 4: Cài đặt & Chạy thử ứng dụng thực tế](#bước-4-cài-đặt--chạy-thử-ứng-dụng-thực-tế)
5. [Tổng kết, Đánh giá & Bài học kinh nghiệm](#tổng-kết-đánh-giá--bài-học-kinh-nghiệm)

---

## Bước 1. Hình thành ý tưởng, trao đổi với AI và tinh chỉnh Prompt

### 1.1. Ý tưởng ban đầu
Tôi muốn xây dựng một trò chơi trí tuệ quen thuộc, dễ kiểm thử trực quan trên màn hình điện thoại nhưng vẫn có chiều sâu về thuật toán và giao diện hiện đại: **Trò chơi Dò Mìn (Minesweeper)** bằng tiếng Việt.

### 1.2. Quá trình trao đổi và tinh chỉnh yêu cầu với AI
Sau khi trao đổi với trợ lý AI để làm rõ phạm vi kỹ thuật (tránh dùng các thư viện ngoài phức tạp dễ gây lỗi khi Gradle đồng bộ), tôi đã chốt các yêu cầu cốt lõi cần đưa vào prompt:
- **Nền tảng & Cấu hình:** Kotlin + XML Layout (`ViewBinding`, Material 3), `compileSdk = 34`, `minSdk = 24`, cấu hình Gradle Kotlin DSL tương thích tốt với JDK 17.
- **Chức năng & Luật chơi chuẩn:**
  - 3 mức độ: Dễ (`8×8`, 10 mìn), Trung bình (`10×10`, 18 mìn), Khó (`12×12`, 30 mìn).
  - Cú chạm đầu tiên luôn an toàn; tự động mở loang (Flood Fill / BFS) khi gặp ô số `0`.
  - Hỗ trợ cả nút chuyển chế độ *Mở ô / Cắm cờ* và thao tác nhấn giữ (`Long Click`) để cắm cờ nhanh trên cảm ứng.
  - Đồng hồ đếm thời gian, bộ đếm số mìn còn lại, lưu kỷ lục theo từng mức độ bằng `SharedPreferences`, và hộp thoại **Thông tin tác giả**.

### 1.3. Prompt hoàn chỉnh sử dụng cho Google AI Studio

```text
Hãy đóng vai lập trình viên Android chuyên nghiệp, xây dựng cho tôi một dự án Android Studio hoàn chỉnh cho trò chơi "Dò Mìn (Minesweeper)" bằng ngôn ngữ Kotlin (sử dụng XML Layout + ViewBinding hoặc Jetpack Compose chuẩn, hạn chế thư viện ngoài để đảm bảo biên dịch ngay không lỗi trên Android Studio).

1. Thông tin dự án & cấu hình Gradle:
- Tên ứng dụng: Dò Mìn (Minesweeper)
- Package name: com.nguyenduy.domin
- Cấu hình ổn định: compileSdk = 34, targetSdk = 34, minSdk = 24, dùng Gradle Kotlin DSL (.kts) với các phiên bản AGP và Kotlin tương thích tốt.
- Cung cấp đầy đủ các file cần thiết của một project Android Studio hoàn chỉnh (build.gradle.kts gốc, app/build.gradle.kts, settings.gradle.kts, gradle.properties, AndroidManifest.xml, mã nguồn Kotlin, các file layout/values/drawable XML, và file README.md).

2. Yêu cầu giao diện & trải nghiệm người dùng (Tiếng Việt, Material Design):
- Thanh trạng thái phía trên gồm:
  + Bộ chọn độ khó: Dễ (8x8, 10 mìn), Trung bình (10x10, 18 mìn), Khó (12x12, 30 mìn).
  + Số lượng mìn còn lại (tổng số mìn trừ số cờ đã cắm).
  + Nút Chơi lại (Reset) ở giữa và Đồng hồ đếm thời gian (tính bằng giây).
- Nút chuyển chế độ thao tác nhanh: "Mở ô" / "Cắm cờ" (hỗ trợ cả nhấn giữ Long Click trên ô để cắm/gỡ cờ).
- Bảng lưới ô vuông tự co giãn vừa màn hình điện thoại:
  + Ô chưa mở có màu nổi bật, có hiệu ứng nhấn.
  + Ô đã mở hiển thị số lượng mìn xung quanh (1-8) với màu sắc phân biệt rõ ràng.
  + Ô cắm cờ hiển thị biểu tượng lá cờ 🚩, ô mìn hiển thị 💣.
- Có nút/biểu tượng "Thông tin tác giả" mở hộp thoại hiển thị: Nguyễn Duy - Lớp: K59KTP - MSSV: K235480106102.

3. Luật chơi chuẩn Dò Mìn:
- Lần chạm đầu tiên luôn an toàn; mở ô 0 tự động mở loang (Flood Fill / BFS).
- Mở trúng mìn báo thua và hiện toàn bộ mìn; mở hết ô an toàn báo thắng và lưu kỷ lục bằng SharedPreferences.

4. File README.md:
- Viết bằng tiếng Việt giới thiệu ứng dụng, ý tưởng, luật chơi, tính năng và thông tin tác giả.
```

<p align="center">
  <img src="images/01-y-tuong-prompt.jpg" width="750" alt="Prompt hoàn chỉnh cho ứng dụng Dò Mìn" /><br />
  <em>Hình 1.1. Prompt hoàn chỉnh đã tinh chỉnh được đưa vào Google AI Studio.</em>
</p>

---

## Bước 2. Sinh mã nguồn bằng Google AI Studio & Đưa lên GitHub

### 2.1. Sinh mã nguồn trên Google AI Studio
Tôi truy cập `https://aistudio.google.com`, dán toàn bộ prompt đã tinh chỉnh ở Bước 1 vào khung chat và cho mô hình sinh cấu trúc project Android Studio hoàn chỉnh gồm các tệp cấu hình Gradle, `AndroidManifest.xml`, các lớp Kotlin (`Difficulty`, `Cell`, `MinesweeperEngine`, `RecordManager`, `MainActivity`), giao diện XML Material 3 và bộ icon vector.

<p align="center">
  <img src="images/02-aistudio-sinh-code.jpg" width="750" alt="Google AI Studio sinh mã nguồn" /><br />
  <em>Hình 2.1. Google AI Studio sinh cấu trúc mã nguồn dự án Dò Mìn.</em>
</p>

### 2.2. Tổ chức mã nguồn & Đẩy lên GitHub
Sau khi rà soát, hoàn thiện đầy đủ toàn bộ các tệp trong cấu trúc dự án `DoMin` và tạo repository Public **`nguyenduyk23tnut/DOMIN`** trên GitHub, tôi khởi tạo Git (`git init -b main`), liên kết remote `origin` và thực hiện `git add .`, `git commit`, `git push -u origin main` để đưa toàn bộ mã nguồn lên GitHub.

---

## Bước 3. Clone mã nguồn & Biên dịch APK bằng Android Studio

### 3.1. Clone repository & Đồng bộ Gradle
Trên máy tính Windows, tôi mở **Android Studio** $\rightarrow$ chọn **Clone Repository** $\rightarrow$ dán đường dẫn `https://github.com/nguyenduyk23tnut/DOMIN.git`. Khi Android Studio yêu cầu chọn phiên bản Java cho Gradle 8.2, tôi chọn **Use JVM 17** để tương thích hoàn toàn với cấu hình dự án. Quá trình tải thư viện và đồng bộ kết thúc thành công (`DOMIN: finished`).

<p align="center">
  <img src="images/03-android-studio-sync.png" width="750" alt="Android Studio Clone và Gradle Sync thành công" /><br />
  <em>Hình 3.1. Mã nguồn đã được clone về Android Studio và đồng bộ Gradle thành công.</em>
</p>

### 3.2. Biên dịch ra tệp cài đặt APK
Tiếp theo, tôi vào menu **`Build` $\rightarrow$ `Generate App Bundles or APKs` $\rightarrow$ `Build APK(s)`**. Sau 1 phút 25 giây thực thi 63 tác vụ Gradle (`assembleDebug`), Android Studio thông báo **`BUILD SUCCESSFUL`** và xuất ra tệp `app-debug.apk` (được lưu bản phát hành tại [`release/DoMin-v1.0.apk`](./release/DoMin-v1.0.apk)).

<p align="center">
  <img src="images/04-android-studio-build.jpg" width="750" alt="Android Studio biên dịch APK thành công" /><br />
  <em>Hình 3.2. Quá trình Build APK thành công trên Android Studio (BUILD SUCCESSFUL in 1m 25s).</em>
</p>

---

## Bước 4. Cài đặt & Chạy thử ứng dụng thực tế

### 4.1. Cài đặt APK lên môi trường giả lập Android (LDPlayer)
Tôi kéo thả tệp APK vừa biên dịch vào phần mềm giả lập **LDPlayer**. Ứng dụng **Dò Mìn** với logo quả mìn đặc trưng xuất hiện ngay trên màn hình chính của thiết bị Android ảo.

<p align="center">
  <img src="images/05-ldplayer-installed.png" width="750" alt="Ứng dụng Dò Mìn đã cài đặt trên LDPlayer" /><br />
  <em>Hình 4.1. Biểu tượng ứng dụng Dò Mìn hiển thị trên màn hình chính của LDPlayer.</em>
</p>

### 4.2. Kiểm thử tương tác giao diện & Luật chơi
Khi mở ứng dụng và chơi thử ở chế độ **Dễ (`8×8`)**:
- Lượt chạm đầu tiên mở loang tự động vùng ô trống (`0` mìn) rộng và mượt mà.
- Các ô biên hiển thị đúng số lượng mìn lân cận với màu sắc phân biệt rõ ràng (`1` xanh dương, `2` xanh lá, `3` đỏ).
- Thao tác nhấn giữ cắm cờ `🚩` hoạt động chính xác: bộ đếm số mìn còn lại giảm từ `10` xuống `9`, đồng hồ đếm thời gian chạy ổn định (`20s`).

<p align="center">
  <img src="images/06-ldplayer-gameplay.png" width="750" alt="Chơi thử game Dò Mìn trên LDPlayer" /><br />
  <em>Hình 4.2. Trải nghiệm thực tế trò chơi Dò Mìn trên máy ảo LDPlayer.</em>
</p>

---

## Tổng kết, Đánh giá & Bài học kinh nghiệm

1. **Kết quả đạt được:**
   - Hoàn thành trọn vẹn quy trình **Vibe coding**: từ ý tưởng $\rightarrow$ tinh chỉnh prompt $\rightarrow$ sinh mã nguồn bằng Google AI Studio $\rightarrow$ quản lý trên GitHub $\rightarrow$ biên dịch APK trên Android Studio $\rightarrow$ cài đặt và chạy thực tế trên môi trường Android.
   - Ứng dụng chạy ổn định, giao diện Material Design 3 trực quan, không phát sinh lỗi khi biên dịch hay khi thao tác thực tế.
2. **Kinh nghiệm rút ra:**
   - Prompt càng mô tả rõ cấu trúc package, phiên bản SDK (`compileSdk`, `minSdk`), Gradle Kotlin DSL và hạn chế thư viện ngoài không cần thiết thì mã nguồn AI sinh ra càng sạch và biên dịch thành công ngay từ lần đầu.
   - Việc tách riêng logic trò chơi (`MinesweeperEngine`) khỏi giao diện (`MainActivity`) giúp mã nguồn dễ đọc, dễ bảo trì và dễ kiểm thử.
