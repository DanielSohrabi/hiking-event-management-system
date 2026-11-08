package seg3102.carhms.domain.hikemanagement.factories

import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSpecification

interface HikeFactory {
    fun create(specification: HikeSpecification): Hike
}
