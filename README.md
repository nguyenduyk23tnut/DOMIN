# Dò Mìn (Minesweeper) — Ứng dụng Android (Bài tập số 2)

> **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) · **Mã học phần:** TEE0419 · **Lớp:** 59KMT  
> **Phương pháp thực hiện:** Vibe coding kết hợp AI (Gemini / Google AI Studio) & Android Studio

| Thông tin | Chi tiết |
| :--- | :--- |
| **Tên ứng dụng** | Dò Mìn (`DoMin`) |
| **Package Name** | `com.nguyenduy.domin` |
| **Sinh viên thực hiện** | Nguyễn Duy |
| **Lớp** | K59KTP |
| **MSSV** | K235480106102 |
| **Ngôn ngữ & UI** | Kotlin 1.9.22, XML Layout, Material Design 3, ViewBinding |
| **Cấu hình SDK** | `minSdk = 24` (Android 7.0+) · `targetSdk = 34` · `compileSdk = 34` |
| **Tệp cài đặt APK** | [DoMin-v1.0.apk](./release/DoMin-v1.0.apk) |
| **Nhật ký thực hiện** | [nhatky.md](./nhatky.md) |

---

## Mục lục
1. [Ý tưởng & Mục tiêu dự án](#1-ý-tưởng--mục-tiêu-dự-án)
2. [Các tính năng nổi bật](#2-các-tính-năng-nổi-bật)
3. [Kiến trúc mã nguồn & Phân tích kỹ thuật](#3-kiến-trúc-mã-nguồn--phân-tích-kỹ-thuật)
4. [Thuật toán cốt lõi trong trò chơi](#4-thuật-toán-cốt-lõi-trong-trò-chơi)
5. [Hướng dẫn cài đặt & Biên dịch](#5-hướng-dẫn-cài-đặt--biên-dịch)
6. [Cấu trúc thư mục dự án](#6-cấu-trúc-thư-mục-dự-án)
7. [Thông tin tác giả](#7-thông-tin-tác-giả)

---

## 1. Ý tưởng & Mục tiêu dự án

**Dò Mìn (Minesweeper)** là một trò chơi giải đố kinh điển đòi hỏi tư duy logic và khả năng suy luận xác suất. Mục tiêu của người chơi là mở toàn bộ các ô an toàn trên bảng lưới mà không kích nổ bất kỳ quả mìn nào, dựa trên các con số gợi ý cho biết số lượng mìn nằm ở 8 ô lân cận.

Dự án được xây dựng theo quy trình **Vibe coding**:
- Dùng AI để phân tích yêu cầu, thiết kế luật chơi và tinh chỉnh prompt chi tiết.
- Sử dụng **Google AI Studio** để sinh cấu trúc dự án Android Studio hoàn chỉnh.
- Quản lý phiên bản trên **GitHub**, biên dịch ra tệp cài đặt `.apk` bằng **Android Studio**, và kiểm thử thực tế trên **máy ảo Android (LDPlayer)** / thiết bị thật.

---

## 2. Các tính năng nổi bật

- **Ba mức độ thử thách đa dạng:**
  - **Dễ (`8×8`):** 64 ô, 10 quả mìn — phù hợp làm quen.
  - **Trung bình (`10×10`):** 100 ô, 18 quả mìn — cân bằng giữa tốc độ và suy luận.
  - **Khó (`12×12`):** 144 ô, 30 quả mìn — thử thách khả năng tính toán logic.
- **Luật lượt chạm đầu an toàn (First-Click Safe):** Mìn chỉ được rải ngẫu nhiên sau cú chạm đầu tiên, đồng thời loại trừ ô vừa chạm và 8 ô xung quanh để người chơi luôn có vùng mở đầu hợp lý.
- **Mở loang tự động (Flood Fill):** Khi mở vào ô trống (`0` mìn xung quanh), hệ thống tự động mở rộng sang toàn bộ vùng ô trống liền kề cho đến đường biên chứa số.
- **Thao tác tối ưu cho màn hình cảm ứng:**
  - Chuyển đổi nhanh giữa 2 chế độ **Mở ô** và **Cắm cờ** qua nút bấm trực quan.
  - Hỗ trợ **nhấn giữ (`Long Click`)** trực tiếp vào bất kỳ ô nào để cắm hoặc gỡ cờ nhanh chóng mà không cần đổi chế độ.
- **Theo dõi thông số thời gian thực:**
  - Bộ đếm **số mìn còn lại** (`Tổng mìn - Số cờ đã cắm`).
  - **Đồng hồ đếm giây** tự động chạy từ cú chạm đầu tiên đến khi kết thúc ván.
  - **Lưu kỷ lục cá nhân:** Tự động lưu thời gian hoàn thành nhanh nhất cho từng mức độ bằng `SharedPreferences`.
- **Hộp thoại thông tin tác giả:** Tích hợp biểu tượng thông tin (`ic_info`) trên thanh tiêu đề để hiển thị đầy đủ thông tin sinh viên thực hiện.

---

## 3. Kiến trúc mã nguồn & Phân tích kỹ thuật

Dự án được tổ chức theo hướng tách biệt rõ ràng giữa **Model (Dữ liệu)**, **Game Engine (Logic trò chơi)**, **Data (Lưu trữ cục bộ)** và **UI (Activity & XML)**:

| Thành phần | Đường dẫn | Vai trò & Trách nhiệm |
| :--- | :--- | :--- |
| **`Difficulty`** | `model/Difficulty.kt` | `enum class` định nghĩa 3 mức độ (`EASY`, `MEDIUM`, `HARD`) kèm số dòng, số cột, số mìn và khóa lưu kỷ lục `prefKey`. |
| **`Cell`** | `model/Cell.kt` | `data class` mô tả trạng thái từng ô trên bàn cờ: tọa độ `(row, col)`, `isMine`, `isRevealed`, `isFlagged`, `isExploded`, `adjacentMines`. |
| **`MinesweeperEngine`** | `game/MinesweeperEngine.kt` | Bộ máy xử lý toàn bộ logic game độc lập với giao diện: khởi tạo bàn cờ, rải mìn an toàn, mở ô, mở loang BFS, cắm cờ, kiểm tra điều kiện thắng/thua (`GameState`). |
| **`RecordManager`** | `data/RecordManager.kt` | Quản lý đọc/ghi kỷ lục thời gian tốt nhất theo từng độ khó thông qua `SharedPreferences` (`domin_records`). |
| **`MainActivity`** | `MainActivity.kt` | Điều phối giao diện chính (`ActivityMainBinding`), dựng lưới `GridLayout` động theo kích thước màn hình, quản lý bộ đếm thời gian `Handler`, hiển thị hộp thoại thắng/thua và thông tin tác giả. |

---

## 4. Thuật toán cốt lõi trong trò chơi

### 4.1. Thuật toán rải mìn an toàn (`placeMinesSafely`)
Khi người chơi chạm vào ô `(safeRow, safeCol)` lần đầu tiên (`GameState.READY`):
1. Thu thập danh sách tất cả các ô `(r, c)` thỏa mãn điều kiện $|r - \text{safeRow}| > 1$ hoặc $|c - \text{safeCol}| > 1$.
2. Xáo trộn ngẫu nhiên danh sách (`shuffle`) và chọn đúng `mineCount` ô đầu tiên để đặt mìn.
3. Duyệt toàn bộ bàn cờ để tính `adjacentMines` (số mìn trong 8 ô lân cận) cho mọi ô không chứa mìn.

### 4.2. Thuật toán mở loang theo chiều rộng (`floodFillReveal` — BFS)
Khi người chơi mở một ô an toàn:
1. Đưa tọa độ ô ban đầu vào hàng đợi `ArrayDeque`.
2. Trong khi hàng đợi còn phần tử, lấy ô `(r, c)` ra, đánh dấu `isRevealed = true` và tăng biến đếm `revealedSafeCount`.
3. Nếu `adjacentMines == 0`, đưa toàn bộ các ô lân cận hợp lệ (chưa mở, chưa cắm cờ, không phải mìn) vào hàng đợi để tiếp tục mở rộng.
4. Khi `revealedSafeCount == rows * cols - mineCount`, ván chơi chuyển sang trạng thái `GameState.WON` và tự động cắm cờ toàn bộ các ô mìn còn lại.

---

## 5. Hướng dẫn cài đặt & Biên dịch

### Cách 1: Cài đặt trực tiếp bằng file APK (Nhanh nhất)
1. Tải tệp cài đặt tại [release/DoMin-v1.0.apk](./release/DoMin-v1.0.apk).
2. Cài đặt lên điện thoại Android (Android 7.0 / API 24 trở lên) hoặc kéo thả vào phần mềm giả lập Android (LDPlayer, BlueStacks...).

### Cách 2: Mở mã nguồn và biên dịch bằng Android Studio
1. Clone repository về máy:
   ```bash
   git clone https://github.com/nguyenduyk23tnut/DOMIN.git
   ```
2. Mở **Android Studio** $\rightarrow$ chọn **Open** (hoặc **Clone Repository**) trỏ tới thư mục `DOMIN`.
3. Chọn **JVM 17** cho Gradle khi được hỏi và chờ quá trình **Gradle Sync** hoàn tất.
4. Vào menu **`Build` $\rightarrow$ `Generate App Bundles or APKs` $\rightarrow$ `Build APK(s)`** để tạo file APK, hoặc nhấn **Run ▶** để chạy trực tiếp trên thiết bị.

---

## 6. Cấu trúc thư mục dự án

```text
DOMIN/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/nguyenduy/domin/
│       │   ├── MainActivity.kt
│       │   ├── data/RecordManager.kt
│       │   ├── game/MinesweeperEngine.kt
│       │   └── model/
│       │       ├── Cell.kt
│       │       └── Difficulty.kt
│       └── res/
│           ├── drawable/       # Nền ô cờ, icon mìn, cờ, đồng hồ, cúp, thông tin
│           ├── layout/         # activity_main.xml, dialog_author.xml
│           └── values/         # colors.xml, strings.xml, themes.xml
├── gradle/wrapper/
│   └── gradle-wrapper.properties
├── images/                     # Ảnh chụp màn hình minh họa cho nhật ký
├── release/
│   └── DoMin-v1.0.apk          # File APK biên dịch hoàn chỉnh
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
├── nhatky.md                   # Nhật ký thực hiện bài tập số 2
└── README.md                   # Tài liệu giới thiệu dự án
```

---

## 7. Thông tin tác giả

- **Họ và tên:** Nguyễn Duy
- **Lớp:** K59KTP
- **Mã sinh viên:** K235480106102
- **GitHub:** [nguyenduyk23tnut/DOMIN](https://github.com/nguyenduyk23tnut/DOMIN)
