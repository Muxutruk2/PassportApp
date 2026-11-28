package com.dam.passportapp.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dam.passportapp.model.Country
import com.dam.passportapp.model.CountryDetail

@Entity(tableName = "visited_country_table")
data class VisitedCountryEntity(
    @PrimaryKey val code: String,
    val name: String,
    val capital: String,
    val region: String,
    val flagUrl: String,
    val note: String = "",
)

fun Country.toEntity() = VisitedCountryEntity(
    code = alpha2code,
    name = name,
    capital = capital.orEmpty(),
    region = region,
    flagUrl = flags.png.orEmpty(),
)

fun CountryDetail.toEntity() = VisitedCountryEntity(
    code = alpha2code,
    name = name,
    capital = capital.orEmpty(),
    region = region,
    flagUrl = flags.png.orEmpty(),
)
