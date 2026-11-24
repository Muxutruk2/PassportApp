package com.dam.passportapp.model

data class CountryDetail(
    val flags: Flags,
    val name: String,
    val nativeName: String,
    val capital: String,
    val region: String,
    val subregion: String,
    val population: Long,
    val area: Double,
    val languages: List<Language>,
    val currencies: List<Currency>
)
