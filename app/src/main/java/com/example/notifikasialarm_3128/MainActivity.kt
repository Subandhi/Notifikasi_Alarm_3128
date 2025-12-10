package com.example.notifikasialarm_3128

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    // Deklarasi variabel UI
    private lateinit var timePicker: TimePicker
    private lateinit var btnSetAlarm: Button
    private lateinit var btnCancelAlarm: Button
    private lateinit var etMessage: EditText
    private lateinit var tvStatus: TextView

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Toast.makeText(this, "Izin Notifikasi Diterima", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Izin Ditolak", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timePicker = findViewById(R.id.timePicker)
        btnSetAlarm = findViewById(R.id.btn_set_alarm)
        btnCancelAlarm = findViewById(R.id.btn_cancel_alarm)
        etMessage = findViewById(R.id.et_message)
        tvStatus = findViewById(R.id.tv_status)

        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Tombol Set Alarm [cite: 68]
        btnSetAlarm.setOnClickListener {
            val message = etMessage.text.toString()
            val hour = timePicker.hour
            val minute = timePicker.minute

            // Panggil fungsi setAlarm
            setAlarm(hour, minute, message)
        }

        // Tombol Cancel Alarm (Tugas Mandiri) [cite: 97]
        btnCancelAlarm.setOnClickListener {
            cancelAlarm()
        }
    }

    private fun setAlarm(hour: Int, minute: Int, message: String) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java)

        // [cite: 94] Kirim pesan kustom ke Receiver
        intent.putExtra("PESAN", message)

        // [cite: 80] PendingIntent
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            0, // ID Request harus sama jika ingin me-replace/cancel
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // [cite: 73-76] Set Calendar
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }

        // Jika waktu yang dipilih sudah lewat hari ini, set untuk besok
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        // [cite: 82-86] Jadwalkan Alarm
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
            tvStatus.text = "Status: Alarm diatur jam $hour:$minute"
            Toast.makeText(this, "Alarm Berhasil Diatur!", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Toast.makeText(this, "Error: Izin Alarm tidak diberikan", Toast.LENGTH_SHORT).show()
        }
    }

    // [cite: 98] Fungsi Cancel Alarm
    private fun cancelAlarm() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java)

        // PendingIntent harus sama persis (ID dan Intent-nya) dengan yang dibuat saat setAlarm
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        tvStatus.text = "Status: Alarm Dibatalkan"
        Toast.makeText(this, "Alarm Dibatalkan", Toast.LENGTH_SHORT).show()
    }
}