# Báo cáo Notebook 2: Cleaning, Translation và PII Masking

## 1. Mục tiêu

Notebook 2 thực hiện bước chuẩn hóa và chuyển đổi dữ liệu hội thoại phục vụ POC AI ScamCall Detector. Các mục tiêu chính:

- Đọc và hợp nhất dữ liệu từ các file JSON, JSONL và CSV.
- Chuẩn hóa bản ghi về schema thống nhất.
- Tách nội dung hội thoại thành các lượt thoại (turns), đồng thời giữ nhãn người nói.
- Phát hiện và masking một số dạng thông tin nhận dạng cá nhân (PII).
- Dịch hội thoại tiếng Anh và tiếng Trung giản thể sang tiếng Việt.
- Kiểm tra tính toàn vẹn cấu trúc, placeholder và trạng thái dịch.
- Xuất dữ liệu dịch cùng các báo cáo phục vụ kiểm tra tiếp theo.

## 2. Phạm vi dữ liệu

Notebook xử lý ba nguồn dữ liệu:

| Dataset | Ngôn ngữ nguồn | Số mẫu | Tỷ lệ |
|---|---|---:|---:|
| BothBosu | Tiếng Anh | 108 | 9,00% |
| DailyDialog | Tiếng Anh | 644 | 53,67% |
| TeleAntiFraud | Tiếng Trung giản thể | 448 | 37,33% |
| **Tổng** | **Tiếng Anh và tiếng Trung** | **1.200** | **100%** |

Ánh xạ ngôn ngữ được sử dụng trong pipeline dịch:

| Dataset | Source language code | Target language code |
|---|---|---|
| BothBosu | `eng_Latn` | `vie_Latn` |
| DailyDialog | `eng_Latn` | `vie_Latn` |
| TeleAntiFraud | `zho_Hans` | `vie_Latn` |

## 3. Quy trình xử lý

### 3.1. Nạp và chuẩn hóa dữ liệu

Notebook tìm các file có định dạng JSON, JSONL và CSV trong thư mục dữ liệu đầu vào, đọc bản ghi và bổ sung thông tin nguồn file.

Các trường được chuẩn hóa gồm:

- `sample_id`: định danh hội thoại.
- `conversation_text`: nội dung hội thoại.
- `class_label`: nhãn phân loại.
- `behavior_labels`: nhãn hành vi.
- `scenario_type`: loại kịch bản.
- `source_type`: nguồn dữ liệu.
- `split`: phân chia dữ liệu.
- `num_turns_original`: số lượt thoại ban đầu nếu có.
- `is_hard_negative`: cờ hard negative.

Các hội thoại rỗng được loại bỏ và các bản ghi trùng `sample_id` được loại trùng. Notebook cũng có bước nhận diện ngôn ngữ dựa trên ký tự Trung, dấu tiếng Việt và mặc định tiếng Anh.

### 3.2. Tách lượt thoại

Với BothBosu và TeleAntiFraud, notebook nhận diện các nhãn người nói như:

- `Innocent`
- `Suspect`
- `người gọi`
- `người nghe`

Với DailyDialog, mỗi dòng không rỗng được tách thành một lượt thoại và gán luân phiên `Speaker 1` / `Speaker 2`.

Mỗi lượt thoại được biểu diễn bằng cấu trúc gồm `speaker` và `text`. Các đoạn không nhận diện được nhãn người nói trong parser tổng quát được giữ lại với speaker `Unknown`.

Notebook có bước thống kê số lượt thoại, số speaker, speaker không xác định và lượt thoại rỗng để hỗ trợ kiểm tra parser.

### 3.3. PII masking

Notebook triển khai masking bằng biểu thức chính quy (regex), với các nhóm:

| Nhóm PII | Placeholder |
|---|---|
| Email | `[EMAIL_n]` |
| Số an sinh xã hội | `[SSN_n]` |
| Thẻ tín dụng | `[CARD_n]` |
| Số điện thoại | `[PHONE_n]` |
| URL | `[URL_n]` |

Các nhóm được xử lý theo thứ tự CARD, SSN, EMAIL, URL và PHONE trong hàm masking chính. Số điện thoại được kiểm tra thêm độ dài và ngữ cảnh liên quan đến phone, telephone, mobile, call, contact, hotline, number, fax và một số từ khóa tiếng Trung.

Placeholder được tạo theo số thứ tự và giá trị đã nhận diện được thay bằng token dạng `[TYPE_n]`. Notebook thống kê số placeholder theo từng loại và theo từng dataset.

**Giới hạn của masking:** cách tiếp cận hiện tại dựa chủ yếu vào regex. Nó chưa bao phủ đầy đủ tên người, địa chỉ, ngày sinh, số tài khoản ngân hàng, OTP dạng chữ/số nói thành lời hoặc các PII không có định dạng cố định. Đặc biệt, số dạng chữ trong hội thoại tiếng Trung có thể không được regex nhận diện. Vì vậy, không thể xem việc masking hiện tại là bảo đảm loại bỏ toàn bộ PII.

### 3.4. Mô hình và cấu hình dịch

Mô hình sử dụng:

- Model: `facebook/nllb-200-distilled-600M`
- Thư viện: Hugging Face Transformers
- Thiết bị: CUDA nếu khả dụng, nếu không thì CPU
- Target language: `vie_Latn`

Cấu hình của lần chạy toàn bộ 1.200 mẫu (E1 – Baseline):

| Tham số | Giá trị |
|---|---:|
| `BATCH_SIZE` | 8 |
| `MAX_INPUT_LENGTH` | 512 tokens |
| `MAX_NEW_TOKENS` | 256 |
| `NUM_BEAMS` | 4 |
| `SELECTED_CONFIG` | `E1_baseline` |

Pipeline tách văn bản quanh placeholder, dịch các đoạn văn bản và chèn placeholder trở lại. Cách làm này nhằm tránh để mô hình tự dịch hoặc làm biến đổi placeholder.

Notebook cũng có phần thử nghiệm ba cấu hình trên 9 hội thoại:

- **E1 – Baseline:** dịch đoạn văn bản theo cấu hình baseline.
- **E2 – Chunking:** chia văn bản dài theo ranh giới câu trước khi dịch.
- **E3 – Chunking + Glossary:** E2 kết hợp thay thế một số thuật ngữ bằng glossary.

Các thuật ngữ trong glossary bao gồm `sweepstakes`, `social security number`, `event viewer`, `wechat id`, `微信号`, `验证码`, `工商银行` và `农商银行`.

Phần chạy toàn bộ 1.200 mẫu được cấu hình riêng ở E1 – Baseline. Do đó, kết quả 1.200 mẫu được báo cáo ở đây là kết quả E1, không phải E2 hoặc E3.

### 3.5. Kiểm tra trong quá trình dịch

Mỗi bản ghi đầu ra lưu các trường:

- `sample_id`, `source_type`, `src_lang`, `target_lang`, `config`.
- `translation_status`.
- `translated_turns`.
- `error`.
- `turn_integrity`.
- `placeholder_integrity`.
- `overlength_turn_indices`.
- `elapsed_seconds`.

Pipeline có checkpoint theo `sample_id`: khi chạy tiếp, các mẫu đã có trạng thái `success` được bỏ qua. Kết quả được ghi nối tiếp vào JSONL và flush sau mỗi bản ghi.

Kiểm tra `overlength_turn_indices` so sánh số token của từng lượt thoại nguồn với ngưỡng 512 tokens.

## 4. Kết quả thực nghiệm trên 1.200 mẫu

Kết quả được ghi nhận sau khi chạy pipeline E1 trên toàn bộ dataset:

### 4.1. Mức độ hoàn thành

| Chỉ tiêu | Kết quả |
|---|---:|
| Số mẫu kỳ vọng | 1.200 |
| Số bản ghi đầu ra | 1.200 |
| Trạng thái `success` | 1.200 |
| Trạng thái khác `success` | 0 |
| Số `sample_id` duy nhất | 1.200 |
| ID trùng trong đầu ra | 0 |
| Mẫu bị thiếu so với đầu vào | 0 |
| `turn_integrity = True` | 1.200 |
| `placeholder_integrity = True` | 1.200 |
| Hội thoại có lượt vượt 512 tokens | 0 |

Kết quả xác nhận pipeline đã tạo đủ 1.200 bản ghi và các kiểm tra cấu trúc được lưu trong quá trình dịch đều đạt.

### 4.2. Kết quả theo dataset

| Dataset | Số mẫu | `success` | Tỷ lệ thành công |
|---|---:|---:|---:|
| BothBosu | 108 | 108 | 100% |
| DailyDialog | 644 | 644 | 100% |
| TeleAntiFraud | 448 | 448 | 100% |
| **Tổng** | **1.200** | **1.200** | **100%** |

### 4.3. Thời gian xử lý

| Dataset | Số mẫu | Trung bình (giây/mẫu) | Trung vị (giây/mẫu) | Tổng (giây) |
|---|---:|---:|---:|---:|
| BothBosu | 108 | 18,59 | 15,22 | 2.007,28 |
| DailyDialog | 644 | 3,39 | 3,03 | 2.185,44 |
| TeleAntiFraud | 448 | 6,15 | 5,96 | 2.756,65 |
| **Tổng** | **1.200** | **5,79 (bình quân)** | — | **6.949,37** |

Tổng thời gian xử lý xấp xỉ **115,82 phút**. BothBosu có thời gian trung bình mỗi hội thoại cao nhất; DailyDialog thấp nhất. Thời gian có thể chịu ảnh hưởng bởi độ dài hội thoại, số lượt thoại và số đoạn phải dịch. Cần bổ sung thống kê token để kiểm chứng nguyên nhân.

## 5. Các file đầu ra

Các file được tạo trong phiên Google Colab:

| File | Định dạng | Vai trò |
|---|---|---|
| `translated_1200.jsonl` | JSONL | Kết quả dịch chính, mỗi dòng là một hội thoại |
| `translated_1200.csv` | CSV | Bản rút gọn phục vụ xem và thống kê |
| `translated_1200_E1_baseline.jsonl` | JSONL | Bản sao lưu baseline E1 |
| `translation_audit_1200.csv` | CSV | Báo cáo audit từng hội thoại, được tạo bởi cell audit cuối notebook |
| `translation_manual_review.csv` | CSV | Mẫu hội thoại được chọn để rà soát thủ công |
| `translation_audit_summary.json` | JSON | Tổng hợp số liệu audit |

`translated_1200_E1_baseline.jsonl` được tạo bằng thao tác sao chép `translated_1200.jsonl`; hai file có cùng nội dung tại thời điểm sao chép. Đây là bản dự phòng để bảo vệ kết quả E1 trước các thử nghiệm tiếp theo.

JSONL là định dạng đầu ra chính vì giữ được cấu trúc `translated_turns`, speaker và metadata. CSV chỉ chứa các trường rút gọn, phù hợp cho việc xem nhanh.

**Trạng thái audit:** notebook có cell audit để kiểm tra ID, số lượt thoại, speaker, placeholder, lượt dịch rỗng, trạng thái dịch, lượt vượt giới hạn và một số mẫu PII dạng số/email/URL. Tuy nhiên, các số liệu kết quả audit này chỉ được xác nhận sau khi chạy cell audit và xem báo cáo sinh ra. Không suy diễn `PASS` của audit từ trạng thái `success` trong file dịch.

## 6. Đánh giá và giới hạn

### 6.1. Những gì đã đạt được

- Hợp nhất và chuẩn hóa được ba nguồn dữ liệu với tổng 1.200 hội thoại.
- Chuyển nội dung hội thoại thành cấu trúc lượt thoại có speaker.
- Thực hiện masking một số loại PII phổ biến bằng placeholder.
- Dịch tiếng Anh và tiếng Trung giản thể sang tiếng Việt bằng cùng một mô hình NLLB.
- Hoàn thành 1.200/1.200 mẫu với trạng thái `success`.
- Bảo toàn số lượt thoại và placeholder theo các kiểm tra đã triển khai.
- Không có mẫu trùng hoặc thiếu trong kết quả đã thống kê.
- Có checkpoint và file baseline để hỗ trợ chạy lại và so sánh thí nghiệm.

### 6.2. Những gì chưa được chứng minh

Các kiểm tra hiện tại chủ yếu đánh giá tính toàn vẹn cấu trúc, không đánh giá đầy đủ chất lượng ngữ nghĩa. Cụ thể:

1. `turn_integrity = True` chỉ cho biết số lượt thoại đầu ra bằng số lượt thoại đầu vào; không chứng minh toàn bộ nội dung trong từng lượt đã được dịch đầy đủ.
2. `placeholder_integrity = True` chỉ cho biết chuỗi placeholder được bảo toàn theo phép so sánh đang dùng; không chứng minh mọi PII đã được phát hiện và masking.
3. Không có chỉ số BLEU, chrF, COMET hoặc đánh giá thủ công có quy trình để kết luận chất lượng dịch.
4. Không có phép đo riêng về bảo toàn thông tin quan trọng của scam call như số tiền, số điện thoại, thời hạn, tên tổ chức, yêu cầu chuyển tiền hoặc yêu cầu cung cấp mã xác minh.
5. Không có kiểm định đầy đủ đối với tên riêng, địa chỉ, ngày sinh, số tài khoản, OTP và số tiếng Trung được đọc thành lời.
6. Kiểm tra ngưỡng 512 tokens ở cấp lượt thoại không phải là phép đo trực tiếp chất lượng dịch hoặc phát hiện mọi dạng mất nội dung.

Kết quả đọc mẫu trước đó cũng cho thấy cần chú ý đến dịch sai thuật ngữ/tên tổ chức, câu bị lược bỏ, cụm từ đa nghĩa và cách diễn đạt thiếu tự nhiên. Vì vậy, tỷ lệ `success` 100% không được diễn giải thành tỷ lệ dịch chính xác 100%.

## 7. Hướng cải tiến tiếp theo

1. **Hoàn thiện PII masking:** bổ sung kiểm tra tên người, địa chỉ, ngày sinh, số tài khoản, OTP và các dạng số đọc thành lời trong tiếng Trung; đánh giá false positive và false negative trên tập mẫu gán nhãn.
2. **Đánh giá chất lượng dịch:** xây dựng tập kiểm tra phân tầng theo dataset và độ dài hội thoại; đánh giá thủ công về độ chính xác ngữ nghĩa, độ đầy đủ, tính tự nhiên và thuật ngữ.
3. **Đánh giá bảo toàn bằng chứng scam:** kiểm tra các trường thông tin quan trọng như số tiền, thời hạn, tổ chức, phương thức liên hệ, yêu cầu cung cấp PII/OTP và hành động mà đối tượng yêu cầu.
4. **Cải tiến chunking:** chia đoạn có nhận biết ranh giới câu, xử lý riêng câu vượt ngưỡng và ghi log token trước/sau chia đoạn để tránh cắt nội dung âm thầm.
5. **Cải tiến glossary:** bảo vệ thuật ngữ trước khi dịch hoặc dùng cơ chế thay thế có kiểm soát; kiểm tra riêng tên ngân hàng, ứng dụng và thuật ngữ lừa đảo.
6. **So sánh có kiểm soát:** giữ E1 làm baseline; chạy E2/E3 hoặc cấu hình mới trên cùng tập mẫu và cùng điều kiện, sau đó so sánh chất lượng, thời gian và tài nguyên.
7. **Tạo dữ liệu song ngữ:** lưu đồng thời `original_turns` và `translated_turns` để phục vụ đánh giá, truy vết lỗi và tái lập thí nghiệm.

## 8. Kết luận

Notebook 2 đã hoàn thành pipeline tiền xử lý, masking một số nhóm PII và dịch toàn bộ **1.200 hội thoại** từ tiếng Anh/tiếng Trung giản thể sang tiếng Việt bằng cấu hình E1 – Baseline. Theo kết quả chạy được ghi nhận, cả 1.200 mẫu đều có trạng thái `success`, không có ID trùng hoặc thiếu, và các kiểm tra `turn_integrity` cùng `placeholder_integrity` đều đạt.

Đây là kết quả hoàn thành về mặt xử lý dữ liệu và tính toàn vẹn cấu trúc. Chưa đủ cơ sở để kết luận dữ liệu đã ẩn danh hoàn toàn hoặc bản dịch đạt chất lượng ngữ nghĩa mong muốn. Hai việc cần ưu tiên trước khi dùng dữ liệu cho huấn luyện/đánh giá mô hình là **audit PII toàn diện hơn** và **đánh giá thủ công chất lượng dịch, đặc biệt các thông tin quan trọng trong kịch bản lừa đảo**.

---

## Phụ lục: Cấu trúc một bản ghi JSONL

Một bản ghi trong `translated_1200.jsonl` có dạng:

```json
{
  "sample_id": "bothbosu_149",
  "source_type": "BothBosu",
  "src_lang": "eng_Latn",
  "target_lang": "vie_Latn",
  "config": "E1_baseline",
  "translation_status": "success",
  "translated_turns": [
    {
      "speaker": "Innocent",
      "text": "Xin chào."
    },
    {
      "speaker": "Suspect",
      "text": "Nội dung hội thoại đã dịch..."
    }
  ],
  "error": null,
  "turn_integrity": true,
  "placeholder_integrity": true,
  "overlength_turn_indices": [],
  "elapsed_seconds": 5.2
}
```

*Lưu ý: ví dụ trên minh họa schema; `elapsed_seconds` và nội dung thực tế thay đổi theo từng bản ghi.*
