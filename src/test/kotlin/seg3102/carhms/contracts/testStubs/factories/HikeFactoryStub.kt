package seg3102.carhms.contracts.testStubs.factories

import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.factories.HikeFactory
import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSpecification
import java.util.UUID

class HikeFactoryStub : HikeFactory {
    override fun create(specification: HikeSpecification) = with(specification) {
        Hike(UUID.randomUUID(), creatorId, trailId, title, description, capacity, difficulty, schedule, meetingPoint)
    }
}
