package com.dam.passportapp.model

enum class FilterRegion(val filter: String) {
    Todas(filter = "Todas"),
    Europa(filter = "Europe"),
    Asia(filter = "Asia"),
    Africa(filter = "Africa"),
    America(filter = "Americas"),
    Polar(filter = "Polar");

    fun matches(country: Country): Boolean {
        return when (this) {
            Todas -> true
            else -> country.region == this.filter
        }
    }
}