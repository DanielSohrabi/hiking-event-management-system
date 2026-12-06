package seg3102.carhms.adapters.services

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withServerError
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.web.client.RestTemplate
import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import java.time.LocalDateTime

class OpenMeteoWeatherServiceTest {

    @Test
    fun `maps Open-Meteo forecast into domain weather data`() {
        val restTemplate = RestTemplate()
        val server = MockRestServiceServer.bindTo(restTemplate).build()
        server.expect(requestTo(org.hamcrest.Matchers.containsString("weather_code")))
            .andRespond(
                withSuccess(
                    """
                    {
                      "daily": {
                        "weather_code": [61],
                        "precipitation_probability_max": [80],
                        "temperature_2m_max": [12.5]
                      },
                      "daily_units": {
                        "temperature_2m_max": "°C"
                      }
                    }
                    """.trimIndent(),
                    MediaType.APPLICATION_JSON
                )
            )
        val service = OpenMeteoWeatherService(restTemplate, "https://weather.test/forecast")

        val forecast = service.getForecast(
            MeetingPoint(45.4, -75.5),
            LocalDateTime.of(2026, 8, 1, 9, 0)
        )

        assertEquals("RAIN", forecast?.conditionType)
        assertEquals(true, forecast?.precipitationPredicted)
        assertEquals(12.5, forecast?.temperatureValue)
        assertEquals("°C", forecast?.temperatureUnit)
        server.verify()
    }

    @Test
    fun `marks precipitation for weather codes or probabilities at the warning threshold`() {
        val (clearBelowThreshold, clearBelowThresholdServer) = serviceWithForecast(weatherCode = 0, probability = 49)
        val (rainBelowThreshold, rainBelowThresholdServer) = serviceWithForecast(weatherCode = 61, probability = 10)
        val (clearAtThreshold, clearAtThresholdServer) = serviceWithForecast(weatherCode = 0, probability = 50)
        val meetingPoint = MeetingPoint(45.4, -75.5)
        val startDate = LocalDateTime.of(2026, 8, 1, 9, 0)

        assertEquals(false, clearBelowThreshold.getForecast(meetingPoint, startDate)?.precipitationPredicted)
        assertEquals(true, rainBelowThreshold.getForecast(meetingPoint, startDate)?.precipitationPredicted)
        assertEquals(true, clearAtThreshold.getForecast(meetingPoint, startDate)?.precipitationPredicted)

        clearBelowThresholdServer.verify()
        rainBelowThresholdServer.verify()
        clearAtThresholdServer.verify()
    }

    @Test
    fun `returns no forecast when the provider is unavailable`() {
        val restTemplate = RestTemplate()
        val server = MockRestServiceServer.bindTo(restTemplate).build()
        server.expect(requestTo(org.hamcrest.Matchers.containsString("weather_code")))
            .andRespond(withServerError())
        val service = OpenMeteoWeatherService(restTemplate, "https://weather.test/forecast")

        val forecast = service.getForecast(
            MeetingPoint(45.4, -75.5),
            LocalDateTime.of(2026, 8, 1, 9, 0)
        )

        assertNull(forecast)
        server.verify()
    }

    private fun serviceWithForecast(
        weatherCode: Int,
        probability: Int
    ): Pair<OpenMeteoWeatherService, MockRestServiceServer> {
        val restTemplate = RestTemplate()
        val server = MockRestServiceServer.bindTo(restTemplate).build()
        server.expect(requestTo(org.hamcrest.Matchers.containsString("weather_code")))
            .andRespond(
                withSuccess(
                    """
                    {
                      "daily": {
                        "weather_code": [$weatherCode],
                        "precipitation_probability_max": [$probability],
                        "temperature_2m_max": [12.5]
                      },
                      "daily_units": {
                        "temperature_2m_max": "°C"
                      }
                    }
                    """.trimIndent(),
                    MediaType.APPLICATION_JSON
                )
            )
        return OpenMeteoWeatherService(restTemplate, "https://weather.test/forecast") to server
    }
}
