package com.dam.passportapp.viewholder

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dam.passportapp.R
import com.dam.passportapp.databinding.ItemPaisBinding
import com.dam.passportapp.model.Country

class CountryViewHolder(val binding: ItemPaisBinding): RecyclerView.ViewHolder(binding.root) {

    fun bind(item: Country) {
        Glide.with(binding.root)
            .load(item.flags.png)
            .placeholder(R.drawable.loading_image)
            .error(R.drawable.no_image)
            .into(binding.imgFlag)
        binding.txtCountry.text = item.name
        binding.txtCapital.text = item.capital
        binding.txtRegion.text = item.region
    }
}