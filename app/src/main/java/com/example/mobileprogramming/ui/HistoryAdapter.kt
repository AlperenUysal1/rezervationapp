package com.example.mobileprogramming.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileprogramming.data.entity.Ticket
import com.example.mobileprogramming.data.entity.Trip
import com.example.mobileprogramming.databinding.ItemHistoryBinding

data class HistoryItem(val ticket: Ticket, val trip: Trip)

class HistoryAdapter(
    private var items: List<HistoryItem>,
    private val onCancelClick: (HistoryItem) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    inner class HistoryViewHolder(val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = items[position]
        val ticket = item.ticket
        val trip = item.trip
        
        holder.binding.tvPnr.text = "PNR: ${ticket.id}"
        holder.binding.tvRoute.text = "${trip.origin} -> ${trip.destination}"
        holder.binding.tvDate.text = "${trip.date}, ${trip.time}"
        holder.binding.tvSeatNum.text = "Seat: ${ticket.seatNumber}"
        
        holder.binding.btnCancel.setOnClickListener {
            onCancelClick(item)
        }
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<HistoryItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
