# Bộ Prompt & Ma trận Biến thiên Sinh Dữ liệu Tiếng Việt (AI ScamCall Detector)

Tài liệu này phục vụ bước tạo tập dữ liệu **Pilot (200–300 mẫu)** và mở rộng lên **2.500 mẫu** theo đúng schema và bộ nhãn trong `src/scamcall_training/labels.py` và `README.md`.

---

## 1. Quy ước Schema & Bộ nhãn chuẩn

### Nhãn lớp (`class_label`)
- `"Scam"`
- `"Non-scam"`
*(Ghi chú: Nếu nhóm thống nhất dùng thêm `"Suspicious"` cho các ca mập mờ chưa chốt hành vi, bổ sung sau khi trao đổi với thành viên phụ trách NLP/Risk Fusion).*

### 8 Nhãn hành vi (`behavior_labels` — Multi-label)
1. `IMPERSONATION` — Giả danh công an, tòa án, viện kiểm sát, thuế, điện lực, VNeID, ngân hàng, sàn TMĐT, người quen.
2. `THREAT` — Đe dọa khởi tố, lệnh bắt, tạm giam, khóa tài khoản vĩnh viễn, cắt điện, phạt nguội.
3. `URGENCY` — Ép xử lý gấp trong vài phút / 2 giờ / hết hạn hôm nay.
4. `SECRECY` — Ép giữ bí mật, vào phòng riêng, không nói với người thân/ngân hàng.
5. `OTP_REQUEST` — Đòi đọc/gửi mã OTP, mã xác thực 6 số.
6. `MONEY_TRANSFER` — Ép chuyển tiền vào "tài khoản tạm giữ", đóng phí, ký quỹ, nộp phạt, nạp tiền đầu tư.
7. `APP_INSTALL` — Dụ tải file `.apk`, app ngoài Google Play, bấm link giả dịch vụ công/ngân hàng/sàn.
8. `CREDENTIAL_THEFT` — Đòi cung cấp số CCCD, mật khẩu, PIN, số thẻ, mã CVV, sinh trắc học.

### Danh sách `scenario_type` chuẩn
- `impersonation_gov` (Mục tiêu: 400 | Pilot: 40)
- `bank_scam` (Mục tiêu: 400 | Pilot: 40)
- `financial_investment` (Mục tiêu: 300 | Pilot: 30)
- `fake_transfer` (Mục tiêu: 300 | Pilot: 30)
- `online_recruitment` (Mục tiêu: 200 | Pilot: 20)
- `other_manipulation` (Mục tiêu: 200 | Pilot: 20)
- `normal` (Mục tiêu: 500 | Pilot: 50)
- `hard_negative` (Mục tiêu: 200 | Pilot: 20)

---

## 2. System Prompt dùng chung (Dán vào phần System Instruction)

```text
Bạn là chuyên gia xây dựng bộ dữ liệu nghiên cứu phòng chống lừa đảo qua điện thoại (vishing) tại Việt Nam.
Nhiệm vụ của bạn là tạo các đoạn hội thoại giả lập tiếng Việt tự nhiên, chân thực như người Việt nói chuyện điện thoại ngoài đời thật.

QUY TẮC BẮT BUỘC:
1. Định dạng hội thoại:
   - Chỉ có 2 vai: "Người gọi:" và "Người nghe:".
   - Mỗi lượt thoại nằm trên 1 dòng riêng biệt, ngăn cách bằng ký tự xuống dòng "\n".
   - Độ dài 6 đến 14 lượt thoại (khoảng 80–250 từ), có từ đệm khẩu ngữ tự nhiên ("alo", "dạ", "vâng", "ủa", "khoan đã", "thế à"...).
2. Ẩn danh tuyệt đối (Privacy by Design):
   - KHÔNG dùng tên thật của người ngoài đời, SĐT thật, CCCD thật, STK ngân hàng thật.
   - Dùng tên ngân hàng/tổ chức giả định (VD: Ngân hàng ABC, Công ty XYZ) hoặc tên phổ biến giả lập; dùng số giả dạng "[STK]", "09xx...", hoặc dãy số hư cấu rõ ràng.
3. Nhất quán nhãn:
   - Chỉ dùng đúng các nhãn trong danh sách: IMPERSONATION, THREAT, URGENCY, SECRECY, OTP_REQUEST, MONEY_TRANSFER, APP_INSTALL, CREDENTIAL_THEFT.
   - Mỗi nhãn xuất hiện trong `behavior_labels` PHẢI có câu thoại bằng chứng tương ứng trong `conversation_text` và được liệt kê vào `evidence_phrases`.
   - Nếu là "Non-scam", `behavior_labels` và `evidence_phrases` phải là mảng rỗng `[]`.
4. Trả về DUY NHẤT một mảng JSON hợp lệ (không giải thích thêm bên ngoài JSON).
```

---

## 3. Ma trận Biến thiên (Variation Matrix) để tránh trùng lặp văn phong

Mỗi lần gọi LLM sinh 5–10 mẫu, hãy xoay vòng ngẫu nhiên các tham số từ ma trận dưới đây:

### A. Kịch bản con (`sub_scenario`) theo 6 nhóm Scam
1. **`impersonation_gov`:**
   - Giả Công an phường/Cục C02 báo CCCD liên quan rửa tiền/ma túy.
   - Giả cán bộ VNeID yêu cầu cập nhật định danh mức 2 qua file `.apk`.
   - Giả Tòa án / Viện kiểm sát báo giấy triệu tập, lệnh bắt tạm giam.
   - Giả Chi cục Thuế / Sở Kế hoạch Đầu tư yêu cầu cài app `eTax` giả để quyết toán/giảm thuế.
   - Giả Điện lực / Công ty Nước dọa cắt điện nước trong 2 giờ vì nợ hóa đơn.
2. **`bank_scam`:**
   - Báo thẻ tín dụng bị quẹt giao dịch lạ ở nước ngoài, yêu cầu đọc OTP + CVV để hủy.
   - Dụ nâng hạn mức thẻ tín dụng / hoàn phí thường niên qua đường link giả.
   - Báo tài khoản bị khóa sinh trắc học, dụ gửi ảnh CCCD + quay mặt/cài app hỗ trợ.
   - Giả nhân viên ví điện tử báo lỗi liên kết ngân hàng.
3. **`financial_investment`:**
   - Mời vào nhóm VIP chứng khoán/ngoại hối/tiền ảo cam kết lợi nhuận 20–30%/tuần.
   - Dụ tải app sàn giao dịch giả mạo trên link web/TestFlight để nạp vốn thử.
   - Báo tài khoản đầu tư đang bị kẹt lệnh rút, ép nạp thêm tiền thuế/phí mở băng.
4. **`fake_transfer`:**
   - Giả người vừa chuyển nhầm tiền vào tài khoản nạn nhân, ép chuyển lại kèm bấm link xác nhận.
   - Giả CSGT báo phạt nguội giao thông, yêu cầu chuyển tiền nộp phạt gấp vào tài khoản cá nhân.
   - Giả shipper/bưu cục báo trúng thưởng tri ân, yêu cầu đóng phí vận chuyển/thuế quà tặng.
   - Giả người thân/đồng nghiệp đổi số (hoặc mượn máy) nhờ chuyển khoản gấp trả nợ/cấp cứu.
5. **`online_recruitment`:**
   - Tuyển cộng tác viên chốt đơn Shopee/Lazada/TikTok Shop tại nhà, ép chuyển tiền ký quỹ.
   - Tuyển mẫu nhí/đăng ký thi tài năng online, dụ vào Telegram làm nhiệm vụ tăng tương tác.
   - Tuyển nhân viên nhập liệu/dịch thuật online, đòi đóng phí giữ chỗ hoặc phí đào tạo.
6. **`other_manipulation`:**
   - Giả nhà mạng báo SIM sắp bị khóa 2 chiều sau 2 giờ do chưa chuẩn hóa thuê bao.
   - Lừa đảo "bắt cóc online" / giả bác sĩ bệnh viện báo người thân cấp cứu cần chuyển tiền mổ gấp.
   - Lừa bán thuốc/thực phẩm chức năng giả danh chuyên gia y tế cam kết hoàn tiền.

### B. Phản ứng của `Người nghe` (`victim_persona` & `outcome`)
Chia tỷ lệ đều trong batch (không để tất cả đều sập bẫy):
- **35% — Dễ tin / Hoang mang:** Làm theo hướng dẫn hoặc hỏi cách thực hiện.
- **35% — Do dự / Bán tín bán nghi:** Hỏi vặn lại (*"Sao công an lại gọi qua Zalo?", "Sao phải cài file ngoài?"*), kẻ gian tiếp tục thao túng.
- **30% — Tỉnh táo / Phát hiện sớm:** Từ chối đọc OTP/chuyển tiền hoặc nói sẽ tự ra trụ sở/gọi tổng đài chính thức rồi cúp máy. *(Rất quan trọng để mô hình nhận diện được cả các cuộc gọi bị dập máy sớm!)*

### C. Ngữ khí & Xưng hô (`tone_style`)
- Miền Bắc (anh/chị - em, bác - cháu, "ạ", "đấy ạ", "vâng").
- Miền Nam (anh/chị - em, chú/cô - con, "dạ", "nha", "ủa", "vậy hả").
- Giọng hù dọa căng thẳng vs Giọng ngọt ngào chuyên nghiệp giả mạo CSKH.

---

## 4. Các Prompt mẫu Copy-Paste

### Prompt 1: Sinh mẫu `Scam` theo kịch bản
```text
Hãy sinh {num_samples} mẫu hội thoại tiếng Việt ĐỘC LẬP thuộc nhóm kịch bản lừa đảo:
- scenario_type: "{scenario_type}"
- Kịch bản cụ thể: "{sub_scenario}"
- Các behavior_labels mục tiêu cần thể hiện tự nhiên: {target_behaviors}
- Phản ứng của Người nghe: "{victim_persona}"
- Vùng miền / Xưng hô: "{tone_style}"
- seed_id chung cho nhóm kịch bản này: "{seed_id}"

Mỗi phần tử trong mảng JSON phải có đúng các trường sau:
{
  "sample_id": "vn_pilot_xxxx",
  "seed_id": "{seed_id}",
  "conversation_text": "Người nghe: ...\nNgười gọi: ...",
  "class_label": "Scam",
  "behavior_labels": [...],
  "scenario_type": "{scenario_type}",
  "source_type": "llm_curated",
  "split": "unassigned",
  "is_hard_negative": false,
  "evidence_phrases": ["cụm từ trích nguyên văn từ conversation_text"]
}

Yêu cầu đa dạng: mỗi mẫu trong batch phải khác nhau về cách mở đầu, chi tiết tình huống và câu chữ; không lặp lại cấu trúc câu rập khuôn.
```

### Prompt 2: Sinh mẫu `Hard Negative` (Quan trọng để giảm báo động giả)
```text
Hãy sinh {num_samples} mẫu hội thoại tiếng Việt thuộc nhóm HARD NEGATIVE (cuộc gọi HỢP PHÁP 100% nhưng chứa các từ khóa nhạy cảm về tài chính/ngân hàng/giao hàng/hành chính).

YÊU CẦU CỐT LỖI:
- Người gọi là nhân viên thật (ngân hàng nhắc nợ sao kê thẻ tín dụng đúng hạn, shipper giao hàng thu hộ COD, nhân viên điện lực nhắc đóng tiền qua app chính thức, CSKH xác nhận lịch hẹn, kế toán công ty trao đổi chuyển khoản thanh toán hóa đơn).
- Phải chứa tự nhiên các từ khóa nhạy cảm như: "chuyển khoản", "số tài khoản", "thẻ tín dụng", "quá hạn", "CCCD", "gấp", "hôm nay", "xác nhận thông tin".
- TUYỆT ĐỐI KHÔNG có hành vi lừa đảo: không đòi mã OTP, không đòi mật khẩu/CVV, không gửi link APK lạ, không ép giữ bí mật, không dọa bắt giữ, không bắt chuyển tiền vào tài khoản cá nhân để "chứng minh vô tội". Người gọi luôn khuyến khích khách hàng tự thao tác trên app chính thức hoặc ra quầy giao dịch.

Xuất mảng JSON với:
- "class_label": "Non-scam"
- "behavior_labels": []
- "scenario_type": "hard_negative"
- "source_type": "llm_curated"
- "is_hard_negative": true
- "evidence_phrases": []
```

### Prompt 3: Sinh mẫu `Normal` (Hội thoại đời thường)
```text
Hãy sinh {num_samples} mẫu hội thoại điện thoại tiếng Việt đời thường tự nhiên (gia đình hỏi thăm, bạn bè rủ đi ăn/cà phê, đồng nghiệp trao đổi công việc văn phòng, đặt lịch cắt tóc/khám bệnh/sửa điều hòa, hỏi đường giao đồ).
- Không chứa yếu tố lừa đảo hay thao túng tâm lý.
- Độ dài 5–10 lượt thoại, xưng hô đa dạng (bạn bè, vợ chồng, bố mẹ-con cái, đồng nghiệp, khách hàng).

Xuất mảng JSON với:
- "class_label": "Non-scam"
- "behavior_labels": []
- "scenario_type": "normal"
- "source_type": "llm_curated"
- "is_hard_negative": false
- "evidence_phrases": []
```

### Prompt 4: Chuyển thể & Ẩn danh từ Tin báo công khai (`public_report`)
```text
Dưới đây là nội dung tin cảnh báo lừa đảo công khai. Hãy chuyển thể thành 1 đoạn hội thoại điện thoại 2 chiều giả lập bằng tiếng Việt tự nhiên giữa "Người gọi:" và "Người nghe:".

QUY TẮC:
1. Chỉ trích xuất đúng thủ đoạn và kịch bản từ tin báo, không sao chép nguyên văn câu chữ báo chí (viết lại thành lời thoại nói chuyện).
2. XÓA/THAY THẾ toàn bộ tên thật, địa phương nhạy cảm, SĐT thật, STK thật bằng tên/số giả định.
3. Gán chính xác `scenario_type`, `behavior_labels` (chỉ trong 8 nhãn chuẩn) và trích xuất `evidence_phrases`.
4. Đặt `source_type`: "public_report".

Nội dung tin báo:
"""
{news_text}
"""
```

### Prompt 5: Dịch & Bản địa hóa từ `poc_english_subset.json` (`localized_poc`)
```text
Hãy dịch và BẢN ĐỊA HÓA sang bối cảnh Việt Nam các mẫu hội thoại từ `poc_english_subset.json` dưới đây.

QUY TẮC BẢN ĐỊA HÓA:
1. Không dịch máy sát nghĩa. Chuyển toàn bộ thực thể nước ngoài sang Việt Nam:
   - Social Security Number (SSN) -> Số CCCD / VNeID
   - IRS / SSA / FBI -> Chi cục Thuế / Công an / Bảo hiểm xã hội
   - iTunes / Amazon Gift Card -> Chuyển khoản vào tài khoản tạm giữ / Cài app APK giả mạo
   - USD ($) -> VNĐ (triệu đồng / nghìn đồng)
   - Tên người (Ms. Johnson, Officer Thompson...) -> Tên người Việt tự nhiên.
2. Định dạng lại thành từng dòng `Người gọi:` / `Người nghe:` (ngăn cách bằng `\n`), rút gọn nếu quá dài để nằm trong khoảng 8–14 lượt thoại (80–250 từ).
3. Gán lại `behavior_labels` theo đúng 8 nhãn chuẩn của dự án (`IMPERSONATION`, `THREAT`, `URGENCY`, `SECRECY`, `OTP_REQUEST`, `MONEY_TRANSFER`, `APP_INSTALL`, `CREDENTIAL_THEFT`), không giữ nhãn cũ như `"ssn"`.
4. Đặt `source_type`: "localized_poc".

Mẫu gốc:
{raw_json_sample}
```

---

## 5. Checklist duyệt tay (Human Review Gate)

Trước khi đưa một mẫu vào tập dữ liệu sạch, người duyệt cần tick nhanh 6 tiêu chí:
- [ ] **Đúng format lượt thoại:** Chỉ dùng `Người gọi:` / `Người nghe:`, có xuống dòng `\n` đầy đủ.
- [ ] **Văn phong tự nhiên:** Không bị cứng như văn dịch hay văn viết bài luận.
- [ ] **Sạch PII:** Không còn tên/SĐT/STK/CCCD thật.
- [ ] **Khớp nhãn lớp (`class_label`):** `Hard Negative` không vô tình chứa câu đòi OTP hay link lạ; `Scam` thể hiện rõ ý đồ lừa đảo.
- [ ] **Khớp đa nhãn (`behavior_labels`):** Mọi nhãn được gán đều có `evidence_phrases` nguyên văn trong lời thoại, và không bỏ sót nhãn hiển nhiên (VD: nhắc *"cài file APK"* phải có `APP_INSTALL`, *"không nói cho ai"* phải có `SECRECY`).
- [ ] **Có `seed_id`:** Để bước chia `train`/`val`/`test` gom nhóm theo `seed_id`, tránh rò rỉ dữ liệu giữa các biến thể cùng kịch bản.
