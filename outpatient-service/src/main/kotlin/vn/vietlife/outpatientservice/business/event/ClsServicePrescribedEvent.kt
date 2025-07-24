package vn.vietlife.outpatientservice.business.event

import org.springframework.context.ApplicationEvent

class CytologyPrescribedServiceEvent(
    source: Any,
    prescribedServices: List<ClsPrescribedService>
) : ApplicationEvent(source)
