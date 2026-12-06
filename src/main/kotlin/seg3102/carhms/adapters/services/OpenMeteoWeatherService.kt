package seg3102.carhms.adapters.services

import tools.jackson.databind.JsonNode
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestTemplate
import org.springframework.web.util.UriComponentsBuilder
import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import seg3102.carhms.domain.weathermanagement.services.WeatherData
import seg3102.carhms.domain.weathermanagement.services.WeatherService
import java.time.LocalDateTime

@Component
class OpenMeteoWeatherService(
    private val restTemplate: RestTemplate,
    @Value("\${app.weather.open-meteo-url:https://api.open-meteo.com/v1/forecast}")
    private val endpoint: String
) : WeatherService {

    override fun getForecast(meetingPoint: MeetingPoint, startDate: LocalDateTime): WeatherData? {
        return try {
            val uri = UriComponentsBuilder.fromUriString(endpoint)
                .queryParam("latitude", meetingPoint.latitude)
                .queryParam("longitude", meetingPoint.longitude)
                .queryParam("daily", "weather_code,precipitation_probability_max,temperature_2m_max")
                .queryParam("timezone", "auto")
                .queryParam("start_date", startDate.toLocalDate())
                .queryParam("end_date", startDate.toLocalDate())
                .build()
                .encode()
                .toUri()
            val response = restTemplate.getForObject(uri, JsonNode::class.java) ?: return null
            response.toWeatherData()
        } catch (exception: RestClientException) {
            logger.warn("Weather service is unavailable; continuing without a forecast", exception)
            null
        } catch (exception: IllegalArgumentException) {
            logger.warn("Weather service URL or response is invalid; continuing without a forecast", exception)
            null
        }
    }

    private fun JsonNode.toWeatherData(): WeatherData? {
        val daily = path("daily")
        val weatherCode = daily.path("weather_code").firstOrNull()?.takeIf(JsonNode::isNumber)?.asInt()
            ?: return null
        val precipitation = daily.path("precipitation_probability_max")
            .firstOrNull()
            ?.takeIf(JsonNode::isNumber)
            ?.asInt()
            ?: return null
        val temperature = daily.path("temperature_2m_max")
            .firstOrNull()
            ?.takeIf(JsonNode::isNumber)
            ?.asDouble()
            ?: return null

        val condition = conditionFor(weatherCode)
        return WeatherData(
            conditionType = condition,
            precipitationPredicted = condition in PRECIPITATION_CONDITIONS ||
                precipitation >= PRECIPITATION_WARNING_THRESHOLD_PERCENT,
            temperatureValue = temperature,
            temperatureUnit = path("daily_units").path("temperature_2m_max").asText("C")
        )
    }

    private fun conditionFor(weatherCode: Int): String = when (weatherCode) {
        0 -> "CLEAR"
        1, 2, 3 -> "CLOUDY"
        45, 48 -> "FOG"
        in 51..57 -> "DRIZZLE"
        in 61..67, in 80..82 -> "RAIN"
        in 71..77, 85, 86 -> "SNOW"
        in 95..99 -> "THUNDERSTORM"
        else -> "UNKNOWN"
    }

    private companion object {
        val PRECIPITATION_CONDITIONS = setOf("DRIZZLE", "RAIN", "SNOW", "THUNDERSTORM")
        const val PRECIPITATION_WARNING_THRESHOLD_PERCENT = 50
        val logger = LoggerFactory.getLogger(OpenMeteoWeatherService::class.java)
    }
}
