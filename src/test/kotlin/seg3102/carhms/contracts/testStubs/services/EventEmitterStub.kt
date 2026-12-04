package seg3102.carhms.contracts.testStubs.services

import seg3102.carhms.application.services.DomainEventEmitter
import seg3102.carhms.domain.common.DomainEvent

class EventEmitterStub : DomainEventEmitter {
    val events = mutableListOf<DomainEvent>()
    var eventHandler: (DomainEvent) -> Unit = {}

    override fun emit(event: DomainEvent) {
        events.add(event)
        eventHandler(event)
    }
}
