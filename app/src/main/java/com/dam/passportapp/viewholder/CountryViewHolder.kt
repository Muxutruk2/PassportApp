package com.dam.passportapp.viewholder

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dam.passportapp.R
import com.dam.passportapp.databinding.ItemPaisBinding
import com.dam.passportapp.model.Country

class CountryViewHolder(val binding: ItemPaisBinding): RecyclerView.ViewHolder(binding.root) {
    fun bind(item: Country, isBookmarked: Boolean, onCountryBookmarked: (Int, String) -> Unit, onCountryClicked: (String) -> Unit) {
        Glide.with(binding.root)
            .load(item.flags.png)
            .placeholder(R.drawable.loading_image)
            .error(R.drawable.no_image)
            .into(binding.imgFlag)
        binding.tvCountry.text = item.name
        binding.txtCapital.text = item.capital
        binding.txtRegion.text = item.region

        val iconRes = if (isBookmarked) {
            R.drawable.bookmark_active
        } else {
            R.drawable.bookmark_inactive
        }
        binding.btnBookmark.setImageResource(iconRes)

        binding.imgFlag.setOnClickListener {
            onCountryClicked(item.alpha2code)
        }

        binding.btnBookmark.setOnClickListener {
            val currentPos = bindingAdapterPosition
            if (currentPos != RecyclerView.NO_POSITION) {
                onCountryBookmarked(currentPos, item.alpha2code)
            }
        }
    }
}