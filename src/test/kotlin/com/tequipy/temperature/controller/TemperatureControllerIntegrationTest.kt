package com.tequipy.temperature.controller

import com.tequipy.temperature.config.TemperatureApiConfig
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext
import java.time.Duration

@SpringBootTest
@AutoConfigureWebMvc
class TemperatureControllerIntegrationTest {

    @Autowired
    private lateinit var webApplicationContext: WebApplicationContext

    @Autowired
    private lateinit var config: TemperatureApiConfig

    private lateinit var mockMvc: MockMvc
    private lateinit var mockWebServer: MockWebServer

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build()

        mockWebServer = MockWebServer()
        mockWebServer.start()

        // Override the config to use our mock server
        config.openMeteo.baseUrl = mockWebServer.url("/v1/forecast").toString()
        config.openMeteo.timeout = Duration.ofMillis(1000)
    }

    @AfterEach
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `should return temperature data successfully`() {
        // Given
        val mockResponse = """
            {
                "latitude": 52.52,
                "longitude": 13.41,
                "current": {
                    "temperature_2m": 18.5,
                    "wind_speed_10m": 15.2
                }
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setBody(mockResponse)
                .setHeader("Content-Type", "application/json")
        )

        // When & Then
        mockMvc.get("/api/v1/temperature/current") {
            param("lat", "52.52")
            param("lon", "13.41")
        }.andExpect {
            status { isOk() }
            content { contentType("application/json") }
            jsonPath("$.location.lat") { value(52.52) }
            jsonPath("$.location.lon") { value(13.41) }
            jsonPath("$.current.temperatureC") { value(18.5) }
            jsonPath("$.current.windSpeedKmh") { value(15.2) }
            jsonPath("$.source") { value("open-meteo") }
            jsonPath("$.retrievedAt") { exists() }
        }
    }

    @Test
    fun `should return 400 for invalid latitude`() {
        mockMvc.get("/api/v1/temperature/current") {
            param("lat", "91.0") // Invalid latitude
            param("lon", "13.41")
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `should return 400 for invalid longitude`() {
        mockMvc.get("/api/v1/temperature/current") {
            param("lat", "52.52")
            param("lon", "181.0") // Invalid longitude
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `should return 502 when upstream service is unavailable`() {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(503)
                .setBody("""{"error": "Service Unavailable"}""")
        )

        mockMvc.get("/api/v1/temperature/current") {
            param("lat", "52.52")
            param("lon", "13.41")
        }.andExpect {
            status { isBadGateway() }
            jsonPath("$.error") { value("Weather service unavailable") }
        }
    }
}