package com.example.aiscamcalldetector.domain.ml

enum class ScamBehavior(
    val labelName: String,
    val description: String,
    val keywords: List<String>,
    val weight: Float
) {
    IMPERSONATION(
        labelName = "Giả danh cơ quan",
        description = "Giả danh công an, tòa án, ngân hàng, VNeID",
        keywords = listOf("công an", "tòa án", "viện kiểm sát", "bộ thông tin", "vneid", "ngân hàng", "tổng đài", "cán bộ", "công an phường", "điều tra viên"),
        weight = 0.25f
    ),
    THREAT(
        labelName = "Đe dọa pháp lý",
        description = "Đe dọa bắt giữ, khóa tài khoản, phạt nguội",
        keywords = listOf("lệnh bắt", "tạm giam", "khóa tài khoản", "truy tố", "khởi tố", "phạt nguội", "niêm phong", "bắt giữ", "xử lý hình sự"),
        weight = 0.30f
    ),
    URGENCY(
        labelName = "Hối thúc gấp",
        description = "Yêu cầu xử lý gấp trong vòng 2 giờ",
        keywords = listOf("gấp", "ngay lập tức", "trong 2 giờ", "hạn cuối", "khẩn cấp", "ngay hôm nay", "trong ngày", "kịp thời"),
        weight = 0.15f
    ),
    SECRECY(
        labelName = "Ép giữ bí mật",
        description = "Yêu cầu không được tiết lộ cho ai",
        keywords = listOf("giữ bí mật", "không được nói cho ai", "tuyệt đối bí mật", "không kể", "bí mật quốc gia", "chỉ một mình"),
        weight = 0.20f
    ),
    OTP_REQUEST(
        labelName = "Yêu cầu mã OTP",
        description = "Yêu cầu cung cấp mã OTP/xác thực",
        keywords = listOf("mã otp", "mã xác thực", "mã 6 số", "đọc mã", "gửi mã", "nhập mã"),
        weight = 0.35f
    ),
    MONEY_TRANSFER(
        labelName = "Ép chuyển tiền",
        description = "Yêu cầu chuyển tiền vào tài khoản tạm giữ/phạt",
        keywords = listOf("chuyển tiền", "nộp phạt", "tài khoản tạm giữ", "tài khoản an toàn", "chuyển khoản", "bảo đảm", "đặt cọc", "lệ phí"),
        weight = 0.30f
    ),
    APP_INSTALL(
        labelName = "Cài app/link lạ",
        description = "Hướng dẫn tải file APK hoặc link lạ",
        keywords = listOf("cài app", "tải app", "tải file", "file apk", "link lạ", "cài đặt ứng dụng", "dịch vụ công", "truy cập đường link"),
        weight = 0.35f
    ),
    CREDENTIAL_THEFT(
        labelName = "Đánh cắp thông tin",
        description = "Yêu cầu cung cấp CCCD, mật khẩu, số thẻ",
        keywords = listOf("mật khẩu", "số thẻ", "cccd", "số căn cước", "mã pin", "tài khoản đăng nhập", "thông tin cá nhân", "số tài khoản"),
        weight = 0.30f
    )
}
