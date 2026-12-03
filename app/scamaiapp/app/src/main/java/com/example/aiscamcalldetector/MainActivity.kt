package com.example.aiscamcalldetector

import android.Manifest
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.example.aiscamcalldetector.ui.MainViewModel
import com.example.aiscamcalldetector.ui.screens.MainScreen
import com.example.aiscamcalldetector.ui.theme.AISCamCallDetectorTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val roleRequestLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            viewModel.updateScreeningRoleStatus(true)
            Toast.makeText(this, "Đã kích hoạt Call Screening!", Toast.LENGTH_SHORT).show()
        } else {
            checkPermissionsAndRoleStatus()
        }
    }

    private val audioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.updateAudioPermissionStatus(isGranted)
        if (isGranted) {
            Toast.makeText(this, "Đã cấp quyền Micro!", Toast.LENGTH_SHORT).show()
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Toast.makeText(this, "Đã bật thông báo cảnh báo!", Toast.LENGTH_SHORT).show()
        }
    }

    private val speechRecognitionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.setIsListening(false)
        if (result.resultCode == RESULT_OK && result.data != null) {
            val spokenTextList = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val recognizedText = spokenTextList?.firstOrNull() ?: ""
            if (recognizedText.isNotBlank()) {
                viewModel.setTestInputText(recognizedText)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        checkPermissionsAndRoleStatus()

        setContent {
            AISCamCallDetectorTheme {
                MainScreen(
                    viewModel = viewModel,
                    onRequestScreeningRole = { requestScreeningRole() },
                    onRequestAudioPermission = { requestAudioPermission() },
                    onRequestNotificationPermission = { requestNotificationPermission() },
                    onStartSpeechRecognition = { startSpeechToText() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        checkPermissionsAndRoleStatus()
    }

    private fun checkPermissionsAndRoleStatus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(Context.ROLE_SERVICE) as? RoleManager
            val isHeld = roleManager?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) ?: false
            viewModel.updateScreeningRoleStatus(isHeld)
        }

        val audioGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.updateAudioPermissionStatus(audioGranted)
    }

    private fun requestScreeningRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(Context.ROLE_SERVICE) as RoleManager
            if (roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                roleRequestLauncher.launch(intent)
            } else {
                Toast.makeText(this, "Thiết bị không hỗ trợ Role Call Screening", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun requestAudioPermission() {
        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            Toast.makeText(this, "Thông báo đã được bật mặc định", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startSpeechToText() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestAudioPermission()
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Hãy nói kịch bản cuộc gọi bằng Tiếng Việt...")
        }

        try {
            viewModel.setIsListening(true)
            speechRecognitionLauncher.launch(intent)
        } catch (e: Exception) {
            viewModel.setIsListening(false)
            Toast.makeText(this, "Thiết bị không hỗ trợ SpeechRecognizer tiếng Việt", Toast.LENGTH_SHORT).show()
        }
    }
}
