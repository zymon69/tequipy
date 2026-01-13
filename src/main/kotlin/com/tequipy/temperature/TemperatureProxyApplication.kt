package com.tequipy.temperature

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class TemperatureProxyApplication

fun main(args: Array<String>) {
    runApplication<TemperatureProxyApplication>(*args)
}