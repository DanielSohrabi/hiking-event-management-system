package seg3102.carhms.adapters.repositories.converters

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.ReportingPolicy
import seg3102.carhms.domain.notificationsystem.entities.Notification
import seg3102.carhms.domain.weathermanagement.entities.Temperature
import seg3102.carhms.domain.weathermanagement.entities.WeatherCondition
import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import seg3102.carhms.infrastructure.jpa.entities.NotificationJpaEntity
import seg3102.carhms.infrastructure.jpa.entities.WeatherForecastJpaEntity

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
interface NotificationJpaConverter {
    @Mapping(target = "subject", source = "content.subject")
    @Mapping(target = "body", source = "content.body")
    @Mapping(target = "includesWeatherWarning", source = "content.includesWeatherWarning")
    @Mapping(target = "type", source = "type.type")
    fun toJpa(notification: Notification): NotificationJpaEntity
}

@Mapper(
    componentModel = "spring",
    imports = [Temperature::class, WeatherCondition::class],
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
interface WeatherForecastJpaConverter {
    @Mapping(target = "conditionType", source = "condition.conditionType")
    @Mapping(target = "precipitationPredicted", source = "condition.precipitationPredicted")
    @Mapping(target = "temperatureValue", source = "temperature.value")
    @Mapping(target = "temperatureUnit", source = "temperature.unit")
    fun toJpa(forecast: WeatherForecast): WeatherForecastJpaEntity

    @Mapping(
        target = "condition",
        expression = "java(new WeatherCondition(entity.getConditionType(), entity.getPrecipitationPredicted()))"
    )
    @Mapping(
        target = "temperature",
        expression = "java(new Temperature(entity.getTemperatureValue(), entity.getTemperatureUnit()))"
    )
    fun toModel(entity: WeatherForecastJpaEntity): WeatherForecast
}
