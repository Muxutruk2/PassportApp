package com.dam.passportapp.viewholder

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dam.passportapp.R
import com.dam.passportapp.database.VisitedCountryEntity
import com.dam.passportapp.databinding.ItemPasaporteBinding

class VisitedCountryViewHolder(val binding: ItemPasaporteBinding) :
    RecyclerView.ViewHolder(binding.root) {
    fun bind(
        item: VisitedCountryEntity,
        onCountryClicked: (String) -> Unit,
        onEditNoteClicked: (VisitedCountryEntity) -> Unit,
        onDeleteClicked: (VisitedCountryEntity) -> Unit
    ) {
        Glide.with(binding.root)
            .load(item.flagUrl)
            .placeholder(R.drawable.loading_image)
            .error(R.drawable.no_image)
            .into(binding.imgFlag)
        binding.tvCountry.text = item.name
        binding.txtCapital.text = item.capital
        binding.txtRegion.text = item.region
        binding.tvNote.text = item.note.ifBlank { binding.root.context.getString(R.string.no_note) }

        binding.root.setOnClickListener { onCountryClicked(item.code) }
        binding.btnEditNote.setOnClickListener { onEditNoteClicked(item) }
        binding.btnDelete.setOnClickListener { onDeleteClicked(item) }
    }
}
