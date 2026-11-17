package com.dam.passportapp.model

data class Country(
    val alpha2code: String,
    val name: String,
    val capital: String?,
    val region: String,
    val flags: Flags,
)
