package vn.vietlife.outpatientservice.business.event

import org.springframework.context.ApplicationEvent


class CytologyPrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)


class PathologyPrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)
