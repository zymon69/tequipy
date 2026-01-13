package com.tequipy.temperature.controller

import com.tequipy.temperature.service.TemperatureService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/temperature")
@Tag(name = "Temperature API", description = "API for fetching current temperature data")
@Validated
class TemperatureController(
    private val temperatureService: TemperatureService
) {

    private val logger = LoggerFactory.getLogger(TemperatureController::class.java)

    @GetMapping("/current", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get current temperature",
        description = "Fetches current temperature and wind speed for the specified location"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved temperature data",
                content = [Content(schema = Schema(implementation = com.tequipy.temperature.model.TemperatureResponse::class))]
            ),
            ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            ApiResponse(responseCode = "502", description = "Weather service unavailable"),
            ApiResponse(responseCode = "504", description = "Weather service timeout")
        ]
    )
    fun getCurrentTemperature(
        @Parameter(description = "Latitude of the location", required = true, example = "52.52")
        @RequestParam("lat")
        @NotNull
        @DecimalMin("-90.0", message = "Latitude must be between -90 and 90")
        @DecimalMax("90.0", message = "Latitude must be between -90 and 90")
        latitude: Double,

        @Parameter(description = "Longitude of the location", required = true, example = "13.41")
        @RequestParam("lon")
        @NotNull
        @DecimalMin("-180.0", message = "Longitude must be between -180 and 180")
        @DecimalMax("180.0", message = "Longitude must be between -180 and 180")
        longitude: Double
    ): ResponseEntity<Any> {
        logger.info("Received request for temperature data: lat={}, lon={}", latitude, longitude)

        return try {
            val response = temperatureService.getCurrentTemperature(latitude, longitude)
            logger.info("Successfully retrieved temperature data for lat={}, lon={}", latitude, longitude)
            ResponseEntity.ok(response)
        } catch (e: com.tequipy.temperature.service.TemperatureApiException) {
            logger.error("Error fetching temperature data: {}", e.message, e)
            ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(mapOf("error" to e.message))
        } catch (e: Exception) {
            logger.error("Unexpected error occurred", e)
            ResponseEntity.internalServerError().body(mapOf("error" to "Internal server error"))
        }
    }
}