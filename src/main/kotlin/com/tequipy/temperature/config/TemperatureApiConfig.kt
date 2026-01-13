package com.tequipy.temperature.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component
import java.time.Duration

@Component
@ConfigurationProperties(prefix = "temperature.api")
data class TemperatureApiConfig(
    var openMeteo: OpenMeteoConfig = OpenMeteoConfig(),
    var cache: CacheProperties = CacheProperties()
)

data class OpenMeteoConfig(
    var baseUrl: String = "https://api.open-meteo.com/v1/forecast",
    var timeout: Duration = Duration.ofMillis(1000)
)

data class CacheProperties(
    var ttl: Duration = Duration.ofSeconds(60)
)