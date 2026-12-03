# AI ScamCall Detector

**Ứng dụng Android phát hiện cuộc gọi có dấu hiệu lừa đảo tiếng Việt sử dụng Học máy trực tiếp trên thiết bị (On-device AI).**

## Tổng quan (Overview)

**AI ScamCall Detector** là đồ án nghiên cứu và phát triển giải pháp phòng chống lừa đảo qua điện thoại (*vishing*) tại Việt Nam theo hướng **Hybrid Detection** kết hợp **On-device AI**.

Thay vì chỉ phụ thuộc vào danh sách đen (*blacklist*) số điện thoại tĩnh hoặc gửi luồng âm thanh lên máy chủ đám mây (tiềm ẩn rủi ro lộ lọt dữ liệu cá nhân), hệ thống phân tích đồng thời **siêu dữ liệu cuộc gọi (Call Metadata)** và **nội dung/hành vi hội thoại tiếng Việt** hoàn toàn **offline** ngay trên điện thoại.

### Điểm nổi bật

* **Bảo mật tuyệt đối (Privacy by Design):** Toàn bộ quá trình nhận dạng giọng nói (ASR) và phân tích ngữ nghĩa (NLP) diễn ra cục bộ trên thiết bị thông qua ONNX Runtime. Không truyền tải âm thanh hay nội dung cuộc gọi ra máy chủ bên ngoài.
* **Phát hiện lai (Hybrid Detection) & Risk Fusion:** Kết hợp điểm rủi ro từ thông tin người gọi ($R_m$), phân loại nội dung hội thoại ($R_c$) và nhận diện hành vi thao túng ($R_b$). Linh hoạt xử lý ngay cả khi thiếu dữ liệu âm thanh.
* **Cảnh báo có giải thích (Explainable AI):** Phân loại 3 mức độ rủi ro (`Non-scam`, `Suspicious`, `Scam`) đi kèm **8 nhãn hành vi lừa đảo** và trích xuất cụm từ bằng chứng cụ thể.
* **Tuân thủ chính sách Android 11+:** Không sử dụng kỹ thuật vượt rào bảo mật hoặc lạm dụng `AccessibilityService` để thu âm cuộc gọi 2 chiều trái phép.

## Kiến trúc hệ thống (System Architecture)

Hệ thống được thiết kế theo mô hình phân tầng từ tiếp nhận dữ liệu mức hệ thống đến suy luận AI cục bộ và hiển thị giao diện người dùng:

```mermaid
flowchart TD
    subgraph L1 ["Layer 1: Android System & Telephony (Kotlin)"]
        direction LR
        CS["CallScreeningService<br/>(Sàng lọc cuộc gọi đến < 5s)"]
        AR["AudioRecord / File mẫu<br/>(Thu âm hợp lệ qua Mic hoặc File)"]
    end

    subgraph L2 ["Layer 2: Local Storage & Preprocessing"]
        direction LR
        DB[("Room / SQLite<br/>(Blacklist cục bộ & Lịch sử)")]
        PP["Tiền xử lý Audio & Text<br/>(Chuẩn hóa PCM & Tiếng Việt)"]
    end

    subgraph L3 ["Layer 3: On-Device AI Inference (Offline)"]
        direction TB
        subgraph PA ["Pipeline A: Caller Risk"]
            MR["Đánh giá rủi ro Metadata<br/>(Tra cứu & Chấm điểm R_metadata)"]
        end
        subgraph PB ["Pipeline B: Speech & NLP"]
            direction LR
            VAD["1. Silero VAD<br/>(Lọc khoảng lặng)"] --> ASR["2. Sherpa-ONNX<br/>(ASR tiếng Việt)"]
            ASR --> NLP["3. PhoBERT / DistilBERT<br/>(ONNX Runtime Mobile)"]
        end
    end

    subgraph L4 ["Layer 4: Risk Fusion & Decision Engine"]
        RF["Risk Fusion: R = w1·R_metadata + w2·R_content + w3·R_behavior<br/>(Xử lý cả trường hợp khuyết âm thanh / chỉ có Metadata)"]
    end

    subgraph L5 ["Layer 5: Android UI (Kotlin)"]
        direction LR
        UI["Dashboard | Kiểm thử AI | Cảnh báo Real-time | Lịch sử cục bộ"]
    end

    CS -- "Metadata cuộc gọi" --> DB
    DB -- "Dữ liệu tra cứu" --> MR
    AR -- "Audio PCM thô" --> PP
    PP -- "Tín hiệu đã lọc" --> VAD

    MR -- "R_metadata" --> RF
    NLP -- "R_content & 8 nhãn R_behavior" --> RF

    RF -- "Kết quả & Cảnh báo" --> UI
    RF -- "Lưu kết quả quét" --> DB
```

## Lõi AI & Bộ nhãn hành vi (AI Pipeline & Taxonomy)

### 1. Quy trình xử lý Offline

1. **VAD (Voice Activity Detection):** Sử dụng **Silero VAD** để loại bỏ khoảng lặng và tạp âm, tối ưu pin và tài nguyên CPU.
2. **ASR (Automatic Speech Recognition):** Chuyển đổi giọng nói tiếng Việt thành văn bản cục bộ bằng **Sherpa-ONNX**.
3. **NLP & Behavior Classification:** Mô hình **PhoBERT / DistilBERT** (đã được lượng tử hóa **INT8** sang định dạng `.onnx`) thực hiện đồng thời:
   * Phân loại mức độ rủi ro: `Non-scam`, `Suspicious`, `Scam`.
   * Nhận diện đa nhãn (*Multi-label*) 8 hành vi thao túng tâm lý.

### 2. Danh mục 8 nhãn hành vi lừa đảo (`behavior_labels`)

| Nhãn hành vi | Ý nghĩa | Ví dụ dấu hiệu điển hình |
| :--- | :--- | :--- |
| `IMPERSONATION` | Giả danh cơ quan/tổ chức | Giả công an, tòa án, VNeID, nhân viên ngân hàng, điện lực |
| `THREAT` | Đe dọa, uy hiếp tinh thần | Dọa khởi tố, bắt tạm giam, khóa tài khoản vĩnh viễn |
| `URGENCY` | Thúc giục, gây áp lực thời gian | Yêu cầu xử lý gấp trong 30 phút, không được chần chừ |
| `SECRECY` | Ép giữ bí mật, cô lập nạn nhân | Yêu cầu vào phòng kín, không được báo cho người thân |
| `OTP_REQUEST` | Yêu cầu cung cấp mã xác thực | Đọc mã OTP gửi về điện thoại để hủy giao dịch |
| `MONEY_TRANSFER` | Yêu cầu chuyển tiền | Chuyển tiền vào "tài khoản tạm giữ" để chứng minh vô tội |
| `APP_INSTALL` | Dụ cài đặt ứng dụng lạ | Tải file `.apk` giả mạo cổng dịch vụ công |
| `CREDENTIAL_THEFT` | Đánh cắp thông tin nhạy cảm | Hỏi số CCCD, mật khẩu ngân hàng, số thẻ tín dụng |

## Bộ dữ liệu nghiên cứu (Dataset)

Dự án xây dựng bộ dữ liệu mô phỏng tiếng Việt gồm **~2.500 mẫu hội thoại văn bản** (ẩn danh hoàn toàn, không chứa dữ liệu cá nhân thật) và **50–100 mẫu âm thanh kiểm thử**:

* **6 nhóm kịch bản lừa đảo:** Giả danh cơ quan nhà nước (400), Lừa đảo ngân hàng (400), Đầu tư tài chính (300), Chuyển tiền giả mạo (300), Tuyển dụng việc làm online (200), Thao túng tâm lý khác (200).
* **Hội thoại bình thường (500):** Giao tiếp đời sống, công việc hàng ngày.
* **Hard Negatives (200):** Các cuộc gọi hợp pháp nhưng chứa từ khóa nhạy cảm (VD: nhân viên ngân hàng thật nhắc nợ thẻ tín dụng, shipper giục nhận hàng) nhằm giảm tỷ lệ báo động giả (*False Positive*).

## Công nghệ sử dụng (Tech Stack)

* **Ứng dụng Android:** Kotlin, Android SDK (API 30+), giao diện Android native, `CallScreeningService`, `AudioRecord`, Room Database
* **AI Training & Optimization:** Python, PyTorch, Hugging Face Transformers (`PhoBERT`), ONNX, INT8 Quantization
* **On-device Inference:** ONNX Runtime Mobile, Sherpa-ONNX, Silero VAD

## Cấu trúc dự án (Project Structure)

```text
.
├── app/
│   └── src/main/
│       ├── assets/models/                # Đặt các model ONNX/ASR tại đây
│       ├── java/vn/ai/scamcalldetector/  # Mã nguồn Android Kotlin
│       └── res/layout/                   # Giao diện Android XML
├── build.gradle.kts
├── configs/                              # Cấu hình thí nghiệm và seed
├── data/                                 # Hướng dẫn dữ liệu, raw/processed bị ignore
├── notebooks/                            # Notebook phân tích/thử nghiệm
├── reports/                              # Báo cáo và kết quả sinh ra
├── src/scamcall_training/                # Mã nguồn pipeline Python
├── tests/                                # Kiểm thử Python
├── requirements.txt
├── pyproject.toml
├── settings.gradle.kts
├── .gitignore
└── gradle.properties
```

Ứng dụng Android Kotlin hiện là bộ khung giao diện; dịch vụ sàng lọc cuộc gọi,
database và suy luận AI cần được triển khai trước khi các tính năng phát hiện hoạt động.
Các tệp model và dữ liệu hội thoại không được tạo sẵn trong repository.

## Hướng dẫn cài đặt & Chạy thử (Getting Started)

### Yêu cầu môi trường

* **Android Studio** (khuyến nghị bản mới nhất kèm Android SDK, NDK, CMake)
* **JDK 17** và **Android Gradle Plugin** (được quản lý qua Android Studio/Gradle)
* Thiết bị Android thật hoặc máy ảo (Emulator) chạy **Android 11 (API 30) trở lên**
* **Python 3.9–3.12** (nếu chạy pipeline huấn luyện và xuất mô hình ONNX)

### Các bước cài đặt

1. **Clone repository:**

   ```bash
   git clone https://github.com/<username>/AI-ScamCall-Detector.git
   cd AI-ScamCall-Detector
   ```

2. **Mở dự án Android:**

   Mở repository trong Android Studio, chờ Gradle Sync hoàn tất và chọn thiết bị Android API 30+.

3. **Chuẩn bị mô hình ONNX (nếu đã có model):**

   * Đặt các file mô hình đã xuất (`phobert_scam_int8.onnx`, `silero_vad.onnx`, và bộ model ASR `sherpa-onnx-vi`) vào thư mục `app/src/main/assets/models/`.

4. **Chạy ứng dụng trên thiết bị:**

   Chọn cấu hình `app` trong Android Studio và nhấn **Run**.

5. **Chuẩn bị môi trường pipeline Python (tùy chọn):**

   ```bash
   python -m venv .venv
   # Windows PowerShell:
   .venv\Scripts\Activate.ps1
   # macOS/Linux:
   # source .venv/bin/activate
   python -m pip install -r requirements.txt
   python -m pip install --no-deps -e .
   ```

   Lệnh này cài các dependencies đã pin và package Python trong `src/`.

6. **Tái lập seed khi chạy pipeline:**

   Gọi `seed_everything()` trước khi tạo dữ liệu ngẫu nhiên hoặc khởi tạo model:

   ```python
   from pathlib import Path

   import yaml

   from scamcall_training import seed_everything

   config = yaml.safe_load(Path("configs/default.yaml").read_text(encoding="utf-8"))
   seed_everything(config["seed"])
   ```

   Seed mặc định là `42`; helper cũng bật các phép toán deterministic của PyTorch.
   Để tái lập tuyệt đối, cần giữ nhất quán phiên bản thư viện, phần cứng và backend.
   Nếu cần ổn định thứ tự duyệt hash, đặt `PYTHONHASHSEED=42` trước khi khởi chạy
   Python vì giá trị này được đọc lúc interpreter khởi động.

   Chạy kiểm thử pipeline bằng `python -m unittest discover -s tests -v`.

7. **Cấp quyền trên ứng dụng (sau khi tích hợp dịch vụ Android):**

   * Tích hợp `CallScreeningService` trước khi yêu cầu quyền **Ứng dụng sàng lọc cuộc gọi (`ROLE_CALL_SCREENING`)**.
   * Tích hợp tính năng thu âm hợp lệ trước khi yêu cầu quyền **Micro (`RECORD_AUDIO`)**.
   * Bộ khung hiện tại chưa có màn hình cấp quyền hoặc các dịch vụ trên.

## Giới hạn kỹ thuật & Lưu ý sử dụng

1. **Giới hạn thu âm cuộc gọi của Android 11+:** Hệ điều hành Android không cho phép ứng dụng bên thứ ba tự động ghi âm luồng thoại hai chiều của cuộc gọi di động. Ứng dụng chỉ kích hoạt phân tích hội thoại khi người dùng chủ động bật micro (ví dụ kịch bản bật loa ngoài) hoặc nạp tệp âm thanh kiểm thử.
2. **Xử lý khi thiếu âm thanh:** Khi không có luồng âm thanh khả dụng, hệ thống vận hành ở chế độ đánh giá metadata và hiển thị thông báo rõ giới hạn (*"Chưa phân tích nội dung hội thoại"*), tuyệt đối không mặc định kết luận cuộc gọi là an toàn.
3. **Tính chất hỗ trợ:** Kết quả phân tích mang tính chất cảnh báo sớm hỗ trợ người dùng nâng cao cảnh giác, không thay thế hoàn toàn phán đoán của con người.

## Nhóm thực hiện (Contributors)

Đồ án tốt nghiệp — Nhóm phát triển **AI ScamCall Detector**:

* **Thành viên 1:** Kiến trúc hệ thống, Android Native (`CallScreeningService`, `AudioRecord`) & giao diện Kotlin
* **Thành viên 2:** Xử lý tín hiệu tiếng nói (VAD/ASR), Huấn luyện NLP (`PhoBERT`), Risk Fusion & Tối ưu ONNX
* **Thành viên 3:** Khảo sát nghiệp vụ, Xây dựng & Gán nhãn bộ dữ liệu (2.500 mẫu), Kiểm thử (QA)

## Giấy phép (License)

Dự án phục vụ mục đích nghiên cứu học thuật và đồ án tốt nghiệp. Vui lòng trích dẫn nguồn nếu sử dụng lại mã nguồn hoặc cấu trúc bộ dữ liệu...
