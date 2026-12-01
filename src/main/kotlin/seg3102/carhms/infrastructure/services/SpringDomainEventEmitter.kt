package seg3102.carhms.infrastructure.services

import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component
import seg3102.carhms.application.services.DomainEventEmitter
import seg3102.carhms.domain.common.DomainEvent

@Component
class SpringDomainEventEmitter(
    private val publisher: ApplicationEventPublisher,
) : DomainEventEmitter {

    override fun emit(event: DomainEvent) {
        publisher.publishEvent(event)
    }
}
