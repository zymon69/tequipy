package com.tequipy.temperature.service

import com.tequipy.temperature.config.TemperatureApiConfig
import com.tequipy.temperature.model.OpenMeteoResponse
import com.tequipy.temperature.model.TemperatureResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.web.reactive.function.client.WebClient
import java.time.Duration

class TemperatureServiceTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var temperatureService: TemperatureServiceImpl
    private lateinit var config: TemperatureApiConfig

    @BeforeEach
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        config = TemperatureApiConfig().apply {
            openMeteo.baseUrl = mockWebServer.url("/v1/forecast").toString()
            openMeteo.timeout = Duration.ofMillis(1000)
        }

        val webClient = WebClient.builder().build()
        temperatureService = TemperatureServiceImpl(webClient, config)
    }

    @AfterEach
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `should return temperature response for valid coordinates`() = runBlocking {
        // Given
        val mockResponse = """
            {
                "latitude": 52.52,
                "longitude": 13.41,
                "current": {
                    "temperature_2m": 15.2,
                    "wind_speed_10m": 12.5
                }
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setBody(mockResponse)
                .setHeader("Content-Type", "application/json")
        )

        // When
        val result = temperatureService.getCurrentTemperature(52.52, 13.41)

        // Then
        assertEquals(52.52, result.location.lat)
        assertEquals(13.41, result.location.lon)
        assertEquals(15.2, result.current.temperatureC)
        assertEquals(12.5, result.current.windSpeedKmh)
        assertEquals("open-meteo", result.source)
    }

    @Test
    fun `should handle API timeout gracefully`() = runBlocking {
        // Given - server takes too long to respond
        mockWebServer.enqueue(
            MockResponse()
                .setBodyDelay(Duration.ofMillis(2000)) // Delay longer than timeout
                .setBody("""{"error": "timeout"}""")
        )

        // When & Then
        try {
            temperatureService.getCurrentTemperature(52.52, 13.41)
            assert(false) { "Should have thrown an exception" }
        } catch (e: TemperatureApiException) {
            assertEquals("Failed to connect to weather service", e.message)
        }
    }

    @Test
    fun `should handle API error response gracefully`() = runBlocking {
        // Given
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(500)
                .setBody("""{"error": "Internal Server Error"}""")
        )

        // When & Then
        try {
            temperatureService.getCurrentTemperature(52.52, 13.41)
            assert(false) { "Should have thrown an exception" }
        } catch (e: TemperatureApiException) {
            assertEquals("Weather service unavailable", e.message)
        }
    }
}