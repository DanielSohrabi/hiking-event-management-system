package seg3102.carhms.infrastructure.jpa.dao

import org.springframework.data.repository.CrudRepository
import seg3102.carhms.infrastructure.jpa.entities.WeatherForecastJpaEntity
import java.util.UUID

interface WeatherForecastJpaRepository : CrudRepository<WeatherForecastJpaEntity, UUID>
