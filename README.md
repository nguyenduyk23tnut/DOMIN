# Dò Mìn (Minesweeper) — Ứng dụng Android (Bài tập số 2)

| Thông tin | Chi tiết |
| :--- | :--- |
| **Tên ứng dụng** | Dò Mìn (`DoMin`) |
| **Tác giả** | Nguyễn Duy |
| **Lớp** | K59KTP |
| **MSSV** | K235480106102 |
| **Học phần** | Phát triển ứng dụng trên thiết bị di động (Android) · TEE0419 |
| **Công nghệ** | Kotlin, Material 3, ViewBinding, Gradle Kotlin DSL |

---

## 1. Ý tưởng & Giới thiệu
**Dò Mìn (Minesweeper)** là trò chơi trí tuệ kinh điển được phát triển bằng phương pháp **Vibe coding** kết hợp **Google AI Studio** và **Android Studio**. Người chơi cần suy luận từ các con số hiển thị để mở toàn bộ các ô an toàn trên bàn cờ mà không chạm phải mìn.

## 2. Chức năng chính
- **3 mức độ chơi:** Dễ (`8×8`, 10 mìn), Trung bình (`10×10`, 18 mìn), Khó (`12×12`, 30 mìn).
- **Lượt chạm đầu an toàn:** Mìn chỉ được sinh ngẫu nhiên sau cú chạm đầu tiên, đảm bảo ô đầu tiên và vùng lân cận không có mìn.
- **Mở loang tự động (Flood Fill):** Khi mở ô trống (`0` mìn xung quanh), các ô trống liền kề tự động mở rộng.
- **Hai chế độ thao tác:** Chuyển nhanh giữa *Mở ô* / *Cắm cờ* bằng nút bấm hoặc nhấn giữ (`Long Click`) trực tiếp trên từng ô.
- **Đồng hồ & Kỷ lục:** Đếm thời gian theo giây và lưu kỷ lục cá nhân cho từng mức độ bằng `SharedPreferences`.
- **Thông tin tác giả:** Hộp thoại hiển thị thông tin sinh viên thực hiện.

## 3. Nhật ký thực hiện
Xem chi tiết quá trình xây dựng prompt, sinh mã nguồn bằng Google AI Studio, biên dịch trên Android Studio và chạy thử thực tế tại [nhatky.md](./nhatky.md).
