package com.dam.passportapp.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dam.passportapp.database.VisitedCountryEntity
import com.dam.passportapp.databinding.ItemPasaporteBinding
import com.dam.passportapp.viewholder.VisitedCountryViewHolder

@SuppressLint("NotifyDataSetChanged")
class VisitedCountryAdapter(
    private var countries: List<VisitedCountryEntity> = emptyList(),
    private val onCountryClicked: (String) -> Unit,
    private val onEditNoteClicked: (VisitedCountryEntity) -> Unit,
    private val onDeleteClicked: (VisitedCountryEntity) -> Unit
) : RecyclerView.Adapter<VisitedCountryViewHolder>() {

    fun updateCountries(newCountries: List<VisitedCountryEntity>) {
        countries = newCountries
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VisitedCountryViewHolder {
        val binding = ItemPasaporteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VisitedCountryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VisitedCountryViewHolder, position: Int) {
        holder.bind(countries[position], onCountryClicked, onEditNoteClicked, onDeleteClicked)
    }

    override fun getItemCount() = countries.size
}
