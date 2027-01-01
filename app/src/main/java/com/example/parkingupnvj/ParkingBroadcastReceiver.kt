package com.example.parkingupnvj

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BroadcastReceiver (Fitur Opsional - Nilai Plus).
 *
 * Menangani 2 jenis event:
 * 1. Custom broadcast yang dikirim oleh aplikasi sendiri (ACTION_TICKET_ACTIVE / ACTION_REMINDER)
 *    ketika user berhasil membayar tiket atau saat AlarmManager memicu reminder durasi parkir.
 * 2. System event BOOT_COMPLETED bawaan Android, untuk menyiapkan ulang notification channel
 *    setelah perangkat dinyalakan kembali.
 *
 * Ini adalah contoh nyata "menangani sistem event dari Android" via Broadcast Receiver,
 * sesuai requirement fitur opsional Project UAS.
 */
class ParkingBroadcastReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_TICKET_ACTIVE = "com.example.parkingupnvj.ACTION_TICKET_ACTIVE"
        const val ACTION_PARKING_REMINDER = "com.example.parkingupnvj.ACTION_PARKING_REMINDER"
        const val ACTION_TICKET_EXIT = "com.example.parkingupnvj.ACTION_TICKET_EXIT"

        const val EXTRA_SLOT_ID = "extra_slot_id"
        const val EXTRA_GATE = "extra_gate"

        private const val NOTIF_ID_ACTIVE = 1001
        private const val NOTIF_ID_REMINDER = 1002
        private const val NOTIF_ID_EXIT = 1003
    }

    override fun onReceive(context: Context, intent: Intent) {
        NotificationHelper.createNotificationChannel(context)

        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                // Sistem event bawaan Android: device baru saja selesai booting.
                NotificationHelper.createNotificationChannel(context)
            }

            ACTION_TICKET_ACTIVE -> {
                val slot = intent.getStringExtra(EXTRA_SLOT_ID) ?: "-"
                NotificationHelper.showNotification(
                    context,
                    NOTIF_ID_ACTIVE,
                    "Tiket Parkir Aktif",
                    "Selamat parkir! Slot $slot berhasil dipesan untuk Anda."
                )
            }

            ACTION_PARKING_REMINDER -> {
                val slot = intent.getStringExtra(EXTRA_SLOT_ID) ?: "-"
                NotificationHelper.showNotification(
                    context,
                    NOTIF_ID_REMINDER,
                    "Reminder Parkir",
                    "Kendaraan Anda masih terparkir di slot $slot. Jangan lupa kembali ya!"
                )
            }

            ACTION_TICKET_EXIT -> {
                val slot = intent.getStringExtra(EXTRA_SLOT_ID) ?: "-"
                NotificationHelper.showNotification(
                    context,
                    NOTIF_ID_EXIT,
                    "Berhasil Keluar Parkir",
                    "Slot $slot kini sudah tersedia kembali. Terima kasih!"
                )
            }
        }
    }
}
