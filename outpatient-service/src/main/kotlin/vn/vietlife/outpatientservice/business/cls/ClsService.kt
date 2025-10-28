package vn.vietlife.outpatientservice.business.cls

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.outpatientservice.business.event.*
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.dto.response.ServiceFeignResponse

@Service
class ClsService(
    val registerServiceService: RegisterServiceService,
    val modelMapper: ModelMapper,
    val adminClient: AdminClient,
    val eventPublisher: ApplicationEventPublisher,
    val i18n: I18n
) {
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async
    fun onClsServicePaymentCompleted(event: RegisterServicePaymentCompletedEvent) {
        val registerServices = registerServiceService.findAllById(event.registerServiceIds)
        val serviceIds = registerServices.mapNotNull { it.serviceId }.toSet()
        val services = registerServiceService.validateByServiceIdIn(serviceIds)
        val serviceMap = services.associateBy(ServiceFeignResponse::id)

        val serviceGroupIds =
            services.map { it.serviceGroupId!! }.toSet()
        val serviceGroups = registerServiceService.validateByServiceGroupIdIn(serviceGroupIds)
        val serviceGroupCodeMap = serviceGroups.associate { it.id to it.code }
        val serviceGroupTypeMap = serviceGroups.associate { it.id to it.typeCode }
        val prescribedServices = registerServices.map {
            modelMapper.map(it, PrescribedService::class.java).apply {
                registerServiceId = it.id
                serviceTypeCode = serviceGroupTypeMap[it.serviceGroupId]
                serviceGroupCode = serviceGroupCodeMap[it.serviceGroupId]
                val service = serviceMap[it.serviceId]!!
                testParameter = service.testParameter!!
                separatePrint = service.separatePrint!!
                serviceCode = serviceMap[it.serviceId]?.code
            }
        }

        //CLS -> XN
        prescribedServices.filter {
            serviceGroupTypeMap[it.serviceGroupId] == ServiceType.XN.code
        }.takeIf {
            it.isNotEmpty()
        }?.let {
            eventPublisher.publishEvent(LabPrescribedServiceEvent(it))
        }

//CLS -> Radiology (Chuan Doan Hinh ANH)
//        clsPrescribedServices.filter {
//            serviceGroupTypeMap[it.serviceGroupId] == ServiceType.CDHA.code
//        }.takeIf {
//            it.isNotEmpty()
//        }?.let {
//            eventPublisher.publishEvent(RadiologyPrescribedServiceEvent(it))
//        }

    }
}