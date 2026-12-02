package com.example.aiscamcalldetector.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aiscamcalldetector.data.local.AppDatabase
import com.example.aiscamcalldetector.data.local.CallHistoryEntity
import com.example.aiscamcalldetector.data.local.ScamBlacklistEntity
import com.example.aiscamcalldetector.domain.ml.RiskLabel
import com.example.aiscamcalldetector.domain.ml.ScamAnalysisResult
import com.example.aiscamcalldetector.domain.ml.ScamRiskEngineImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val blacklistDao = db.blacklistDao()
    private val callHistoryDao = db.callHistoryDao()

    private val riskEngine = ScamRiskEngineImpl()

    val allHistory: StateFlow<List<CallHistoryEntity>> = callHistoryDao.getAllHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBlacklist: StateFlow<List<ScamBlacklistEntity>> = blacklistDao.getAllBlacklist()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalScannedCalls: StateFlow<Int> = callHistoryDao.getCallCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalScamDetected: StateFlow<Int> = callHistoryDao.getScamCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _testInputText = MutableStateFlow("")
    val testInputText: StateFlow<String> = _testInputText.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _analysisResult = MutableStateFlow<ScamAnalysisResult?>(null)
    val analysisResult: StateFlow<ScamAnalysisResult?> = _analysisResult.asStateFlow()

    private val _isScreeningRoleGranted = MutableStateFlow(false)
    val isScreeningRoleGranted: StateFlow<Boolean> = _isScreeningRoleGranted.asStateFlow()

    private val _isAudioPermissionGranted = MutableStateFlow(false)
    val isAudioPermissionGranted: StateFlow<Boolean> = _isAudioPermissionGranted.asStateFlow()

    fun updateScreeningRoleStatus(granted: Boolean) {
        _isScreeningRoleGranted.value = granted
    }

    fun updateAudioPermissionStatus(granted: Boolean) {
        _isAudioPermissionGranted.value = granted
    }

    fun setTestInputText(text: String) {
        _testInputText.value = text
    }

    fun setIsListening(listening: Boolean) {
        _isListening.value = listening
    }

    fun fillSampleScript(scriptIndex: Int) {
        val sample = when (scriptIndex) {
            1 -> "Chào anh, tôi là Nguyễn Văn A - Công an phường Bến Nghé. Hồ sơ của anh có liên quan đến đường dây rửa tiền. Yêu cầu anh giữ bí mật không được nói với ai, chuyển ngay 50 triệu vào tài khoản tạm giữ của Bộ Công An trong 2 giờ để phục vụ điều tra, nếu không sẽ ra lệnh bắt tạm giam."
            2 -> "Dạ em chào anh/chị, em gọi từ tổng đài hỗ trợ Ngân hàng Vietcombank. Tài khoản của anh/chị đang có giao dịch bất thường 20 triệu. Em đã gửi mã xác thực về điện thoại, anh/chị đọc giúp em mã OTP 6 số để em hủy giao dịch gấp ạ."
            3 -> "Alo anh ơi, em bên giao hàng Shopee Express nè. Em đang ở dưới sảnh chung cư giao cho anh đơn hàng 150k, anh có nhà không em mang lên cho anh nha."
            else -> ""
        }
        _testInputText.value = sample
    }

    fun analyzeTestInput() {
        val text = _testInputText.value
        if (text.isBlank()) return

        viewModelScope.launch {
            val result = riskEngine.analyzeCallRisk(
                phoneNumber = "Kiểm thử AI",
                isBlacklisted = false,
                conversationText = text
            )
            _analysisResult.value = result

            // Save test run into history
            callHistoryDao.insert(
                CallHistoryEntity(
                    phoneNumber = "Kiểm thử AI",
                    callerName = "Kịch bản thử nghiệm",
                    timestamp = System.currentTimeMillis(),
                    riskScore = result.riskScore,
                    riskLabel = result.riskLabel.name,
                    detectedBehaviors = result.detectedBehaviors.joinToString { it.labelName },
                    evidence = result.evidence.joinToString(),
                    content = text,
                    isTest = true
                )
            )
        }
    }

    fun addNewScamNumber(phoneNumber: String, reason: String) {
        if (phoneNumber.isBlank()) return
        viewModelScope.launch {
            blacklistDao.insert(
                ScamBlacklistEntity(
                    phoneNumber = phoneNumber.trim(),
                    reason = reason.ifBlank { "Báo cáo số lừa đảo mới từ người dùng" }
                )
            )
        }
    }
}
