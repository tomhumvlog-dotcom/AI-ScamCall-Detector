# Đánh giá Chuyên sâu Kết quả Kiểm toán Dữ liệu (Data Audit Critique)

## 1. Nhận xét Tổng quan về Chất lượng Dữ liệu

Kết quả từ notebook kiểm toán cho thấy một bức tranh **hai mặt rất rõ rệt** về tập dữ liệu 1,200 mẫu (`translated_1200.jsonl`):

* **Về mặt ý tưởng thiết kế (Dataset Design):** Cấu trúc tập dữ liệu đạt chuẩn nghiên cứu bài bản. Tỷ lệ `Non-scam : Scam` là `2 : 1` (800 : 400) mô phỏng sát thực tế hơn so với các bộ dữ liệu cân bằng 50-50 giả tạo. Đặc biệt, việc chủ đích đưa vào **400 mẫu `Hard Negatives`** (chiếm 50% lớp `Non-scam`) là một điểm cộng lớn về mặt phương pháp luận, giúp bộ dữ liệu có độ khó thực chất thay vì chỉ phân loại dựa trên từ khóa bề mặt.
* **Về mặt chất lượng hiện trạng (Raw Data Hygiene):** Dữ liệu hiện tại **chưa sẵn sàng để huấn luyện mô hình ngay**. Nếu đưa thẳng tập dữ liệu này vào chạy Baseline, mọi kết quả thu được (dù F1 có đạt 0.98 hay 0.99) đều **không có giá trị khoa học** do tồn tại nhiều lỗ hổng nghiêm trọng về rò rỉ đặc trưng nguồn (Source Leakage) và trùng lặp chéo tập.

---

## 2. Đánh giá Chi tiết Từng Khía cạnh Kết quả

### 2.1. Phân phối Nguồn & Nhãn: Nguy cơ "Học Vẹt Định Dạng" Cực Cao
* **Hiện trạng từ kết quả:** Toàn bộ 644 mẫu từ `DailyDialog` đều là `Non-scam` (100%), trong khi `BothBosu` (81.5%) và `TeleAntiFraud` (69.6%) gánh toàn bộ 400 mẫu `Scam`. Kéo theo đó, hệ thống nhãn người nói (`speaker`) bị phân mảnh thành 3 định dạng gắn chết với từng nguồn (`Speaker 1/2`, `Innocent/Suspect`, `người gọi/người nghe`).
* **Nhận xét phê bình:** Đây là **điểm yếu chí mạng nhất** của tập dữ liệu hiện tại. Nếu giữ nguyên trường `speaker`, một mô hình máy học đơn giản chỉ cần học quy tắc: *"Nếu thấy từ 'Suspect' hoặc 'người gọi' $\rightarrow$ đoán Scam; nếu thấy 'Speaker 1' $\rightarrow$ đoán Non-scam"* là đã đạt độ chính xác gần như tuyệt đối mà không cần hiểu nội dung cuộc gọi. Kết quả này phản ánh lỗi thiết kế pipeline gộp dữ liệu hơn là năng lực của thuật toán.

### 2.2. Chất lượng Dịch thuật & Bản địa hóa: Đạt mức Khá nhưng Còn "Sạn" Ngữ cảnh
* **Hiện trạng từ kết quả:** Không có mẫu nào bị bỏ sót dịch (`missing = 0`), độ dài văn bản sau dịch giữ được tỷ lệ tương xứng với bản gốc. Tuy nhiên, quá trình kiểm tra sâu phát hiện nhiều lỗi dịch máy máy móc từ tiếng Trung sang tiếng Việt (ví dụ: *"lãi suất 2cm5"*, *"mã tín hiệu nhỏ"* thay cho WeChat, tên riêng *"Little Lee"* giữ nguyên tiếng Anh).
* **Nhận xét phê bình:**
  * **Mặt tích cực:** Văn phong dịch máy đôi khi lại vô tình mô phỏng khá tốt sự lúng túng, thiếu tự nhiên của các kịch bản lừa đảo xuyên biên giới ngoài đời thực (nơi kẻ lừa đảo dùng phần mềm dịch hoặc đọc kịch bản dịch sẵn).
  * **Mặt hạn chế:** Các lỗi sai thuật ngữ chuyên ngành tài chính/công nghệ (như biến WeChat thành *"mã tín hiệu nhỏ"*) làm mất đi tín hiệu nhận diện quan trọng của các vụ lừa đảo dẫn dụ chuyển nền tảng liên lạc. Đồng thời, sự khác biệt rõ rệt giữa văn phong dịch từ tiếng Anh (`DailyDialog` - mượt mà, đời thường) và dịch từ tiếng Trung (`TeleAntiFraud` - cứng, mang cấu trúc ngữ pháp Hán-Việt) tạo ra một dạng nhiễu phân phối (Domain Shift) giữa hai lớp nhãn.

### 2.3. Tính Toàn vẹn Dữ liệu & Rò rỉ Chéo (Leakage & Duplication)
* **Hiện trạng từ kết quả:** Phát hiện 1 cặp trùng lặp tuyệt đối giữa tập `train` (`dailydialog_1150`) và tập `test` (`dailydialog_12872`), cùng 108 mẫu `BothBosu` bị ghi sai số lượt thoại (`num_turns = 1` trong khi thực tế là 7–20 lượt).
* **Nhận xét phê bình:**
  * Việc phân chia tập `train/val/test` đã kiểm soát tốt ở cấp độ `scenario_type` và `group_id` (tỷ lệ nhãn 66.7% / 33.3% đồng đều tuyệt đối ở cả 3 tập). Tuy nhiên, việc lọt 1 mẫu trùng lặp sang tập `test` (chiếm ~0.75% tập test) cho thấy bước khử trùng lặp (deduplication) chưa được chạy trước khi chia tập.
  * Lỗi sai lệch `num_turns` ở nguồn `BothBosu` cho thấy dữ liệu đầu vào ban đầu bị đóng gói dạng chuỗi gộp (single block) trước khi tách lượt, dẫn đến metadata gốc không còn khớp với dữ liệu đã qua xử lý. Nếu sử dụng `num_turns` làm đặc trưng đầu vào cho mô hình Metadata Baseline, đặc trưng này sẽ bị sai lệch hoàn toàn trên 100% dữ liệu của nguồn `BothBosu`.

### 2.4. Mức độ Ẩn danh hóa (PII Redaction): Chưa Đồng nhất
* **Hiện trạng từ kết quả:** Dữ liệu đã được xử lý che thông tin nhạy cảm bằng các token như `[CARD_1]`, `[SSN_1]`, nhưng vẫn để lọt 40 chuỗi số điện thoại thô và 1 đường dẫn URL trong nguồn `TeleAntiFraud`.
* **Nhận xét phê bình:** Sự thiếu nhất quán này tạo ra sự bất cân xứng về biểu diễn đặc trưng. Một số mẫu lừa đảo có token `[CARD_1]` rõ ràng, trong khi các mẫu khác lại chứa các dãy số điện thoại ngẫu nhiên khiến bộ tách từ (tokenizer) băm nhỏ thành nhiều token vô nghĩa, làm giảm khả năng khái quát hóa của mô hình trên các thực thể nhạy cảm.

---

## 3. Đánh giá Chất lượng Code & Quy trình Thực hiện trong Notebook

* **Điểm đáng khen:** Tư duy kiểm toán rất sắc bén và có chiều sâu. Thay vì chỉ gọi `.info()` hay `.describe()` qua loa, tác giả đã chủ động viết các hàm kiểm tra chéo (cross-tabulation), truy vết tận gốc các ca bất thường (in chi tiết từng lượt thoại của ca lệch `num_turns`, đối chiếu bản gốc và bản dịch của ca trùng lặp) và có ý thức bảo mật khi dùng hàm `mask_numbers()` che số điện thoại lúc in log.
* **Điểm trừ kỹ thuật:** Quy trình tổ chức notebook còn mang tính thử nghiệm rời rạc (ad-hoc). Việc lặp lại nguyên một cell chuẩn hóa dữ liệu (`execution_count: 6`), khai báo lại thư viện nhiều lần và dừng lại ở mức "phát hiện lỗi để in ra màn hình" thay vì đóng gói thành các hàm xử lý triệt để khiến notebook mới chỉ dừng ở vai trò **báo cáo chẩn đoán** chứ chưa hoàn thiện vai trò **tiền xử lý dữ liệu (Data Preprocessing Pipeline)**.

---

## 4. Kết luận Chung

Kết quả kiểm toán này **rất có giá trị**, không phải vì dữ liệu đã hoàn hảo, mà vì nó **đã vạch trần chính xác những cạm bẫy ngầm** có thể làm sai lệch toàn bộ quá trình nghiên cứu phía sau. Dữ liệu hiện tại được đánh giá ở mức **Khá về mặt cấu trúc bài toán**, nhưng **Chưa đạt chuẩn về mặt độ sạch kỹ thuật** để đưa trực tiếp vào huấn luyện.