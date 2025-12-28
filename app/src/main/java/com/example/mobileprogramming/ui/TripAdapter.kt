package com.example.mobileprogramming.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileprogramming.R
import com.example.mobileprogramming.data.entity.Trip
import com.example.mobileprogramming.databinding.ItemTripBinding

class TripAdapter(
    private var trips: List<Trip>,
    private val onTripClick: (Trip) -> Unit,
    private val onFavoriteClick: (Trip) -> Unit
) : RecyclerView.Adapter<TripAdapter.TripViewHolder>() {

    private var favoriteIds: Set<String> = emptySet()

    inner class TripViewHolder(val binding: ItemTripBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TripViewHolder {
        val binding = ItemTripBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TripViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TripViewHolder, position: Int) {
        val trip = trips[position]
        val context = holder.itemView.context
        
        holder.binding.tvTripOrigin.text = trip.origin
        holder.binding.tvTripDestination.text = trip.destination
        holder.binding.tvTripTime.text = trip.time
        holder.binding.tvTripPrice.text = "${trip.price.toInt()} TL"
        holder.binding.tvTripId.text = "ID: ${trip.id}"
        
        // Format date for Turkish locale
        holder.binding.tvTripDate.text = formatDateTurkish(trip.date)
        
        // Trip type badge
        holder.binding.tvTripType.text = if (trip.tripType == "FLIGHT") {
            context.getString(R.string.flight).uppercase()
        } else {
            context.getString(R.string.bus).uppercase()
        }
        
        // Set badge color based on type
        val badgeColor = if (trip.tripType == "FLIGHT") {
            context.getColor(R.color.brand_secondary)
        } else {
            context.getColor(R.color.brand_primary)
        }
        holder.binding.tvTripType.setBackgroundColor(badgeColor)

        val isFavorite = favoriteIds.contains(trip.id.toString())
        if (isFavorite) {
            holder.binding.ivFavorite.setImageResource(R.drawable.ic_star_filled)
        } else {
            holder.binding.ivFavorite.setImageResource(R.drawable.ic_star_outline)
        }

        holder.binding.ivFavorite.setOnClickListener {
            onFavoriteClick(trip)
        }

        holder.itemView.setOnClickListener {
            onTripClick(trip)
        }
    }
    
    private fun formatDateTurkish(dateStr: String): String {
        return try {
            val parts = dateStr.split("-")
            if (parts.size == 3) {
                val months = listOf("Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara")
                val day = parts[2].toInt()
                val month = parts[1].toInt()
                "$day ${months[month - 1]}"
            } else dateStr
        } catch (e: Exception) {
            dateStr
        }
    }

    override fun getItemCount() = trips.size

    fun updateList(newTrips: List<Trip>) {
        trips = newTrips
        notifyDataSetChanged()
    }
    
    fun updateFavorites(newFavorites: Set<String>) {
        favoriteIds = newFavorites
        notifyDataSetChanged()
    }
}
