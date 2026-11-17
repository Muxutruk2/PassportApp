package com.dam.passportapp.model

enum class FilterRegion(name: String) {
    Todas("Todas"),
    Europa("Europe"),
    Asia("Asia"),
    Africa("Africa"),
    America("Americas"),
    Polar("Polar");

    fun matches(filterRegion: FilterRegion, country: Country) {
        when (filterRegion) {
            Todas -> true
            else -> country.region.equals(filterRegion.name)
        }
    }
}