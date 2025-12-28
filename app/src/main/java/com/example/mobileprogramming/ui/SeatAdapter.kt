package com.example.mobileprogramming.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileprogramming.databinding.ItemSeatBinding

data class Seat(val number: Int, val isBooked: Boolean, var isSelected: Boolean = false)

class SeatAdapter(
    private var seats: List<Seat>,
    private val onSeatClick: (Seat) -> Unit
) : RecyclerView.Adapter<SeatAdapter.SeatViewHolder>() {

    inner class SeatViewHolder(val binding: ItemSeatBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SeatViewHolder {
        val binding = ItemSeatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SeatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SeatViewHolder, position: Int) {
        val seat = seats[position]
        holder.binding.tvSeat.text = seat.number.toString()
        
        if (seat.isBooked) {
             holder.binding.tvSeat.setBackgroundResource(com.example.mobileprogramming.R.drawable.seat_booked)
             holder.binding.tvSeat.isEnabled = false
        } else if (seat.isSelected) {
             holder.binding.tvSeat.setBackgroundResource(com.example.mobileprogramming.R.drawable.seat_selected)
             holder.binding.tvSeat.isEnabled = true
        } else {
             holder.binding.tvSeat.setBackgroundResource(com.example.mobileprogramming.R.drawable.seat_available)
             holder.binding.tvSeat.isEnabled = true
        }

        holder.itemView.setOnClickListener {
            if (!seat.isBooked) {
                onSeatClick(seat)
            }
        }
    }

    override fun getItemCount() = seats.size
    
    fun updateSeats(newSeats: List<Seat>) {
        seats = newSeats
        notifyDataSetChanged()
    }
}
