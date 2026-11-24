package com.dam.passportapp.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dam.passportapp.model.Country
import com.dam.passportapp.model.CountryDetail
import kotlin.String

@Entity(tableName = "bookmark_table")
data class BookmarkEntity(
    @PrimaryKey
    @ColumnInfo(name = "alpha") val alpha2code: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "region") val region: String,
    @ColumnInfo(name = "capital") val capital: String?,
    @ColumnInfo(name = "flags") val flag: String?,
)

fun Country.toEntity() = BookmarkEntity(
    alpha2code = alpha2code,
    name = name,
    capital = capital,
    region = region,
    flag = flags.png,
)

fun CountryDetail.toEntity() = BookmarkEntity(
    alpha2code = alpha2code,
    name = name,
    capital = capital,
    region = region,
    flag = flags.png,
)
