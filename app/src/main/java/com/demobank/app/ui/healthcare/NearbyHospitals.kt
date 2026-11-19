package com.demobank.app.ui.healthcare

/**
 * Demo hospital lists keyed by GPS country + state/city
 * (Australia, India, USA, plus a location-named fallback).
 */
object NearbyHospitals {

    data class Place(val name: String, val meta: String)

    fun forLocation(
        countryCode: String,
        countryName: String,
        state: String,
        city: String
    ): List<Place> {
        val code = countryCode.uppercase()
        val stateKey = state.lowercase()
        val cityLabel = city.ifBlank { state }.ifBlank { countryName }.ifBlank { "your area" }

        val byState = when (code) {
            "IN", "IND" -> india(stateKey, cityLabel)
            "AU", "AUS" -> australia(stateKey, cityLabel)
            "US", "USA" -> usa(stateKey, cityLabel)
            else -> emptyList()
        }
        if (byState.isNotEmpty()) return byState

        return when (code) {
            "IN", "IND" -> defaultIndia(cityLabel)
            "AU", "AUS" -> defaultAustralia(cityLabel)
            "US", "USA" -> defaultUsa(cityLabel)
            else -> generic(cityLabel, countryName)
        }
    }

    private fun india(state: String, city: String) = when {
        state.contains("maharashtra") || state.contains("mumbai") -> listOf(
            Place("Lilavati Hospital, Bandra", "1.1 km · Emergency · Open 24h"),
            Place("KEM Hospital, Parel", "3.4 km · Public tertiary · Walk-in"),
            Place("Fortis Hospital, Mulund", "6.2 km · Next slot today 5:10 PM")
        )
        state.contains("karnataka") || state.contains("bengaluru") || state.contains("bangalore") -> listOf(
            Place("Manipal Hospital, Old Airport Road", "1.8 km · Multi-specialty"),
            Place("NIMHANS", "4.0 km · Neurology · Referral"),
            Place("Apollo Hospital, Bannerghatta", "7.1 km · Next slot today 3:40 PM")
        )
        state.contains("delhi") || state.contains("ncr") -> listOf(
            Place("AIIMS, Ansari Nagar", "2.0 km · Emergency · Open 24h"),
            Place("Max Super Speciality, Saket", "4.6 km · Cardiology"),
            Place("Fortis, Vasant Kunj", "8.3 km · Walk-in diagnostics")
        )
        state.contains("tamil") || state.contains("chennai") -> listOf(
            Place("Apollo Hospitals, Greams Road", "1.4 km · Emergency · Open 24h"),
            Place("Stanley Medical College Hospital", "3.9 km · Public"),
            Place("Fortis Malar, Adyar", "6.8 km · Next slot today 4:20 PM")
        )
        state.contains("telangana") || state.contains("hyderabad") -> listOf(
            Place("Yashoda Hospitals, Somajiguda", "1.6 km · Emergency"),
            Place("NIMS, Punjagutta", "3.2 km · Public tertiary"),
            Place("Apollo, Jubilee Hills", "5.9 km · Next slot today 6:00 PM")
        )
        else -> emptyList()
    }.ifEmpty { defaultIndia(city) }

    private fun australia(state: String, city: String) = when {
        state.contains("new south wales") || state.contains("nsw") || state.contains("sydney") -> listOf(
            Place("Royal Prince Alfred Hospital", "1.3 km · Emergency · Open 24h"),
            Place("St Vincent's Hospital, Darlinghurst", "2.7 km · Teaching hospital"),
            Place("Westmead Hospital", "8.4 km · Next slot today 2:15 PM")
        )
        state.contains("victoria") || state.contains("vic") || state.contains("melbourne") -> listOf(
            Place("The Royal Melbourne Hospital", "1.5 km · Emergency · Open 24h"),
            Place("The Alfred, Prahran", "3.1 km · Trauma · ICU"),
            Place("St Vincent's Hospital Melbourne", "4.8 km · Next slot today 4:45 PM")
        )
        state.contains("queensland") || state.contains("qld") || state.contains("brisbane") -> listOf(
            Place("Royal Brisbane and Women's Hospital", "1.7 km · Emergency"),
            Place("Princess Alexandra Hospital", "5.2 km · Tertiary"),
            Place("Gold Coast University Hospital", "9.0 km · Next slot today 3:30 PM")
        )
        state.contains("western australia") || state.contains("wa") || state.contains("perth") -> listOf(
            Place("Royal Perth Hospital", "1.2 km · Emergency · Open 24h"),
            Place("Sir Charles Gairdner Hospital", "4.4 km · Tertiary"),
            Place("Fiona Stanley Hospital", "7.6 km · Next slot today 1:50 PM")
        )
        else -> emptyList()
    }.ifEmpty { defaultAustralia(city) }

    private fun usa(state: String, city: String) = when {
        state.contains("california") || state.contains("ca") -> listOf(
            Place("UCSF Medical Center", "1.4 km · Emergency · Open 24h"),
            Place("Stanford Hospital", "5.9 km · Tertiary"),
            Place("Cedars-Sinai, Los Angeles", "8.1 km · Next slot today 4:10 PM")
        )
        state.contains("new york") || state.contains("ny") -> listOf(
            Place("NYU Langone, Manhattan", "1.1 km · Emergency · Open 24h"),
            Place("Mount Sinai Hospital", "2.8 km · Teaching"),
            Place("NewYork-Presbyterian", "4.6 km · Next slot today 5:20 PM")
        )
        state.contains("texas") || state.contains("tx") -> listOf(
            Place("Houston Methodist", "1.6 km · Emergency"),
            Place("Baylor St. Luke's Medical Center", "3.3 km · Tertiary"),
            Place("MD Anderson Cancer Center", "5.0 km · Specialty")
        )
        state.contains("florida") || state.contains("fl") -> listOf(
            Place("Jackson Memorial, Miami", "1.9 km · Emergency · Open 24h"),
            Place("Tampa General Hospital", "6.4 km · Level I trauma"),
            Place("Mayo Clinic, Jacksonville", "9.2 km · Next slot today 2:40 PM")
        )
        else -> emptyList()
    }.ifEmpty { defaultUsa(city) }

    private fun defaultIndia(city: String) = listOf(
        Place("Apollo Hospitals, $city", "1.5 km · Emergency · Open 24h"),
        Place("Fortis Healthcare, $city", "3.2 km · Multi-specialty"),
        Place("Max Super Speciality, $city", "5.6 km · Next slot today 4:15 PM")
    )

    private fun defaultAustralia(city: String) = listOf(
        Place("$city Public Hospital", "1.2 km · Emergency · Open 24h"),
        Place("St Vincent's $city", "3.0 km · Teaching hospital"),
        Place("$city Private Hospital", "5.4 km · Next slot today 3:20 PM")
    )

    private fun defaultUsa(city: String) = listOf(
        Place("$city General Hospital", "1.3 km · Emergency · Open 24h"),
        Place("Mercy Medical Center, $city", "2.9 km · Community"),
        Place("Northside Diagnostics, $city", "4.7 km · Lab · Walk-in")
    )

    private fun generic(city: String, country: String): List<Place> {
        val where = city.ifBlank { country.ifBlank { "your area" } }
        return listOf(
            Place("$where General Hospital", "1.2 km · Emergency · Open 24h"),
            Place("$where Family Clinic", "2.8 km · Next slot today 4:15 PM"),
            Place("$where Diagnostics", "3.4 km · Lab · Walk-in")
        )
    }
}
