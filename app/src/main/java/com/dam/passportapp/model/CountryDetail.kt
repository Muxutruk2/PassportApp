package com.dam.passportapp.model

import com.google.gson.annotations.SerializedName

data class CountryDetail(
    @SerializedName("alpha2Code")
    val alpha2code: String,
    val flags: Flags,
    val name: String,
    val nativeName: String,
    val capital: String?,
    val region: String,
    val subregion: String,
    val population: Long,
    val area: Double,
    val languages: List<Language>,
    val currencies: List<Currency>?
)
