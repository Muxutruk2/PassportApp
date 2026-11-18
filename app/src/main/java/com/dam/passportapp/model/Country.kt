package com.dam.passportapp.model
import com.google.gson.annotations.SerializedName

data class Country(
    @SerializedName("alpha2Code")
    val alpha2code: String,
    val name: String,
    val capital: String?,
    val region: String,
    val flags: Flags,
)
