package com.tequipy.temperature.service

import com.tequipy.temperature.model.TemperatureResponse

interface TemperatureService {
    fun getCurrentTemperature(latitude: Double, longitude: Double): TemperatureResponse
}