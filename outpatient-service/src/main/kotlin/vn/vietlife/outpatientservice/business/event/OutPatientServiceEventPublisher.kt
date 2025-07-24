package vn.vietlife.outpatientservice.business.event

import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component


@Component
class OutPatientServiceEventPublisher(
    private val applicationEventPublisher: ApplicationEventPublisher
) {
    fun publishGynServicePrescribedEvent(event: Any) {
        applicationEventPublisher.publishEvent(event)
    }
}