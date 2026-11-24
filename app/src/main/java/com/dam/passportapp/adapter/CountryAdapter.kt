package com.dam.passportapp.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dam.passportapp.databinding.ItemPaisBinding
import com.dam.passportapp.model.Country
import com.dam.passportapp.viewholder.CountryViewHolder

class CountryAdapter(
    private var countries: List<Country> = emptyList(),
    private val onCountryBookmarked: (Int, String) -> Unit,
    private val onCountryClicked: (String) -> Unit
) : RecyclerView.Adapter<CountryViewHolder>() {
    private val bookmarkedCodes = mutableSetOf<String>()

    @SuppressLint("NotifyDataSetChanged")
    fun updateCountries(newCountries: List<Country>) {
        countries = newCountries
        notifyDataSetChanged()
    }

    fun toggleBookmark(position: Int, alphaCode: String) {
        if (bookmarkedCodes.contains(alphaCode)) {
            bookmarkedCodes.remove(alphaCode)
        } else {
            bookmarkedCodes.add(alphaCode)
        }
        notifyItemChanged(position)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CountryViewHolder {
        val binding = ItemPaisBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CountryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CountryViewHolder, position: Int) {
        val country = countries[position]
        val isBookmarked = bookmarkedCodes.contains(country.alpha2code)
        holder.bind(country, isBookmarked, onCountryBookmarked, onCountryClicked)
    }

    override fun getItemCount() = countries.size
}