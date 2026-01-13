package com.tequipy.temperature.service

import com.tequipy.temperature.config.TemperatureApiConfig
import com.tequipy.temperature.model.*
import org.slf4j.LoggerFactory
import org.springframework.cache.annotation.Cacheable
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.RestClientException
import java.time.Instant

@Service
class TemperatureServiceImpl(
    private val restTemplate: RestTemplate,
    private val config: TemperatureApiConfig
) : TemperatureService {

    private val logger = LoggerFactory.getLogger(TemperatureServiceImpl::class.java)

    @Cacheable(value = ["temperature"], key = "#latitude + ',' + #longitude")
    override fun getCurrentTemperature(latitude: Double, longitude: Double): TemperatureResponse {
        logger.info("Fetching temperature data for lat={}, lon={}", latitude, longitude)

        val retrievedAt = Instant.now()

        return try {
            val url = "${config.openMeteo.baseUrl}?latitude=$latitude&longitude=$longitude&current=temperature_2m,wind_speed_10m"
            val openMeteoResponse = restTemplate.getForObject(url, OpenMeteoResponse::class.java)

            logger.debug("Received response from Open-Meteo: {}", openMeteoResponse)

            TemperatureResponse(
                location = Location(lat = openMeteoResponse!!.latitude, lon = openMeteoResponse.longitude),
                current = CurrentWeather(
                    temperatureC = openMeteoResponse.current.temperature2m,
                    windSpeedKmh = openMeteoResponse.current.windSpeed10m
                ),
                source = "open-meteo",
                retrievedAt = retrievedAt
            )
        } catch (e: RestClientException) {
            logger.error("Request error while fetching temperature data", e)
            throw TemperatureApiException("Failed to connect to weather service", e)
        } catch (e: Exception) {
            logger.error("Unexpected error while fetching temperature data", e)
            throw TemperatureApiException("Internal error occurred", e)
        }
    }
}

class TemperatureApiException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)