package com.example.parkingupnvj

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Adapter untuk menampilkan riwayat transaksi dalam bentuk LIST (LinearLayoutManager)
 * menggunakan item CardView. Mendukung aksi DELETE (swipe/tap icon sampah) untuk
 * melengkapi operasi CRUD.
 */
class TransactionAdapter(
    private var items: List<Transaksi>,
    private val onDeleteClick: (Transaksi) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))

    inner class TransactionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivVehicleIcon: ImageView = view.findViewById(R.id.ivVehicleIcon)
        val summary: TextView = view.findViewById(R.id.historySummary)
        val tvPlate: TextView = view.findViewById(R.id.tvPlate)
        val tvSlotGate: TextView = view.findViewById(R.id.tvSlotGate)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val ivDelete: ImageView = view.findViewById(R.id.ivDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val tx = items[position]

        holder.tvPlate.text = tx.identitas_kendaraan
        val fee = if (tx.jumlah_dibayarkan > 0) ParkingCore.money(tx.jumlah_dibayarkan) else "—"
        val length = when {
            !tx.is_completed -> "Berlangsung"
            tx.durasi_menit == 0 -> "< 1 menit"
            else -> "${tx.durasi_menit} menit"
        }
        holder.summary.text = "$fee  ·  $length"
        holder.itemView.setOnClickListener { view ->
            val end = if (tx.is_completed && tx.waktu_keluar > 0) dateFormat.format(Date(tx.waktu_keluar)) else "—"
            val duration = if (tx.is_completed) length else "${ParkingCore.minutes(tx.waktu_masuk)} menit (aktif)"
            com.google.android.material.dialog.MaterialAlertDialogBuilder(view.context)
                .setTitle(tx.identitas_kendaraan)
                .setMessage(listOf(
                    "${tx.gateLocation}  ·  Slot ${tx.slotId}",
                    "Masuk   ${holder.tvTime.text}",
                    "Keluar   $end",
                    "Durasi   $duration",
                    "Metode simulasi   ${tx.alat_pembayaran}",
                    "Total   $fee"
                ).joinToString("\n\n"))
                .setPositiveButton("Tutup", null)
                .show()
        }
        holder.tvSlotGate.text = "Slot ${tx.slotId} • ${tx.gateLocation}"
        holder.tvTime.text = if (tx.waktu_masuk > 0) dateFormat.format(Date(tx.waktu_masuk)) else "-"

        holder.ivVehicleIcon.setImageResource(
            if (tx.tipe_kendaraan.equals("Motorcycle", ignoreCase = true)) R.drawable.park_motor
            else R.drawable.park_car
        )

        if (tx.is_completed) {
            holder.tvStatus.text = "Selesai"
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_available)
        } else {
            holder.tvStatus.text = "Aktif"
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_in_progress)
        }

        holder.ivDelete.visibility = if (tx.is_completed) android.view.View.VISIBLE else android.view.View.GONE
        holder.tvStatus.setPaddingRelative(24, 6, 24, 6)
        holder.ivDelete.contentDescription = "Hapus tiket ${tx.identitas_kendaraan}"
        holder.ivDelete.setOnClickListener { onDeleteClick(tx) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Transaksi>) {
        items = newItems
        notifyDataSetChanged()
    }
}
