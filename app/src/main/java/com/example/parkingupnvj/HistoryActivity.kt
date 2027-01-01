package com.example.parkingupnvj
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Menampilkan riwayat transaksi parkir dalam bentuk LIST (RecyclerView + LinearLayoutManager)
 * dengan item berupa CardView. Mendukung operasi Read (LiveData) dan Delete (CRUD lengkap).
 */
class HistoryActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: TransactionAdapter
    private lateinit var rvHistory: RecyclerView
    private lateinit var tvEmptyState: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)
        animateEntrance()

        db = AppDatabase.getInstance(this)

        val tvBackButton: TextView = findViewById(R.id.tvBackButton)
        val tvClearAll: TextView = findViewById(R.id.tvClearAll)
        rvHistory = findViewById(R.id.rvHistory)
        tvEmptyState = findViewById(R.id.tvEmptyState)

        adapter = TransactionAdapter(emptyList()) { transaksi -> confirmDelete(transaksi) }
        rvHistory.layoutManager = LinearLayoutManager(this)
        rvHistory.adapter = adapter

        tvBackButton.setOnClickListener { finish() }
        tvClearAll.setOnClickListener {
            confirmSheet("Hapus semua tiket selesai?", "Tiket aktif tetap tersimpan. Riwayat yang dihapus tidak dapat dikembalikan.", "Hapus") { clearCompleted() }
        }

        observeHistory()
    }

    private fun clearCompleted() {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    db.parkingDao().deleteAllCompletedTransaksi()
                }
                Toast.makeText(this@HistoryActivity, "Riwayat selesai dihapus.", Toast.LENGTH_SHORT).show()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.widget.Toast.makeText(this@HistoryActivity, "Operasi database gagal. Coba lagi.", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    private var records = emptyList<Transaksi>()
    private var filter = 0
    private val tabs by lazy {
        listOf(R.id.filterAll, R.id.filterCar, R.id.filterMotor).map { findViewById<TextView>(it) }
    }

    private fun observeHistory() {
        tabs.forEachIndexed { index, tab ->
            tab.setOnClickListener {
                if (filter == index) return@setOnClickListener
                val direction = index.compareTo(filter)
                filter = index
                render()
                rvHistory.scrollToPosition(0)
                val target: View = if (adapter.itemCount == 0) tvEmptyState else rvHistory
                target.reveal(dx = direction * 16, dy = 0)
            }
        }
        db.parkingDao().getAllTransaksi().observe(this) { list ->
            records = list.orEmpty()
            render()
        }
    }

    private fun render() {
        tabs.forEachIndexed { index, tab ->
            tab.isSelected = index == filter
            tab.setBackgroundResource(if (tab.isSelected) R.drawable.bg_tab_selected else 0)
            tab.setTextColor(getColor(if (tab.isSelected) R.color.colorTextWhite else R.color.colorTextSecondary))
        }
        val data = when (filter) {
            1 -> records.filter { it.tipe_kendaraan == "Car" }
            2 -> records.filter { it.tipe_kendaraan == "Motorcycle" }
            else -> records
        }
        adapter.updateData(data)
        findViewById<TextView>(R.id.tvClearAll).visibility =
            if (filter == 0 && records.any { it.is_completed }) View.VISIBLE else View.GONE
        tvEmptyState.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
        tvEmptyState.text = if (filter == 0) "Belum ada tiket parkir.\nTiket muncul setelah simulasi pembayaran." else "Belum ada tiket untuk kendaraan ini."
    }

    private fun confirmDelete(transaksi: Transaksi) {
        if (!transaksi.is_completed) {
            Toast.makeText(this, "Tiket aktif tidak dapat dihapus.", Toast.LENGTH_SHORT).show()
            return
        }
        confirmSheet("Hapus Riwayat", "Hapus riwayat parkir untuk kendaraan ${transaksi.identitas_kendaraan}?", "Hapus") {
                lifecycleScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        db.parkingDao().deleteTransaksi(transaksi)
                    }
                    
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    android.widget.Toast.makeText(this@HistoryActivity, "Operasi database gagal. Coba lagi.", android.widget.Toast.LENGTH_LONG).show()
                }
            }
            }
    }
}
