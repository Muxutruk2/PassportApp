package com.dam.passportapp.service

import com.dam.passportapp.model.Country
import com.dam.passportapp.model.CountryDetail
import com.dam.passportapp.model.QuizCountry
import retrofit2.http.GET
import retrofit2.http.Path

interface CountryApiService {
    @GET("countries?fields=alpha2Code,name,capital,region,flags")
    suspend fun getCountries(): List<Country>

    @GET("alpha/{alpha}")
    suspend fun getCountry(@Path("alpha") alpha: String): CountryDetail

    @GET("independent/true?fields=alpha2Code,name,flags")
    suspend fun getQuizCountries(): List<QuizCountry>
}