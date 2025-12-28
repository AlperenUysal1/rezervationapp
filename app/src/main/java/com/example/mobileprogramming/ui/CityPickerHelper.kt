package com.example.mobileprogramming.ui

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileprogramming.data.entity.City
import com.example.mobileprogramming.databinding.DialogCityPickerBinding
import com.example.mobileprogramming.repository.Repository
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Locale

class CityPickerHelper(
    private val context: Context,
    private val lifecycleScope: LifecycleCoroutineScope,
    private val repository: Repository
) {
    
    // Turkish collator for proper Turkish character comparison
    private val turkishCollator = Collator.getInstance(Locale("tr", "TR")).apply {
        strength = Collator.PRIMARY // Case-insensitive
    }
    
    fun showCityPicker(onCitySelected: (City) -> Unit) {
        val dialogBinding = DialogCityPickerBinding.inflate(android.view.LayoutInflater.from(context))
        val dialog = AlertDialog.Builder(context)
            .setView(dialogBinding.root)
            .create()
        
        var allCities = listOf<City>()
        
        val cityAdapter = CityAdapter(emptyList()) { city ->
            onCitySelected(city)
            dialog.dismiss()
        }
        
        dialogBinding.rvCities.layoutManager = LinearLayoutManager(context)
        dialogBinding.rvCities.adapter = cityAdapter
        
        // Load all cities
        lifecycleScope.launch {
            allCities = repository.getAllCities()
            cityAdapter.updateList(allCities)
        }
        
        // Turkish-aware search filter
        dialogBinding.etCitySearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString()?.trim() ?: ""
                if (query.isEmpty()) {
                    cityAdapter.updateList(allCities)
                } else {
                    // Turkish-aware filtering
                    val filtered = allCities.filter { city ->
                        containsTurkish(city.name, query)
                    }
                    cityAdapter.updateList(filtered)
                }
            }
        })
        
        dialog.show()
    }
    
    // Turkish-aware contains check
    private fun containsTurkish(text: String, query: String): Boolean {
        val textLower = text.lowercase(Locale("tr", "TR"))
        val queryLower = query.lowercase(Locale("tr", "TR"))
        return textLower.contains(queryLower)
    }
}
