package com.dam.passportapp.service

import com.dam.passportapp.model.Country
import retrofit2.http.GET

interface CountryApiService {
    @GET("countries?fields=alpha2Code,name,capital,region,flags")
    suspend fun getCountries(): List<Country>
}