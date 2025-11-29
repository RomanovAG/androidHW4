package com.example.hw4

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.UUID
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {
    private lateinit var workManager: WorkManager
    private var workId: UUID? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        checkNotificationPermission()
        workManager = WorkManager.getInstance(this)

        findViewById<Button>(R.id.btnSchedule).setOnClickListener {
            scheduleReminder()
        }

        findViewById<Button>(R.id.btnCancel).setOnClickListener {
            cancelReminder(false)
        }
    }

    private fun scheduleReminder() {
        val message = findViewById<EditText>(R.id.etMessage).text.toString()
        val delayText = findViewById<EditText>(R.id.etDelay).text.toString()

        if (message.isBlank() || delayText.isBlank()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        val delay = delayText.toLong()

        val inputData = Data.Builder()
            .putString("MESSAGE", message)
            .build()

        val reminderRequest = OneTimeWorkRequestBuilder<CustomWorker>()
            .setInitialDelay(delay, TimeUnit.MINUTES)
            .setInputData(inputData)
            .build()

        cancelReminder(true)

        workId = reminderRequest.id
        workManager.enqueue(reminderRequest)

        Toast.makeText(this, "Напоминание установлено", Toast.LENGTH_SHORT).show()
    }

    private fun cancelReminder(isSilent: Boolean) {
        workId?.let { id ->
            workManager.cancelWorkById(id)
            Toast.makeText(this, "Напоминание отменено", Toast.LENGTH_SHORT).show()
            workId = null
        } ?: run {
            if (!isSilent) {
                Toast.makeText(this, "Нет напоминаний", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(this, "Разрешите уведомления", Toast.LENGTH_LONG).show()
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) {
                permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}