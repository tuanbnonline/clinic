package vn.vietlife.outpatientservice.business.register.service

import org.modelmapper.ModelMapper
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.outpatientservice.business.event.RegistrationServiceDeletedEvent
import vn.vietlife.outpatientservice.business.event.RegistrationServicePendingEvent
import vn.vietlife.utils.feign.common.ParaclinicalClient
import vn.vietlife.utils.feign.dto.request.paraclinical.PrescribedServiceFeignRequest
import vn.vietlife.utils.feign.dto.response.ServiceFeignResponse

@Service
class OutPatient2ParaclinicalService(
    val registerServiceService: RegisterServiceService,
    val paraclinicalClient: ParaclinicalClient,
    val modelMapper: ModelMapper
) {
    @TransactionalEventListener
    fun onRegistrationServicePendingEvent(event: RegistrationServicePendingEvent) {
        val registerServices = registerServiceService.findAllById(event.registerServiceIds)
        val serviceIds = registerServices.mapNotNull { it.serviceId }.toSet()
        val services = registerServiceService.validateByServiceIdIn(serviceIds)
        val serviceMap = services.associateBy(ServiceFeignResponse::id)

        val serviceGroupIds =
            services.map { it.serviceGroupId!! }.toSet()
        val serviceGroups = registerServiceService.validateByServiceGroupIdIn(serviceGroupIds)
        val serviceGroupCodeMap = serviceGroups.associate { it.id to it.code }
        val serviceGroupTypeMap = serviceGroups.associate { it.id to it.typeCode }
        registerServices.map {
            modelMapper.map(it, PrescribedServiceFeignRequest::class.java).apply {
                registerServiceId = it.id
                serviceTypeCode = serviceGroupTypeMap[it.serviceGroupId]
                serviceGroupCode = serviceGroupCodeMap[it.serviceGroupId]
                val service = serviceMap[it.serviceId]!!
                testParameter = if (service.isLis == true) service.testParameter else null
                separatePrint = service.separatePrint
                serviceCode = serviceMap[it.serviceId]?.code
                isSentOut = serviceMap[it.serviceId]?.isOutService
            }
        }.filter { it.serviceTypeCode == ServiceType.XN.name }
            .takeIf { it.isNotEmpty() }
            ?.let {
                paraclinicalClient.pushPrescribedService(it)
            }

    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async
    fun onRegistrationServiceDeletedEvent(event: RegistrationServiceDeletedEvent) {
        paraclinicalClient.deletePrescribedService(event.deletedParaclinicalService)
    }

}
