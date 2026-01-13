package com.tequipy.temperature.model

import com.fasterxml.jackson.annotation.JsonProperty

data class OpenMeteoResponse(
    val latitude: Double,
    val longitude: Double,
    val current: CurrentData
)

data class CurrentData(
    @JsonProperty("temperature_2m")
    val temperature2m: Double,
    @JsonProperty("wind_speed_10m")
    val windSpeed10m: Double
)