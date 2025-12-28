package com.example.mobileprogramming.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileprogramming.data.entity.City
import com.example.mobileprogramming.databinding.ItemCityBinding

class CityAdapter(
    private var cities: List<City>,
    private val onCityClick: (City) -> Unit
) : RecyclerView.Adapter<CityAdapter.CityViewHolder>() {

    inner class CityViewHolder(val binding: ItemCityBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityViewHolder {
        val binding = ItemCityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CityViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CityViewHolder, position: Int) {
        val city = cities[position]
        holder.binding.tvCityName.text = city.name
        holder.itemView.setOnClickListener { onCityClick(city) }
    }

    override fun getItemCount() = cities.size

    fun updateList(newCities: List<City>) {
        cities = newCities
        notifyDataSetChanged()
    }
}
