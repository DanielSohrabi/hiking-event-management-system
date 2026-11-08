package seg3102.carhms.application.services

import seg3102.carhms.domain.common.DomainEvent

interface DomainEventEmitter {
    fun emit(event: DomainEvent)
}
