package com.example.parkingupnvj

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

/**
 * Adapter untuk menampilkan slot parkir dalam bentuk GRID (GridLayoutManager)
 * menggunakan item CardView. Mendukung mode pemilihan slot (selection mode).
 */
class SlotAdapter(
    private var slots: List<UnitLahanParkir>,
    private val isSelectionMode: Boolean,
    private val motor: Boolean,
    private val onSlotClick: (UnitLahanParkir) -> Unit
) : RecyclerView.Adapter<SlotAdapter.SlotViewHolder>() {

    private var selectedSlotName: String? = null

    inner class SlotViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: CardView = view as CardView
        val tvName: TextView = view.findViewById(R.id.tvSlotName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlotViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_parking_slot, parent, false)
        return SlotViewHolder(view)
    }

    override fun onBindViewHolder(holder: SlotViewHolder, position: Int) {
        val slot = slots[position]
        val context = holder.itemView.context
        val chosen = slot.nama == selectedSlotName && !slot.is_used
        val icon = if (!slot.is_used) 0 else if (motor) R.drawable.park_motor else R.drawable.park_car
        holder.tvName.setCompoundDrawablesWithIntrinsicBounds(0,icon,0,0)
        holder.tvName.text = if (chosen) "✓\n${slot.nama}" else slot.nama
        holder.card.isClickable = isSelectionMode && !slot.is_used
        holder.card.isSelected = chosen
        holder.card.contentDescription = slot.nama + when {
            slot.is_used -> ", terisi"
            chosen -> ", dipilih"
            else -> ", kosong"
        }
        holder.card.isFocusable = isSelectionMode && !slot.is_used

        when {
            slot.is_used -> {
                holder.card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorSlotOccupiedBg))
                holder.tvName.setTextColor(ContextCompat.getColor(context, R.color.colorTextSecondary))
            }
            slot.nama == selectedSlotName -> {
                holder.card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorPrimary))
                holder.tvName.setTextColor(ContextCompat.getColor(context, R.color.colorTextWhite))
            }
            else -> {
                holder.card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorSlotAvailableBg))
                holder.tvName.setTextColor(ContextCompat.getColor(context, R.color.colorAvailable))
            }
        }

        holder.itemView.setOnClickListener(null)
        if (!isSelectionMode || slot.is_used) {
            holder.itemView.isClickable = false
            return
        }
        holder.itemView.setOnClickListener {
            if (slot.nama == selectedSlotName || slot.is_used) return@setOnClickListener
            selectedSlotName = slot.nama
            holder.card.selectionFeedback()
            notifyDataSetChanged()
            onSlotClick(slot)
        }
    }

 
    override fun onViewRecycled(holder: SlotViewHolder) {
        holder.card.animate().cancel()
        holder.card.scaleX = 1f
        holder.card.scaleY = 1f
        super.onViewRecycled(holder)
    }

    override fun getItemCount(): Int = slots.size

    fun updateSlots(newSlots: List<UnitLahanParkir>) {
        slots = newSlots
        if (slots.none { it.nama == selectedSlotName && !it.is_used }) selectedSlotName = null
        notifyDataSetChanged()
    }

    fun getSelectedSlotName(): String? = selectedSlotName
}
