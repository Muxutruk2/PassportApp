package com.dam.passportapp.viewholder

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.dam.passportapp.databinding.ItemPaisBinding
import com.dam.passportapp.model.Country

class CountryViewHolder(val binding: ItemPaisBinding): RecyclerView.ViewHolder(binding.root) {
    fun bind(item: Country) {
        binding.txtCountry.text = item.name
        binding.txtCapital.text = item.capital
        binding.txtRegion.text = item.region
    }
}