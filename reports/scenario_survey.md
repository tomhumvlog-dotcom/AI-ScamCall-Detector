# Báo cáo Khảo sát Kịch bản Lừa đảo qua Điện thoại (Vishing) tại Việt Nam

**Dự án:** AI ScamCall Detector  
**Giai đoạn:** Khảo sát nghiệp vụ & Xây dựng từ điển kịch bản (chuẩn bị cho bước sinh dữ liệu Pilot 200–300 mẫu và tập 2.500 mẫu)  
**Tham chiếu chuẩn dữ liệu:** `src/scamcall_training/labels.py`, `data/templates/llm_data_generation_prompts.md`, `data/README.md`

---

## 1. Khung phân loại chuẩn & Ánh xạ Schema

### 1.1. Ánh xạ nhóm khảo sát sang `scenario_type` của dự án

| Nhóm trong yêu cầu khảo sát | `scenario_type` chuẩn trong repo | Chỉ tiêu mẫu (Pilot / Tổng) | Ghi chú ánh xạ |
| :--- | :--- | :---: | :--- |
| Giả danh công an, tòa án, VKS, thuế, VNeID, điện lực | `impersonation_gov` | 40 / 400 | Bao gồm cả giả danh cơ quan nhà nước, BHXH, điện lực |
| Giả danh ngân hàng, ví điện tử | `bank_scam` | 40 / 400 | Dùng chung nhóm cho các kịch bản thẻ, sinh trắc học, ví điện tử |
| Lừa chiếm đoạt mã OTP | `bank_scam` / `fake_transfer` *(+ nhãn `OTP_REQUEST`)* | Nằm trong `bank_scam` & `fake_transfer` | Trong schema dự án, OTP được tách thành nhãn hành vi `OTP_REQUEST` để tránh trùng lặp với `bank_scam` |
| Đầu tư tài chính | `financial_investment` | 30 / 300 | Forex, chứng khoán quốc tế giả, vàng trực tuyến, tiền ảo đa cấp |
| Chuyển tiền giả mạo | `fake_transfer` | 30 / 300 | Chuyển nhầm tiền, phạt nguội, shipper giả, giả giọng người thân |
| Tuyển dụng giả | `online_recruitment` | 20 / 200 | CTV chốt đơn TMĐT, nhiệm vụ Telegram, mẫu nhí, nhập liệu |
| Thao túng tâm lý khác *(mở rộng theo repo)* | `other_manipulation` | 20 / 200 | Khóa SIM sau 2 giờ, "bắt cóc online", giả bác sĩ/trường báo cấp cứu |
| Cuộc gọi hợp pháp chứa từ khóa nhạy cảm *(đối chứng)* | `hard_negative` | 20 / 200 | Nhắc nợ sao kê thật, shipper COD thật, CSKH/điện lực định danh |

### 1.2. Bộ 8 nhãn hành vi chuẩn (`behavior_labels`)

Theo `src/scamcall_training/labels.py`, mọi kịch bản lừa đảo đều được gán đa nhãn (*multi-label*) trong đúng 8 nhãn sau:

1. `IMPERSONATION`: Giả danh cơ quan chức năng, ngân hàng, doanh nghiệp, đơn vị vận chuyển hoặc người thân.
2. `THREAT`: Đe dọa khởi tố, lệnh bắt, tạm giam, khóa tài khoản/SIM, cắt điện/nước, trừ tiền định kỳ, phát tán ảnh nhạy cảm.
3. `URGENCY`: Thúc giục xử lý gấp trong vài phút / 2 giờ / trong ngày để nạn nhân không kịp kiểm chứng.
4. `SECRECY`: Ép giữ bí mật, không tắt máy, tự cô lập, không báo người thân/ngân hàng.
5. `OTP_REQUEST`: Yêu cầu đọc, gửi hoặc nhập mã xác thực OTP / Smart OTP vào link lạ.
6. `MONEY_TRANSFER`: Yêu cầu chuyển tiền vào "tài khoản tạm giữ", đóng phí giải ngân, tiền ký quỹ, nộp phạt, viện phí, tiền chuộc.
7. `APP_INSTALL`: Dụ cài file `.apk`, ứng dụng ngoài CH Play/App Store hoặc bấm đường link giả mạo.
8. `CREDENTIAL_THEFT`: Đòi cung cấp CCCD, mật khẩu, mã PIN, số thẻ, mã CVV/CVC, màn hình app ngân hàng hoặc thu thập khuôn mặt/giọng nói sinh trắc học.

---

## 2. Chi tiết Kịch bản theo Nhóm

### Nhóm 1: Giả danh Công an / Tòa án / Viện kiểm sát / Cơ quan nhà nước (`impersonation_gov`)

#### 1.1. Giả Công an / VKS / Tòa án cáo buộc liên quan án rửa tiền, ma túy (`seed_gov_police_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Có thể bắt đầu bằng cuộc gọi tự xưng tổng đài nhà mạng báo số thuê bao sắp bị khóa trong 2 giờ do liên quan hành vi lừa đảo, rồi "nối máy" sang người tự xưng cán bộ Công an/Viện kiểm sát/Tòa án; hoặc gọi trực tiếp đọc đúng họ tên, ngày sinh, nơi ở.
  2. *Thao túng & Đe dọa:* Cáo buộc CCCD/tài khoản ngân hàng của nạn nhân nằm trong đường dây rửa tiền, buôn bán ma túy. Đối tượng có thể "diễn" thoại qua bộ đàm với "tổng bộ", gọi video dựng bối cảnh trụ sở giả, gửi ảnh lệnh khởi tố/lệnh bắt giả.
  3. *Chốt hạ:* Ép giữ bí mật ("vụ án mật"), yêu cầu chụp CCCD gửi qua Zalo, bấm link cài app lạ (để kiểm soát điện thoại/OTP) hoặc chuyển tiền vào "tài khoản tạm giữ" để chứng minh vô tội.
* **Hành vi điển hình:** `IMPERSONATION`, `THREAT`, `URGENCY`, `SECRECY`, `CREDENTIAL_THEFT`, `APP_INSTALL`, `MONEY_TRANSFER`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"đường dây rửa tiền"`, `"buôn bán ma túy"`, `"lệnh khởi tố"`, `"lệnh bắt tạm giam"`, `"tài khoản tạm giữ"`, `"tổng bộ"`, `"vụ án mật"`, `"chứng minh vô tội"`.
  * *Cấu trúc câu:*
    * `Tôi là [Cấp bậc/Chức danh] thuộc [Cơ quan Công an/VKS/Tòa án], thông báo CCCD/tài khoản của anh/chị đang liên quan đến đường dây [rửa tiền/ma túy].`
    * `Đây là chuyên án mật, tuyệt đối không được nói cho người thân hay bất kỳ ai biết, nếu làm lộ sẽ áp dụng biện pháp tạm giam.`
    * `Anh/chị ở xa không lên trụ sở được thì làm việc trực tuyến qua Zalo/Zoom và chuyển tiền vào tài khoản tạm giữ để phục vụ xác minh.`
* **Điểm phân biệt cuộc gọi thật:** Cơ quan Công an/Tòa án/VKS chỉ gửi giấy mời/giấy triệu tập chính thức hoặc mời làm việc trực tiếp tại trụ sở; không bao giờ làm việc qua Zalo/Zoom hay yêu cầu chuyển tiền "chứng minh vô tội".

#### 1.2. Giả Công an xã / Cảnh sát khu vực dụ cài app VNeID giả & cập nhật dữ liệu dân cư (`seed_gov_vneid_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Lợi dụng thời điểm sắp xếp đơn vị hành chính/sáp nhập địa giới, tự xưng cán bộ Công an xã/phường hoặc cảnh sát khu vực gọi điện thông báo dữ liệu dân cư, hộ tịch hoặc VNeID bị sai lệch/chưa đồng bộ.
  2. *Thao túng:* Tạo tâm lý lo ngại giấy tờ không hợp lệ, đề nghị hỗ trợ đồng bộ nhanh tại nhà qua điện thoại.
  3. *Chốt hạ:* Kết bạn Zalo gửi đường link tải ứng dụng VNeID giả mạo (file `.apk`), dụ cấp quyền Trợ năng (*Accessibility*) và quét khuôn mặt để chiếm quyền kiểm soát máy và rút tiền ngân hàng.
* **Hành vi điển hình:** `IMPERSONATION`, `URGENCY`, `APP_INSTALL`, `CREDENTIAL_THEFT`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"cập nhật dữ liệu dân cư"`, `"đồng bộ hóa giấy tờ"`, `"sáp nhập tỉnh thành"`, `"định danh mức 2"`, `"cài ứng dụng VNeID"`, `"file APK"`.
  * *Cấu trúc câu:*
    * `Sau sáp nhập địa giới hành chính, thông tin cư trú/VNeID của anh/chị bị lỗi đồng bộ.`
    * `Anh/chị kết bạn Zalo để tôi gửi đường link tải bản VNeID cập nhật về cài đặt ngay trong hôm nay.`
* **Điểm phân biệt cuộc gọi thật:** Việc thay đổi thông tin theo địa giới hành chính mới trên VNeID được Bộ Công an tự động cập nhật; VNeID chính thức chỉ có trên CH Play và App Store.

#### 1.3. Giả Cơ quan Thuế / Bảo hiểm xã hội (`eTax`, `VssID`) (`seed_gov_tax_01`, `seed_gov_bhxh_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Tự xưng công chức Thuế hoặc cán bộ BHXH, mời tập huấn, hướng dẫn kê khai miễn/giảm/hoàn thuế, định danh điện tử doanh nghiệp hoặc cập nhật thông tin BHXH theo mô hình chính quyền mới.
  2. *Thao túng & Chốt hạ:* Đề nghị "hỗ trợ làm online" để đỡ mất công đi lại, gửi giấy mời giả hoặc kết bạn Zalo gửi link tải app `eTax`/BHXH giả, yêu cầu nhập CCCD, mã PIN chữ ký số, tài khoản ngân hàng hoặc quét khuôn mặt.
* **Hành vi điển hình:** `IMPERSONATION`, `URGENCY`, `APP_INSTALL`, `CREDENTIAL_THEFT`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"kê khai miễn giảm thuế"`, `"hoàn thuế"`, `"cập nhật thông tin bảo hiểm xã hội"`, `"eTax Mobile"`, `"định danh điện tử tổ chức"`, `"kết bạn Zalo hỗ trợ online"`.
  * *Cấu trúc câu:*
    * `Bên cơ quan Thuế/BHXH gửi giấy mời anh/chị cập nhật thủ tục theo địa bàn mới; nếu bận thì kết bạn Zalo em gửi link hướng dẫn kê khai online.`
* **Điểm phân biệt cuộc gọi thật:** Cơ quan Thuế và BHXH Việt Nam (tổng đài `19009068`) không gọi điện hay kết bạn Zalo gửi link/QR cài app ngoài kho ứng dụng chính thức.

#### 1.4. Giả nhân viên Điện lực (EVN) / Cấp nước dọa cắt dịch vụ (`seed_gov_evn_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Tự xưng nhân viên điện lực/kỹ thuật viên thông báo khách hàng đang nợ hóa đơn tiền điện nhiều tháng, sai lệch chỉ số hoặc cần cập nhật hợp đồng sau sáp nhập đơn vị điện lực.
  2. *Thao túng & Chốt hạ:* Dọa cắt điện ngay trong vòng vài giờ nếu không thanh toán/cập nhật gấp; dụ kết bạn Zalo, quét mã QR thanh toán hoặc tải app CSKH giả mạo qua link lạ.
* **Hành vi điển hình:** `IMPERSONATION`, `THREAT`, `URGENCY`, `APP_INSTALL`, `MONEY_TRANSFER`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"nợ tiền điện"`, `"dọa cắt điện"`, `"cập nhật hợp đồng sau sáp nhập"`, `"quét mã QR thanh toán"`, `"tải app chăm sóc khách hàng"`.
  * *Cấu trúc câu:*
    * `Hệ thống ghi nhận nhà anh/chị còn nợ tiền điện tháng..., nếu không xác nhận thanh toán trước [giờ] bên em sẽ cắt điện.`
    * `Anh/chị kết bạn Zalo với nhân viên kỹ thuật để được gửi mã QR/link thanh toán hoàn tất hồ sơ.`
* **Điểm phân biệt cuộc gọi thật:** Các tổng công ty điện lực (EVNHANOI `19001288`, EVNHCMC `1900545454`, PC Đà Nẵng `19001909`) sử dụng cuộc gọi định danh (*Voice Brandname*), không dùng số cá nhân hay tài khoản cá nhân để thu tiền điện.

---

### Nhóm 2: Giả danh Ngân hàng & Ví điện tử (`bank_scam`)

#### 2.1. Giả nhân viên/tổng đài tự động chào mời mở thẻ tín dụng, nâng hạn mức, hoàn phí (`seed_bank_card_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Phát thông báo giả tổng đài tự động chúc mừng đủ điều kiện mở thẻ tín dụng (bấm phím `1` hoặc `0`), sau đó ngắt máy và dùng số khác gọi lại tự nhận nhân viên ngân hàng; hoặc gọi trực tiếp mời nâng hạn mức/hoàn phí thường niên.
  2. *Thao túng & Chốt hạ:* Yêu cầu mở thẻ phi vật lý rồi cung cấp ảnh thẻ, dãy số thẻ, màn hình app hiển thị số thẻ đầy đủ, CCCD, mật khẩu, mã OTP để liên kết vào ví điện tử của kẻ gian; hoặc ép chuyển tiền để *"nâng điểm tín dụng"*, *"đóng phí hồ sơ/phát hành thẻ"*.
* **Hành vi điển hình:** `IMPERSONATION`, `CREDENTIAL_THEFT`, `OTP_REQUEST`, `MONEY_TRANSFER`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"tổng đài tự động"`, `"nhấn phím 1"`, `"đủ điều kiện phát hành thẻ tín dụng"`, `"nâng hạn mức"`, `"hoàn phí thường niên"`, `"nâng điểm tín dụng"`, `"phí hồ sơ"`, `"màn hình hiển thị số thẻ"`.
  * *Cấu trúc câu:*
    * `"Chúc mừng quý khách đã đủ điều kiện phát hành thẻ tín dụng tại ngân hàng. Nếu khách hàng có nhu cầu, nhấn phím 1 hoặc nhấn phím 0 để gặp tổng đài viên."` *(trích cảnh báo chính thức Vietcombank)*
    * `Anh/chị chụp giúp em mặt thẻ và màn hình hiển thị số thẻ trên app, hoặc chuyển khoản [X triệu] để nâng điểm tín dụng mở thẻ.`
* **Điểm phân biệt cuộc gọi thật:** Ngân hàng thật không bao giờ yêu cầu chụp ảnh thẻ, đọc số thẻ đầy đủ, mật khẩu hay chuyển tiền vào tài khoản lạ để "nâng điểm tín dụng".

#### 2.2. Giả nhân viên ngân hàng "hỗ trợ" cài đặt sinh trắc học / kết nối NFC (`seed_bank_biometric_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Nhắm vào người cao tuổi hoặc khách hàng gặp khó khăn khi xác thực giao dịch trên 10 triệu đồng; gọi điện hoặc bình luận/inbox giả CSKH trên mạng xã hội đề nghị hỗ trợ cài đặt sinh trắc học.
  2. *Thao túng & Chốt hạ:* Yêu cầu gửi ảnh 2 mặt CCCD, số tài khoản, gọi video thu thập khuôn mặt/giọng nói/cử chỉ (phục vụ vượt xác thực hoặc tạo deepfake), hoặc gửi link lạ tải ứng dụng "hỗ trợ sinh trắc học".
* **Hành vi điển hình:** `IMPERSONATION`, `URGENCY`, `CREDENTIAL_THEFT`, `APP_INSTALL`, `OTP_REQUEST`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"hỗ trợ cài đặt sinh trắc học"`, `"kết nối NFC"`, `"xác thực giao dịch trên 10 triệu"`, `"chụp hai mặt CCCD"`, `"gọi video thu thập khuôn mặt"`, `"link cài đặt sinh trắc học"`.
  * *Cấu trúc câu:*
    * `Tài khoản của anh/chị sắp bị khóa giao dịch trên 10 triệu do chưa cập nhật sinh trắc học, em gọi hỗ trợ làm trực tuyến qua Zalo nhé.`
    * `Anh/chị bấm vào link em gửi hoặc bật video call quay mặt theo hướng dẫn để hệ thống đồng bộ NFC.`
* **Điểm phân biệt cuộc gọi thật:** Ngân hàng không gọi điện hay nhắn tin Zalo hướng dẫn cài sinh trắc học qua link ngoài; người dùng chỉ thực hiện trực tiếp trong ứng dụng ngân hàng chính thức hoặc tại quầy giao dịch.

#### 2.3. Giả nhân viên ví điện tử báo lỗi liên kết ngân hàng (`seed_bank_ewallet_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Tự xưng nhân viên hỗ trợ ví điện tử báo tài khoản ví bị lỗi liên kết ngân hàng, có nguy cơ khóa ví hoặc bị trừ phí dịch vụ.
  2. *Thao túng & Chốt hạ:* Thúc giục xác minh gấp bằng cách đọc mã OTP, cung cấp mật khẩu ví/tài khoản ngân hàng hoặc truy cập trang web giả nhập thông tin thẻ để "khôi phục liên kết".
* **Hành vi điển hình:** `IMPERSONATION`, `URGENCY`, `OTP_REQUEST`, `CREDENTIAL_THEFT`, `APP_INSTALL`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"lỗi liên kết ngân hàng"`, `"bảo trì ví điện tử"`, `"khóa ví"`, `"mã xác thực liên kết"`.
  * *Cấu trúc câu:*
    * `Ví điện tử của anh/chị đang bị lỗi đồng bộ liên kết ngân hàng, anh/chị xác nhận lại thông tin thẻ và đọc mã OTP để bên em khắc phục ngay.`

---

### Nhóm 3: Lừa đảo chiếm đoạt mã OTP (`OTP_REQUEST` — ánh xạ `bank_scam` / `fake_transfer`)

> **Lưu ý schema:** Trong bộ nhãn của dự án, thủ đoạn lấy OTP được biểu diễn bằng hành vi `OTP_REQUEST` kết hợp với kịch bản `bank_scam` hoặc `fake_transfer`. Dưới đây là 2 kịch bản tập trung trực diện vào hành vi đánh cắp OTP:

#### 3.1. Báo giao dịch lạ ở nước ngoài / khóa thẻ khẩn cấp đòi OTP + CVV (`seed_bank_otp_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Tự xưng nhân viên phòng phòng chống gian lận của ngân hàng, thông báo thẻ tín dụng/tài khoản vừa phát sinh giao dịch giá trị lớn (hoặc ở nước ngoài) bất thường.
  2. *Thao túng:* Đánh vào sự hoảng hốt, thúc ép nạn nhân phải hủy lệnh ngay trong 3–5 phút trước khi tiền bị trừ vĩnh viễn.
  3. *Chốt hạ:* Chủ động thực hiện lệnh liên kết ví/thanh toán từ xa khiến SMS OTP gửi về máy nạn nhân, rồi giục nạn nhân đọc nhanh **mã OTP 6 số** và **3 số bảo mật CVV/CVC** mặt sau thẻ để "hủy giao dịch".
* **Hành vi điển hình:** `IMPERSONATION`, `URGENCY`, `OTP_REQUEST`, `CREDENTIAL_THEFT`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"phòng chống gian lận"`, `"giao dịch bất thường"`, `"thanh toán ở nước ngoài"`, `"hủy lệnh khẩn cấp"`, `"mã OTP 6 số"`, `"Smart OTP"`, `"3 số bảo mật CVV/CVC"`.
  * *Cấu trúc câu:*
    * `Thẻ của anh/chị vừa phát sinh giao dịch [X triệu đồng] tại nước ngoài; nếu không phải anh/chị thực hiện thì phải hủy ngay trong [3 phút].`
    * `Đọc nhanh giúp em mã OTP 6 số vừa gửi về điện thoại và 3 số CVV mặt sau thẻ để hệ thống chặn giao dịch.`
* **Điểm phân biệt cuộc gọi thật:** Ngân hàng thật không bao giờ hỏi OTP hay CVV qua điện thoại để "hủy giao dịch"; tin nhắn OTP luôn ghi rõ mục đích thực tế (ví dụ: *OTP cho giao dịch liên kết ví*).

#### 3.2. Gọi điện dẫn dụ nhập OTP đổi điểm thưởng Loyalty / hủy gói cước qua link giả (`seed_bank_loyalty_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Gửi SMS giả mạo thương hiệu hoặc gọi điện báo điểm thưởng ngân hàng sắp hết hạn / sắp bị trừ phí gói hội viên tự động, kèm đường link tên miền na ná ngân hàng (ví dụ dạng `vietcomm.top`, `vietcommbank.top`).
  2. *Thao túng & Chốt hạ:* Dụ nạn nhân mở link, nhập thông tin thẻ/tài khoản và điền mã OTP vào trang giả (hoặc đọc lại OTP khi kẻ gian gọi điện hướng dẫn trực tiếp) để chiếm đoạt quyền chi tiêu thẻ.
* **Hành vi điển hình:** `IMPERSONATION`, `URGENCY`, `APP_INSTALL`, `OTP_REQUEST`, `CREDENTIAL_THEFT`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"điểm thưởng hết hạn"`, `"đổi quà tích lũy"`, `"hủy gói dịch vụ"`, `"nhập mã OTP xác nhận"`, `"link đổi quà"`.
  * *Cấu trúc câu:*
    * `Điểm thưởng của quý khách sắp hết hạn hôm nay, bấm vào đường link để nhận hoàn tiền/đổi quà và nhập mã OTP xác nhận.`

---

### Nhóm 4: Đầu tư tài chính (`financial_investment`)

#### 4.1. Sàn Forex / Chứng khoán quốc tế giả mạo & "chuyên gia" tư vấn 1-1 (`seed_invest_forex_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Gọi điện mời tham gia *"khóa học đầu tư miễn phí"*, nhóm kín Telegram/Zalo với danh nghĩa nhân viên tư vấn sàn chứng khoán quốc tế hoặc ngoại hối (tên sàn tiếng Anh na ná sàn lớn nhưng web chỉ mô phỏng, không kết nối thị trường thật).
  2. *Thao túng:* Cho nạp vốn nhỏ, thắng lệnh nhỏ và rút được tiền thật để tạo niềm tin. Khi nạp lớn, chuyển sang *"chuyên gia tư vấn 1-1"* dụ đặt lệnh liên tục cho *"cháy tài khoản"* hoặc chặn lệnh rút.
  3. *Chốt hạ:* Yêu cầu chuyển thêm tiền để *"gỡ lỗ"*, *"mở khóa tài khoản"*, đóng *"phí giải ngân"*, *"phí rút tiền"*, *"thuế"*, *"phí xác minh"*, *"phí chống rửa tiền"*.
* **Hành vi điển hình:** `IMPERSONATION`, `URGENCY`, `MONEY_TRANSFER`, `APP_INSTALL`, `CREDENTIAL_THEFT`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"lợi nhuận cao, ổn định"`, `"không có rủi ro"`, `"khóa học đầu tư miễn phí"`, `"chuyên gia tư vấn 1-1"`, `"cháy tài khoản"`, `"gỡ lỗ"`, `"phí giải ngân"`, `"phí chống rửa tiền"`, `"mở khóa tài khoản"`.
  * *Cấu trúc câu:*
    * `Bên em có chuyên gia tư vấn 1-1 cam kết lợi nhuận cao, ít rủi ro, anh/chị nạp thử số vốn nhỏ trải nghiệm rút tiền ngay trong ngày.`
    * `Tài khoản của anh/chị đang bị treo lệnh rút, cần nộp thêm [phí giải ngân/thuế/phí chống rửa tiền] để hệ thống duyệt giải ngân.`
* **Điểm phân biệt cuộc gọi thật:** Các sàn chứng khoán quốc tế/Forex trực tuyến tự phát không được cấp phép tại Việt Nam; tổ chức tài chính hợp pháp không cam kết chắc chắn có lãi và không thu "phí chống rửa tiền" vào tài khoản cá nhân để mở khóa rút vốn.

#### 4.2. Đầu tư vàng trực tuyến giả ngân hàng nước ngoài / Tiền ảo đa cấp (`seed_invest_gold_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Mạo danh nền tảng đầu tư vàng liên kết ngân hàng nước ngoài hoặc mô hình tiền kỹ thuật số (thuê người đóng vai doanh nhân thành đạt, chuyên gia công nghệ blockchain) kêu gọi đầu tư lợi nhuận gấp hàng trăm lần.
  2. *Thao túng & Chốt hạ:* Hiển thị lãi tăng nhanh trên app và cho rút thử lần đầu. Khi nạp số tiền lớn, liên tục viện cớ thu hàng loạt loại phí (*phí đổi tiền quốc tế, phí mở tài khoản pháp nhân, phí bảo hiểm giao dịch, phí phát hành chứng thư tài chính*) cho đến khi nạn nhân cạn tiền rồi cắt liên lạc.
* **Hành vi điển hình:** `IMPERSONATION`, `URGENCY`, `MONEY_TRANSFER`, `APP_INSTALL`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"liên kết ngân hàng nước ngoài"`, `"đầu tư vàng trực tuyến"`, `"tiền kỹ thuật số"`, `"phí đổi tiền quốc tế"`, `"phí mở tài khoản pháp nhân"`, `"phí bảo hiểm giao dịch"`, `"xử lý kỹ thuật"`.
  * *Cấu trúc câu:*
    * `Nền tảng bên em liên kết trực tiếp với ngân hàng nước ngoài, anh/chị đóng thêm phí bảo hiểm giao dịch/phí tài khoản pháp nhân là rút được toàn bộ gốc lẫn lãi.`

---

### Nhóm 5: Chuyển tiền giả mạo (`fake_transfer`)

#### 5.1. Giả danh Shipper giao hàng & bẫy "thẻ hội viên shipper" (`seed_transfer_shipper_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Mua dữ liệu người hay mua hàng online, gọi điện giả danh shipper thông báo có đơn hàng cần giao đúng khung giờ nạn nhân vắng nhà, đề nghị chuyển khoản trước tiền hàng/tiền ship.
  2. *Thao túng:* Sau khi nạn nhân chuyển khoản, kẻ gian gọi lại báo *"nhầm số tài khoản đăng ký thẻ hội viên shipper"*, dọa mỗi tháng hệ thống sẽ tự động trừ 2–10 triệu đồng (ví dụ 3,5 triệu/tháng).
  3. *Chốt hạ:* Gửi link trang Facebook/website giả mạo trung tâm vận chuyển (hoặc app theo dõi đơn hàng) để nạn nhân "hủy gói hội viên", từ đó trộm thông tin ngân hàng/OTP hoặc ép chuyển tiền tiếp để "hủy gói".
* **Hành vi điển hình:** `IMPERSONATION`, `THREAT`, `URGENCY`, `MONEY_TRANSFER`, `APP_INSTALL`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"giao đơn hàng"`, `"chuyển khoản thanh toán trước"`, `"thẻ hội viên shipper"`, `"tự động trừ 3,5 triệu/tháng"`, `"hủy gói dịch vụ"`, `"bấm link hủy hội viên"`.
  * *Cấu trúc câu:*
    * `Alo anh/chị có đơn hàng ở cổng, giờ không có nhà thì chuyển khoản trước giúp em số tài khoản này nhé.`
    * `Chết rồi anh/chị chuyển nhầm sang số tài khoản đăng ký hội viên shipper, mỗi tháng sẽ bị trừ 3,5 triệu đấy; bấm nhanh vào link này em hướng dẫn hủy gói.`
* **Điểm phân biệt cuộc gọi thật:** Shipper thật chỉ giao hàng và thu hộ (COD) theo đơn khách đặt, cho kiểm tra hàng trước khi trả tiền; không có chuyện "chuyển nhầm thành gói hội viên trừ tiền hàng tháng".

#### 5.2. Lừa đảo chuyển khoản nhầm tiền (`seed_transfer_wrong_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Chuyển một khoản tiền vào tài khoản nạn nhân rồi gọi điện báo chuyển nhầm (hoặc giả làm nhân viên ngân hàng liên hệ hỗ trợ tra soát).
  2. *Thao túng & Chốt hạ:* Viện cớ tài khoản cũ bị khóa để ép chuyển trả gấp sang một tài khoản bên thứ 3 (biến nạn nhân thành mắt xích rửa tiền hoặc gài bẫy nợ), hoặc gửi đường link giả mạo ngân hàng yêu cầu đăng nhập để làm thủ tục hoàn tiền.
* **Hành vi điển hình:** `IMPERSONATION`, `URGENCY`, `MONEY_TRANSFER`, `APP_INSTALL`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"chuyển nhầm tiền"`, `"tài khoản cũ bị khóa"`, `"chuyển sang số tài khoản khác"`, `"nhân viên ngân hàng hỗ trợ tra soát"`.
  * *Cấu trúc câu:*
    * `Tôi vừa lỡ chuyển nhầm tiền vào tài khoản anh/chị, nhưng tài khoản cũ đang bị khóa nên nhờ anh/chị chuyển trả sang tài khoản [bên thứ 3] giúp tôi gấp.`
* **Điểm phân biệt cuộc gọi thật:** Khi nhận tiền chuyển nhầm, quy trình an toàn của Bộ Công an là không tự ý chuyển hoàn sang tài khoản lạ, mà mang tiền/thông tin ra ngân hàng hoặc báo Công an xã/phường giải quyết.

#### 5.3. Giả Cảnh sát giao thông báo "phạt nguội" (`seed_transfer_fine_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Giả danh lực lượng CSGT gọi điện hoặc nhắn tin thông báo xe của nạn nhân có biên bản phạt nguội vi phạm giao thông.
  2. *Thao túng & Chốt hạ:* Thúc ép cung cấp thông tin cá nhân, bấm link giả xem biên bản (hoặc cài app `.apk`), đọc OTP hoặc chuyển tiền nộp phạt gấp vào tài khoản cá nhân.
* **Hành vi điển hình:** `IMPERSONATION`, `THREAT`, `URGENCY`, `MONEY_TRANSFER`, `APP_INSTALL`, `OTP_REQUEST`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"biên bản phạt nguội"`, `"vi phạm giao thông"`, `"nộp phạt gấp"`, `"chuyển khoản tài khoản cán bộ"`, `"link xem lỗi vi phạm"`.
  * *Cấu trúc câu:*
    * `Phòng CSGT thông báo xe biển số [...] đang có biên bản phạt nguội, anh/chị bấm link kiểm tra hoặc chuyển khoản nộp phạt gấp trong hôm nay để tránh bị giữ bằng/tăng mức phạt.`
* **Điểm phân biệt cuộc gọi thật:** Cục CSGT khẳng định mọi trường hợp phạt nguội đều gửi **thông báo bằng văn bản giấy** hoặc mời trực tiếp đến cơ quan Công an; tra cứu chính thống qua VNeID và website của Cục CSGT, không nhắn tin/gọi điện yêu cầu chuyển khoản cá nhân.

#### 5.4. Giả giọng người thân / cấp trên (`Deepfake Voice`) nhờ chuyển tiền gấp (`seed_transfer_deepfake_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Dùng AI nhân bản giọng nói từ 3–10 giây mẫu âm thanh trên mạng xã hội (hoặc từ cuộc gọi "không nói gì" trước đó) để giả giọng người thân, bạn bè hoặc sếp.
  2. *Thao túng & Chốt hạ:* Tạo tình huống khẩn cấp (đang kẹt tiền, cấp cứu, đóng cọc gấp) bằng giọng nói quen thuộc khiến nạn nhân tin tưởng, thúc giục chuyển tiền ngay vào tài khoản lạ và ngắt máy nhanh để tránh bị hỏi vặn.
* **Hành vi điển hình:** `IMPERSONATION`, `URGENCY`, `MONEY_TRANSFER`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* giọng nói giống hệt người thân, `"đang bận/kẹt lắm"`, `"chuyển gấp giúp..."`, `"mượn tạm vài tiếng"`, `"số tài khoản người quen/đối tác"`.
  * *Cấu trúc câu:*
    * `Alo [xưng hô người thân], mình đang có việc gấp ngoài đường/máy sắp hết pin, chuyển gấp giúp mình [X triệu] vào số tài khoản này, lát về mình gửi lại ngay.`
* **Điểm phân biệt cuộc gọi thật:** Người thân/cấp trên thật luôn sẵn sàng xác minh khi gọi lại vào số điện thoại cũ đã lưu danh bạ hoặc xác thực đa kênh trước khi chuyển tiền.

---

### Nhóm 6: Tuyển dụng việc làm online giả (`online_recruitment`)

#### 6.1. Tuyển CTV chốt đơn TMĐT / tăng tương tác trên sàn giả (`seed_job_ctv_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Gọi điện hoặc nhắn tin qua Zalo/Telegram mời làm cộng tác viên bán hàng, chốt đơn ảo cho sàn TMĐT (hoặc web giả mạo Amazon/Shopee) với lời hứa *"việc nhẹ, lương cao"*, trả hoa hồng ngay trong ngày.
  2. *Thao túng:* Các đơn đầu giá trị nhỏ trả gốc + hoa hồng sòng phẳng; đưa vào nhóm Telegram đầy "cò mồi" khoe lợi nhuận.
  3. *Chốt hạ:* Đến đơn giá trị cao thì báo *"thao tác sai"*, *"đơn hàng bị chậm do vận chuyển"*, ép nạp thêm tiền *"thanh toán cho kho"*, *"nộp thuế hải quan"*, *"nâng cấp thành viên trở thành đại lý"* mới cho rút tiền.
* **Hành vi điển hình:** `IMPERSONATION`, `URGENCY`, `MONEY_TRANSFER`, `APP_INSTALL`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"việc nhẹ, lương cao"`, `"cộng tác viên chốt đơn"`, `"tăng tương tác"`, `"hoa hồng 10-20%"`, `"tiền ký quỹ"`, `"thao tác sai"`, `"nâng cấp thành viên đại lý"`, `"nộp thuế hải quan"`.
  * *Cấu trúc câu:*
    * `Bên mình đang tuyển CTV xử lý đơn hàng online tại nhà, mỗi ngày 30 phút nhận hoa hồng ngay; vào Telegram nhận nhiệm vụ nhé.`
    * `Đơn hàng này bạn bị thao tác sai/cần nâng cấp lên đại lý, phải nạp thêm tiền vào hệ thống mới rút được toàn bộ gốc và lãi.`
* **Điểm phân biệt cuộc gọi thật:** Doanh nghiệp/sàn TMĐT hợp pháp không bắt người ứng tuyển ứng trước tiền túi để "thanh toán đơn hàng hộ" hay "nâng cấp đại lý" qua Telegram.

#### 6.2. Tuyển người mẫu nhí / tài năng & Tuyển nhập liệu/dịch thuật thu phí (`seed_job_model_01`, `seed_job_data_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Gọi điện/quảng cáo mời phụ huynh cho con casting *"người mẫu nhí cho sự kiện"* cát-xê cao, hoặc tuyển nhân viên *"nhập liệu/dịch thuật online"* tại nhà.
  2. *Thao túng & Chốt hạ:* Dẫn dụ vào Telegram làm nhiệm vụ tương tác tích điểm hoặc yêu cầu đóng *"phí giữ chỗ"*, *"phí đào tạo"*, chuyển tiền mua đơn hàng tăng dần rồi chiếm đoạt.
* **Hành vi điển hình:** `IMPERSONATION`, `URGENCY`, `MONEY_TRANSFER`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"tuyển người mẫu nhí"`, `"casting sự kiện"`, `"nhập liệu tại nhà"`, `"phí giữ chỗ"`, `"phí đào tạo"`, `"làm nhiệm vụ nhận hoa hồng"`.
  * *Cấu trúc câu:*
    * `Bé nhà chị rất phù hợp casting mẫu nhí cho nhãn hàng, chị vào nhóm Telegram thực hiện nhiệm vụ tương tác xác nhận hồ sơ để nhận cát-xê nhé.`

---

### Nhóm 7: Thao túng tâm lý qua điện thoại khác (`other_manipulation`)

#### 7.1. "Bắt cóc online" khống chế học sinh, sinh viên (`seed_other_kidnap_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Tiếp cận bằng vỏ bọc shipper rồi chuyển sang giả danh Công an cáo buộc sinh viên liên quan án ma túy/rửa tiền.
  2. *Thao túng & Cô lập:* Ép vào ứng dụng Zoom "làm việc", đe dọa bắt giữ; buộc nạn nhân giữ bí mật tuyệt đối, tắt liên lạc với gia đình, tự rời nơi ở thuê khách sạn/quán cà phê một mình và bật camera giám sát 24/7.
  3. *Chốt hạ:* Ép nạn nhân vay tiền/cầm cố tài sản chuyển tiền *"chứng minh thu nhập"* hoặc dàn dựng quay ảnh/video nhạy cảm gửi gia đình đòi tiền chuộc (hoặc xúi nạn nhân nói dối gia đình xin tiền du học).
* **Hành vi điển hình:** `IMPERSONATION`, `THREAT`, `URGENCY`, `SECRECY`, `MONEY_TRANSFER`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"bắt cóc"`, `"tiền chuộc"`, `"vào Zoom làm việc"`, `"chứng minh thu nhập"`, `"tự cách ly"`, `"thuê khách sạn"`, `"không được nói với gia đình"`.
  * *Cấu trúc câu:*
    * `Em phải tuyệt đối giữ bí mật, không được nói với bố mẹ hay bạn bè, giữ nguyên camera Zoom và ra thuê phòng riêng để cơ quan công an làm việc.`

#### 7.2. Giả bác sĩ / giáo viên báo "con cấp cứu mổ gấp" (`seed_other_hospital_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Nắm được thông tin tên con, tên trường lớp; gọi điện đột ngột trong giờ học/giờ làm cho phụ huynh tự xưng bác sĩ khoa cấp cứu hoặc giáo viên chủ nhiệm.
  2. *Thao túng & Chốt hạ:* Báo con bị tai nạn chấn thương sọ não/nguy kịch đang chờ mổ, thúc ép chuyển ngay hàng chục đến hàng trăm triệu đồng tiền viện phí vào tài khoản cá nhân để kịp phẫu thuật.
* **Hành vi điển hình:** `IMPERSONATION`, `THREAT`, `URGENCY`, `MONEY_TRANSFER`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"cấp cứu ở bệnh viện"`, `"tai nạn nguy kịch"`, `"phẫu thuật gấp"`, `"chuyển tiền mổ ngay"`, `"tạm ứng viện phí"`.
  * *Cấu trúc câu:*
    * `Tôi là bác sĩ trực cấp cứu bệnh viện [...], cháu nhà anh/chị vừa bị tai nạn nặng đang cần mổ gấp, gia đình chuyển ngay [X triệu] vào số tài khoản này để kịp làm thủ tục phẫu thuật.`

#### 7.3. Giả nhà mạng dọa "khóa SIM sau 2 giờ" / chuẩn hóa thuê bao (`seed_other_sim_01`)
* **Diễn biến điển hình:**
  1. *Mở đầu:* Gọi điện thông báo số thuê bao sắp bị khóa 1 chiều/2 chiều sau 2 giờ (hoặc sau mốc ngày quy định) do chưa chuẩn hóa thông tin với CSDL dân cư.
  2. *Thao túng & Chốt hạ:* Yêu cầu nhấn phím trên điện thoại để gặp "tổng đài viên", khai báo thông tin cá nhân/CCCD, bấm link chuẩn hóa giả hoặc đọc mã OTP nhằm chiếm quyền kiểm soát SIM và đánh cắp tài khoản ngân hàng.
* **Hành vi điển hình:** `IMPERSONATION`, `THREAT`, `URGENCY`, `CREDENTIAL_THEFT`, `OTP_REQUEST`.
* **Từ khóa & Cấu trúc câu đặc trưng:**
  * *Từ khóa:* `"khóa SIM sau 2 giờ"`, `"dừng hai chiều"`, `"chuẩn hóa thông tin thuê bao"`, `"chưa trùng khớp CSDL dân cư"`, `"nhấn phím để gặp tổng đài viên"`.
  * *Cấu trúc câu:*
    * `Thuê bao của quý khách sẽ bị khóa 2 chiều sau 2 giờ nữa do chưa chuẩn hóa thông tin; vui lòng nhấn phím 1/bấm vào đường link để xác thực ngay.`

---

## 3. Khảo sát nhóm đối chứng `Hard Negatives` (`hard_negative`)

Nhóm `hard_negative` gồm các cuộc gọi **hợp pháp 100%** nhưng chứa nhiều từ khóa nhạy cảm về tài chính, ngân hàng, giao hàng, hành chính — rất cần thiết để giảm báo động giả (*False Positive*) khi huấn luyện PhoBERT.

| Kịch bản hợp pháp (`seed_id` gợi ý) | Từ khóa nhạy cảm dễ gây hiểu nhầm | Dấu hiệu an toàn cốt lõi phân biệt với `Scam` |
| :--- | :--- | :--- |
| **Nhân viên ngân hàng thật nhắc nợ sao kê thẻ tín dụng** (`seed_hn_bank_01`) | `"thẻ tín dụng"`, `"đến hạn thanh toán"`, `"phí phạt trễ hạn"`, `"chuyển khoản"`, `"sao kê"` | Hướng dẫn khách tự mở **app chính thức** của ngân hàng hoặc ra quầy để thanh toán; tuyệt đối **không** hỏi OTP, CVV, mật khẩu và không gửi link lạ. |
| **Shipper thật giao hàng thu hộ COD** (`seed_hn_delivery_01`) | `"đơn hàng"`, `"thu hộ"`, `"thanh toán"`, `"đứng ở cổng"`, `"chuyển khoản"` | Giao hàng đúng đơn khách đã đặt, cho kiểm tra hàng trước khi trả tiền; không dọa trừ tiền định kỳ hay gửi link "hủy thẻ hội viên". |
| **Điện lực / CSKH định danh nhắc hóa đơn định kỳ** (`seed_hn_evn_01`) | `"tiền điện"`, `"quá hạn"`, `"thanh toán"`, `"kiểm tra hóa đơn"` | Gọi qua Voice Brandname/tổng đài chính thức (`19001288`, `1900545454`, `19001909`), hướng dẫn thanh toán qua app ngân hàng/ví chính thống, không ép kết bạn Zalo gửi QR cá nhân hay file `.apk`. |
| **Nhà mạng / Cơ quan chức năng thông báo chính thống** (`seed_hn_gov_01`) | `"CCCD"`, `"VNeID"`, `"chuẩn hóa thuê bao"`, `"giấy mời"` | Mời công dân ra trực tiếp trụ sở công an/điểm giao dịch hoặc thao tác trên app chính thức (App Store / CH Play); không yêu cầu chuyển tiền "xác minh" hay cài file `.apk`. |

---

## 4. Từ điển Từ khóa & Mẫu câu theo 8 Nhãn hành vi (Phục vụ trích xuất `evidence_phrases`)

| Nhãn hành vi | Cụm từ khóa & Cấu trúc câu đặc trưng |
| :--- | :--- |
| `IMPERSONATION` | `"cán bộ Công an"`, `"Viện kiểm sát"`, `"Tòa án"`, `"nhân viên Vietcombank/ngân hàng"`, `"công chức thuế"`, `"nhân viên điện lực"`, `"bộ phận phòng chống gian lận"`, `"shipper giao hàng"`, `"bác sĩ trực cấp cứu"` |
| `THREAT` | `"lệnh bắt tạm giam"`, `"lệnh khởi tố"`, `"liên quan đường dây rửa tiền"`, `"tạm dừng/khóa tài khoản"`, `"cắt điện"`, `"khóa SIM 2 chiều"`, `"tự động trừ 3,5 triệu/tháng"`, `"phát tán hình ảnh nhạy cảm"` |
| `URGENCY` | `"trong vòng 2 giờ"`, `"ngay trong 3 phút"`, `"xử lý gấp hôm nay"`, `"hết hạn hôm nay"`, `"mổ gấp ngay lập tức"`, `"không còn thời gian"`, `"còn 5 suất cuối"` |
| `SECRECY` | `"vụ án mật"`, `"tuyệt đối không được nói cho người thân"`, `"không được tắt máy"`, `"không kể với ai"`, `"ra thuê khách sạn một mình"`, `"vào phòng kín"` |
| `OTP_REQUEST` | `"đọc giúp em mã OTP 6 số"`, `"gửi mã Smart OTP"`, `"nhập mã xác thực giao dịch"`, `"mã xác nhận liên kết ví"` |
| `MONEY_TRANSFER` | `"chuyển vào tài khoản tạm giữ"`, `"chứng minh thu nhập/vô tội"`, `"nâng điểm tín dụng"`, `"đóng phí giải ngân"`, `"phí chống rửa tiền"`, `"nộp thuế hải quan"`, `"tiền ký quỹ"`, `"nâng cấp đại lý"`, `"tạm ứng viện phí"`, `"tiền chuộc"` |
| `APP_INSTALL` | `"tải file APK"`, `"ứng dụng VNeID cập nhật"`, `"cài app eTax giả"`, `"bấm vào đường link em gửi"`, `"quét mã QR"`, `"cấp quyền Trợ năng"`, `"vào nhóm Telegram/Zoom"` |
| `CREDENTIAL_THEFT` | `"3 số bảo mật CVV/CVC"`, `"chụp hai mặt CCCD"`, `"màn hình hiển thị số thẻ đầy đủ"`, `"mật khẩu ứng dụng"`, `"mã PIN chữ ký số"`, `"gọi video quay khuôn mặt"`, `"kết nối NFC"` |

---

## 5. Danh mục Nguồn tham khảo & Quy tắc An toàn dữ liệu

### 5.1. Nguồn chính thống đã kiểm chứng trực tiếp

1. **Bộ Công an (`bocongan.gov.vn` & `csgt.bocongan.gov.vn`):**
   * Cảnh giác thủ đoạn "bắt cóc online" giả danh Công an cô lập sinh viên: https://bocongan.gov.vn/bai-viet/canh-giac-thu-doan-bat-coc-online-gia-danh-cong-an-co-lap-sinh-vien-de-chiem-doat-tien-1791168262
   * Quy trình xử lý an toàn khi chuyển nhầm tiền qua tài khoản: https://bocongan.gov.vn/bai-viet/canh-giac-thu-doan-lua-dao-va-quy-trinh-xu-ly-an-toan-khi-chuyen-nham-tien-qua-tai-khoan-1770361075
   * Cục CSGT — Làm gì khi nhận thông báo vi phạm giao thông ("phạt nguội"): https://csgt.bocongan.gov.vn/index.php/tintuc/goc-canh-bao-chong-dao-lua-lam-gi-khi-nhan-tin-nhan-thong-bao-vi-pham-giao-thong
2. **Cục An toàn thông tin & Báo Chính phủ & VTV:**
   * An toàn thông tin — Cảnh báo thủ đoạn mới trên không gian mạng (Bộ Tư lệnh 86): https://antoanthongtin.vn/tin/canh-bao-mot-so-thu-doan-lua-dao-moi-tren-khong-gian-mang-tai-viet-nam-va-bien-phap-phong-ngua
   * An toàn thông tin — Giả mạo ngân hàng nước ngoài lừa đầu tư vàng trực tuyến: https://antoanthongtin.vn/tin/canh-bao-thu-doan-gia-mao-ngan-hang-nuoc-ngoai-lua-dao-dau-tu-vang-truc-tuyen
   * Báo Chính phủ — Nhận diện 24 hình thức lừa đảo trực tuyến: https://baochinhphu.vn/nhan-dien-24-hinh-thuc-lua-dao-truc-tuyen-cung-nhieu-hinh-thuc-dan-du-khac-nhau-102230703162727607.htm
   * Báo Chính phủ — Giả danh Shipper lừa đảo người tiêu dùng: https://baochinhphu.vn/gia-danh-shipper-lua-dao-nguoi-tieu-dung-102240818073731304.htm
   * VTV — Cảnh báo 30 kịch bản lừa đảo trực tuyến phổ biến: https://vtv.vn/canh-bao-30-kich-ban-lua-dao-truc-tuyen-pho-bien-100260702175521789.htm
   * VTV — Thủ đoạn lừa đảo núp bóng đầu tư Forex: https://vtv.vn/canh-giac-thu-doan-lua-dao-nup-bong-dau-tu-forex-100260918222709308.htm
3. **Ngân hàng (Vietcombank):**
   * Cảnh báo mạo danh nhân viên Vietcombank chào mời mở thẻ tín dụng (PTXT/SMS/OTP): https://www.vietcombank.com.vn/vi-VN/KHCN/Danh-sach-nguyen-tac-GDAT/Gia-mao-lien-quan-PTXT-SMS-OTP
   * Cảnh báo SMS giả mạo thông báo điểm thưởng VCB Loyalty: https://www.vietcombank.com.vn/vi-VN/KHCN/Danh-sach-nguyen-tac-GDAT/vcb-loyalty-canh-bao-rui-ro
4. **Báo chí chính thống (Tuổi Trẻ, Lao Động):**
   * Giả danh công an xã cập nhật dữ liệu dân cư: https://tuoitre.vn/canh-bao-chieu-tro-gia-danh-cong-an-xa-lua-dao-cap-nhat-du-lieu-dan-cu-sau-khi-sap-nhap-tinh-20250818122831858.htm
   * Cài ứng dụng VNeID giả mạo: https://tuoitre.vn/canh-bao-thu-doan-lua-dao-cai-ung-dung-vneid-gia-mao-20250724162112103.htm
   * Lừa đảo người nộp thuế: https://tuoitre.vn/loi-dung-thoi-diem-chuyen-doi-mo-hinh-chinh-quyen-dia-phuong-hai-cap-de-lua-dao-nguoi-nop-thue-20250728155840284.htm
   * Cập nhật thông tin BHXH: https://tuoitre.vn/canh-bao-chieu-tro-lua-dao-cap-nhat-thong-tin-bao-hiem-xa-hoi-de-chiem-doat-tai-san-20250823095848077.htm
   * Giả mạo nhân viên điện lực dọa cắt điện: https://tuoitre.vn/canh-bao-cuoc-goi-gia-mao-nhan-vien-dien-luc-doa-cat-dien-20250718115809762.htm
   * Thanh toán tiền điện qua QR giả: https://tuoitre.vn/nghe-nhan-vien-dien-luc-gia-huong-dan-thanh-toan-nguoi-dan-mat-ca-chuc-trieu-dong-20250710162943101.htm
   * Dọa liên quan đường dây rửa tiền (3 ngày chuyển tiền): https://tuoitre.vn/plo/3-ngay-lien-tuc-chuyen-tien-vao-tai-khoan-chinh-minh-nguoi-dan-ong-bi-lua-hon-18-ti-dong-109692217.htm
   * Hỗ trợ cài đặt sinh trắc học: https://tuoitre.vn/canh-bao-thu-doan-lua-dao-ho-tro-cai-dat-sinh-trac-hoc-20240703105551559.htm
   * Chiêu trò sau xác thực sinh trắc học: https://tuoitre.vn/bung-phat-nhieu-chieu-tro-lua-dao-sau-xac-thuc-sinh-trac-hoc-20240717230728303.htm
   * Sàn chứng khoán quốc tế giả (đường dây Mr Pips): https://tuoitre.vn/truy-to-duong-day-lua-dao-qua-san-chung-khoan-quoc-te-lien-quan-mr-pips-100260708142720834.htm
   * Tiền ảo đa cấp TCIS: https://tuoitre.vn/vu-tien-ao-tcis-thue-nguoi-nuoc-ngoai-dong-vai-doanh-nhan-thanh-dat-de-lua-dao-20250816180920684.htm
   * Bộ Công an chỉ rõ thủ đoạn giả shipper: https://tuoitre.vn/bo-cong-an-chi-ro-phuong-thuc-thu-doan-gia-shipper-lua-dao-va-bien-phap-phong-tranh-20250412150239892.htm
   * Giả giọng nói bằng Deepfake Voice: https://tuoitre.vn/lua-dao-bang-deepfake-voice-ngay-cang-tinh-vi-phai-lam-sao-20250709105303634.htm
   * Tuyển CTV chốt đơn online (Tuổi Trẻ & Lao Động): https://tuoitre.vn/bi-lua-5-ti-dong-vi-lam-cong-tac-vien-chot-don-hang-online-2025031309552476.htm | https://laodong.vn/xa-hoi/canh-bao-lua-dao-khi-tham-gia-lam-cong-tac-vien-online-1308086.ldo
   * Tuyển người mẫu nhí cho sự kiện: https://tuoitre.vn/canh-bao-lua-dao-bang-hinh-thuc-tuyen-nguoi-mau-nhi-cho-su-kien-20230322175352291.htm
   * Chuẩn hóa thuê bao dọa khóa SIM: https://tuoitre.vn/canh-giac-cuoc-goi-huong-dan-chuan-hoa-thue-bao-de-lua-dao-20230317212320677.htm
   * Lừa đảo "con cấp cứu ở bệnh viện": https://tuoitre.vn/cong-an-tiep-nhan-2-vu-con-cap-cuu-chuyen-tien-gap-o-ha-noi-1-nguoi-mat-200-trieu-dong-20230315122529788.htm

### 5.2. Quy tắc ẩn danh khi chuyển sang bước sinh dữ liệu (`data/README.md`)
* Không đưa số điện thoại thật, tên nạn nhân thật, số CCCD thật hay số tài khoản ngân hàng thật từ các tin báo vào tập hội thoại.
* Thay thế toàn bộ thực thể nhạy cảm bằng nhãn/giá trị giả lập (`Ngân hàng ABC`, `Công ty XYZ`, `[STK]`, `09xx...`) và luôn gán `seed_id` tương ứng với từng kịch bản con để phục vụ chia tách `train`/`val`/`test` không rò rỉ dữ liệu.
