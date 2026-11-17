package com.dam.passportapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dam.passportapp.R
import com.dam.passportapp.databinding.ItemPaisBinding
import com.dam.passportapp.model.Country
import com.dam.passportapp.model.Flags
import com.dam.passportapp.viewholder.CountryViewHolder

class CountryAdapter: RecyclerView.Adapter<CountryViewHolder>() {

    companion object {
        val countries: List<Country> = listOf(
            Country(
                "AF",
                "Afghanistan",
                "Kabul",
                "Asia",
                Flags(
                    "https://upload.wikimedia.org/wikipedia/commons/5/5c/Flag_of_the_Taliban.svg",
                    "https://upload.wikimedia.org/wikipedia/commons/thumb/5/5c/Flag_of_the_Taliban.svg/320px-Flag_of_the_Taliban.svg.png"
                )
            )
        );
    }
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CountryViewHolder {
        val binding = ItemPaisBinding.inflate(LayoutInflater.from(parent.context), parent, false);
        return CountryViewHolder(binding);
    }

    override fun onBindViewHolder(holder: CountryViewHolder, position: Int) {
        val item = countries[position];


    }

    override fun getItemCount() = countries.size
}