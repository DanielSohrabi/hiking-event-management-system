package seg3102.carhms.adapters.factories

import org.springframework.stereotype.Component
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.factories.HikeFactory
import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSpecification
import java.util.UUID

@Component
class HikeDtoFactory : HikeFactory {
    override fun create(specification: HikeSpecification): Hike =
        Hike(
            UUID.randomUUID(),
            specification.creatorId,
            specification.trailId,
            specification.title,
            specification.description,
            specification.capacity,
            specification.difficulty,
            specification.schedule,
            specification.meetingPoint
        )
}
