package com.dam.passportapp.model

import com.google.gson.annotations.SerializedName


data class QuizCountry(
    @SerializedName("alpha2Code")
    val alpha2code: String,
    val name: String,
    val flags: Flags,
)
