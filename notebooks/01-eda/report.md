# 📊 BÁO CÁO KỸ THUẬT: PHÂN TÍCH KHÁM PHÁ DỮ LIỆU (EDA) VÀ CHUẨN HÓA SCHEMA

**Dự án:** Phát hiện Hội thoại Lừa đảo (Scam Detection) trên Thiết bị Di động  
**Giai đoạn:** 01 - Thu thập, Khảo sát (EDA), Làm sạch & Chuẩn hóa Dữ liệu (Data Harmonization)  
**Nguồn dữ liệu đầu vào:** `BothBosu`, `DailyDialog (ConvLab)`, `TeleAntiFraud-28k`

---

## 1. Tổng quan & Mục tiêu Triển khai

Giai đoạn này tập trung vào việc hợp nhất ba bộ dữ liệu hội thoại đa ngôn ngữ (Tiếng Anh và Tiếng Trung) có cấu trúc nguyên bản khác nhau về một định dạng chuẩn duy nhất, đồng thời giải quyết các vấn đề cốt lõi về chất lượng dữ liệu trước khi đưa vào huấn luyện mô hình:

1. **Khảo sát & EDA:** Đánh giá phân bổ số lượng mẫu, độ dài văn bản (ký tự, từ) và số lượt thoại (`turns`) nhằm xác định siêu tham số `max_sequence_length` tối ưu cho việc suy luận trên thiết bị di động (Mobile deployment).
2. **Chuẩn hóa cấu trúc (Schema Harmonization):** Đồng bộ hóa toàn bộ dữ liệu thô về 7 trường tiêu chuẩn: `sample_id`, `conversation_text`, `class_label`, `behavior_labels`, `scenario_type`, `source_type`, và `split`.
3. **Khai phá Hard Negatives:** Trích xuất các hội thoại đời thường hợp pháp (`Non-scam`) nhưng chứa các từ khóa nhạy cảm về tài chính, ngân hàng, việc làm nhằm giảm thiểu tỷ lệ báo động giả (False Positives).
4. **Khử trùng lặp & Chống rò rỉ dữ liệu (Deduplication & Leakage Prevention):** Loại bỏ các mẫu trùng lặp hoàn toàn (Exact Duplicates) và trùng lặp gần (Near-duplicates), sau đó phân chia tập dữ liệu huấn luyện theo kịch bản (`scenario_type`).
5. **Trích xuất tập con PoC Tiếng Việt:** Xây dựng tập dữ liệu mẫu cân bằng (1.200 hội thoại) phục vụ quy trình dịch thuật, khử định danh (PII) và đánh giá mô hình PhoBERT.

---

## 2. Kết quả Khảo sát Dữ liệu Thô (Raw Data EDA)

Quá trình đọc và phân tích trực tiếp từ các tệp nguồn (`agent_conversation_all.csv`, `dialogues.json`, `scam.json`, `harmless.json`) ghi nhận tổng cộng **29.082 mẫu hội thoại** trước khi làm sạch:

| Nguồn dữ liệu | Phân loại gốc | Số lượng mẫu | Số lượt thoại TB (Min - Max) | Độ dài ký tự TB (Max) | Độ dài từ TB (Max) |
| :--- | :--- | :---: | :---: | :---: | :---: |
| **BothBosu** | Scam & Non-scam | 1.600 | 11,97 (3 - 20) | 2.993,51 (13.287) | 653,72 (2.652) |
| **DailyDialog (ConvLab)** | Non-scam | 13.118 | 7,85 (1 - 35) | 459,84 (N/A) | 88,10 (774) |
| **TeleAntiFraud (Scam)** | Scam | 3.353 | 10,51 (7 - 22) | 689,95 (1.426) | 149,60 (310) |
| **TeleAntiFraud (Harmless)** | Non-scam | 11.011 | 11,04 (7 - 34) | 656,04 (1.572) | 156,61 (491) |
| **Tổng cộng (Raw)** | — | **29.082** | — | — | — |

### 💡 Nhận xét & Đề xuất Kỹ thuật từ EDA:
* **Sự chênh lệch về độ dài văn bản:** Các hội thoại từ nguồn **BothBosu** có độ dài vượt trội (trung bình ~654 từ, tối đa lên tới 2.652 từ) do cấu trúc kịch bản đóng vai chi tiết giữa `Suspect` và `Innocent`. Ngược lại, **TeleAntiFraud** (tiếng Trung) và **DailyDialog** (tiếng Anh) ngắn gọn hơn đáng kể (trung bình từ 33 đến 157 từ).
* **Lưu ý kỹ thuật về cấu trúc định dạng:** Trong bước hợp nhất (Cell 28), chuỗi hội thoại của `BothBosu` được giữ nguyên trên một dòng duy nhất (không chứa ký tự xuống dòng `\n`), dẫn đến chỉ số `avg_turns` sau hợp nhất hiển thị là `1.00` khi đếm theo `\n`. Cần lưu ý chuẩn hóa lại dấu phân tách lượt thoại (`\n` trước mỗi nhãn `Innocent:`/`Suspect:`) ở bước tiền xử lý tiếp theo để đồng bộ định dạng đầu vào cho mô hình.
* **Khuyến nghị `max_sequence_length`:** Với phần lớn hội thoại thực tế (TeleAntiFraud & DailyDialog) nằm dưới ngưỡng 200 từ, cấu hình `max_sequence_length = 256` hoặc `512` tokens (kết hợp chiến lược cắt/trích xuất đoạn đầu và đoạn cuối - Head+Tail truncation cho các mẫu dài của BothBosu) sẽ đảm bảo cân bằng giữa độ chính xác và độ trễ (latency) trên thiết bị di động.

---

## 3. Chuẩn hóa Schema & Trích xuất Hard Negatives

### 3.1. Phân bổ Dữ liệu sau Hợp nhất (Trước Deduplication)
Toàn bộ 29.082 mẫu đã được ánh xạ thành công vào DataFrame chuẩn `df_harmonized`:
* **Phân bổ nhãn lớp (`class_label`):**
  * `Non-scam`: **24.929 mẫu** (85,72%)
  * `Scam`: **4.153 mẫu** (14,28%)
* **Phân bổ theo nguồn (`source_type`):**
  * `TeleAntiFraud`: **14.364 mẫu** (49,39%)
  * `DailyDialog`: **13.118 mẫu** (45,11%)
  * `BothBosu`: **1.600 mẫu** (5,50%)

### 3.2. Kết quả Trích xuất Hard Negatives
Sử dụng bộ biểu thức chính quy (Regex) gồm 17 từ khóa nhạy cảm trong lĩnh vực tài chính, ngân hàng và tuyển dụng (`money`, `bank`, `transaction`, `cash`, `job`, `salary`, `transfer`, `pay`, `credit card`, `credit`, `card`, `deposit`, `account`, `fee`, `bill`, `rent`, `check`), hệ thống đã lọc từ tập `DailyDialog`:
* **Số lượng Hard Negatives trích xuất được:** **3.132 mẫu** (chiếm **23,88%** tổng số hội thoại của DailyDialog).
* **Số lượng hội thoại đời thường còn lại (`daily_life`):** **9.986 mẫu** (76,12%).
* Các mẫu này được cập nhật `scenario_type = 'hard_negative'` trong khi vẫn giữ nguyên `class_label = 'Non-scam'`.

---

## 4. Khử trùng lặp (Deduplication) & Chống Rò rỉ Dữ liệu

### 4.1. Quy trình Làm sạch Dữ liệu
1. **Khử trùng lặp chính xác (Exact Duplicates):** So khớp toàn văn trường `conversation_text`, hệ thống phát hiện và loại bỏ **6.245 mẫu** trùng lặp hoàn toàn (chủ yếu đến từ nguồn `TeleAntiFraud` giảm từ 14.364 xuống còn 9.011 mẫu, và `DailyDialog` giảm từ 13.118 xuống còn 12.226 mẫu).
2. **Khử trùng lặp gần (Near-Duplicates):** Áp dụng vector hóa `TF-IDF` (5.000 đặc trưng) và tính toán độ tương đồng `Cosine Similarity` trên nhóm nhãn `Scam` với ngưỡng loại bỏ $\ge 0.90$. Kết quả ghi nhận **0 mẫu** bị loại thêm ở bước này.
3. **Quy mô tập dữ liệu tinh sạch cuối cùng:** **22.837 mẫu**.

| Chỉ số | Trước Deduplication | Sau Deduplication | Biến động |
| :--- | :---: | :---: | :---: |
| **Tổng số mẫu** | 29.082 | **22.837** | -6.245 (-21,47%) |
| **Nhãn `Non-scam`** | 24.929 | **18.689** | -6.240 (-25,03%) |
| **Nhãn `Scam`** | 4.153 | **4.148** | -5 (-0,12%) |
| **Hard Negatives** | 3.132 | **2.960** | -172 (-5,49%) |

### 4.2. Phân chia Tập Huấn luyện (Stratified Split theo Kịch bản)
Để ngăn chặn rò rỉ dữ liệu (Data Leakage) và đảm bảo mọi kịch bản lừa đảo/đời thường đều xuất hiện đồng đều ở các giai đoạn đánh giá, dữ liệu được chia ngẫu nhiên (`seed=42`) theo từng nhóm `scenario_type` với tỷ lệ **80% Train / 10% Validation / 10% Test**:

| Kịch bản (`scenario_type`) | Nguồn gốc | Tập `train` (80%) | Tập `val` (10%) | Tập `test` (10%) | Tổng cộng |
| :--- | :--- | :---: | :---: | :---: | :---: |
| `daily_life` | DailyDialog | 7.412 | 927 | 927 | **9.266** |
| `tele_normal` | TeleAntiFraud | 4.530 | 566 | 567 | **5.663** |
| `tele_scam` | TeleAntiFraud | 2.678 | 335 | 335 | **3.348** |
| `hard_negative` | DailyDialog | 2.368 | 296 | 296 | **2.960** |
| `appointment` | BothBosu | 160 | 20 | 20 | **200** |
| `delivery` | BothBosu | 160 | 20 | 20 | **200** |
| `insurance` | BothBosu | 160 | 20 | 20 | **200** |
| `refund` | BothBosu | 160 | 20 | 20 | **200** |
| `reward` | BothBosu | 160 | 20 | 20 | **200** |
| `ssn` | BothBosu | 160 | 20 | 20 | **200** |
| `support` | BothBosu | 160 | 20 | 20 | **200** |
| `wrong` | BothBosu | 160 | 20 | 20 | **200** |
| **Tổng cộng** | — | **18.268** | **2.284** | **2.285** | **22.837** |

---

## 5. Trích xuất Tập con Đại diện cho Nhánh PoC Tiếng Việt

Nhằm phục vụ việc đánh giá khả năng thích ứng ngôn ngữ của mô hình **PhoBERT** trước khi dịch toàn bộ dữ liệu quy mô lớn, một tập con cân bằng gồm **1.200 mẫu** đã được trích xuất và lưu trữ:

* **Cấu trúc phân bổ nhãn mục tiêu:**
  * **400 mẫu `Scam`**: Gồm 312 mẫu từ `tele_scam` và 88 mẫu chia đều cho các kịch bản của `BothBosu` (`ssn`: 28, `reward`: 22, `refund`: 22, `support`: 16, `delivery`: 9, `wrong`: 4, `appointment`: 4, `insurance`: 3 — *lưu ý: BothBosu có chứa cả nhãn Scam và Non-scam trong các kịch bản này*).
  * **400 mẫu `Hard Negatives`**: Lấy từ tập `hard_negative` của `DailyDialog`.
  * **400 mẫu `Non-scam` thông thường**: Gồm 244 mẫu từ `daily_life` (`DailyDialog`) và 136 mẫu từ `tele_normal` (`TeleAntiFraud`), cùng 20 mẫu lành tính từ `BothBosu`.
* **Phân bổ theo nguồn trong tập PoC:** `DailyDialog` (644 mẫu), `TeleAntiFraud` (448 mẫu), `BothBosu` (108 mẫu).

---

## 6. Các Tạo tác (Artifacts) Đã Xuất & Bước Tiếp Theo

### 6.1. Danh sách Tệp Đầu ra
1. `raw/poc_english_subset.json`: Tệp JSON chứa 1.200 mẫu hội thoại đại diện sẵn sàng cho bước dịch thuật.
2. `reports/eda_summary.json`: Tệp JSON lưu trữ toàn bộ chỉ số thống kê tổng hợp sau quá trình EDA và làm sạch.

### 6.2. Hành động Tiếp theo (Next Steps)
1. **Chuẩn hóa định dạng lượt thoại (Turn Formatting):** Chèn ký tự xuống dòng `\n` trước các thẻ người nói (`Innocent:`, `Suspect:`) trong nguồn `BothBosu` để thống nhất cấu trúc phân tách lượt thoại với hai nguồn còn lại.
2. **Dịch thuật & Bản địa hóa (Localization):** Tiến hành dịch tập `poc_english_subset.json` sang tiếng Việt, đồng thời thay thế các thực thể định danh cá nhân (PII) và bối cảnh văn hóa (ví dụ: chuyển đổi `SSN` sang `CCCD`, đơn vị tiền tệ `$` sang `VNĐ`, tên ngân hàng/dịch vụ phù hợp với Việt Nam).
3. **Huấn luyện Baseline PoC:** Tinh chỉnh (Fine-tune) mô hình PhoBERT trên tập dữ liệu tiếng Việt đã bản địa hóa và đánh giá hiệu năng đặc biệt trên nhóm `hard_negative` để kiểm soát tỷ lệ cảnh báo nhầm.