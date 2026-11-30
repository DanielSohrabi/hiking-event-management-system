package seg3102.carhms.infrastructure.jpa.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "weather_forecasts")
class WeatherForecastJpaEntity(
    @Id var id: UUID,
    @Column(name = "trail_id", nullable = false) var trailId: UUID,
    @Column(name = "forecast_date", nullable = false) var forecastDate: LocalDate,
    @Column(name = "retrieved_date", nullable = false) var retrievedDate: LocalDate,
    @Column(name = "condition_type", nullable = false) var conditionType: String,
    @Column(name = "precipitation_predicted", nullable = false) var precipitationPredicted: Boolean,
    @Column(name = "temperature_value", nullable = false) var temperatureValue: Double,
    @Column(name = "temperature_unit", nullable = false) var temperatureUnit: String
)
