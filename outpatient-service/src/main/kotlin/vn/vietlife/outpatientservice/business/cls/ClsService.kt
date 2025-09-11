package vn.vietlife.outpatientservice.business.cls

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.outpatientservice.business.event.ClsPrescribedService
import vn.vietlife.outpatientservice.business.event.ClsServicePaymentCompletedEvent
import vn.vietlife.outpatientservice.business.event.LisPrescribedService
import vn.vietlife.outpatientservice.business.event.LisPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.event.RadiologyPrescribedServiceEvent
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
    fun onClsServicePaymentCompleted(event: ClsServicePaymentCompletedEvent) {
        val registerServices = registerServiceService.findAllById(event.registerServiceIds)
        val serviceIds = registerServices.mapNotNull { it.serviceId }
        val services = registerServiceService.validateByServiceIdIn(serviceIds)
        val serviceMap = services.associateBy(ServiceFeignResponse::id)

        val serviceGroupIds =
            services.map { it.serviceGroupId!! }.toSet().toList()
        val serviceGroups = registerServiceService.validateByServiceGroupIdIn(serviceGroupIds)
        val serviceGroupMap = serviceGroups.associateBy { it.id }
        val serviceGroupCodeMap = serviceGroups.associate { it.id to it.code }


        val serviceGroupTypeMap = serviceGroups.associate { it.id to it.typeCode }
        //CLS -> XN
        registerServices.filter {
            serviceGroupTypeMap[it.serviceGroupId] == ServiceType.XN.code
        }.map { registerService ->
            modelMapper.map(registerService, LisPrescribedService::class.java).apply {
                serviceGroupCode = serviceGroupCodeMap[registerService.serviceGroupId]
                testParameter = serviceMap[registerService.serviceId]?.testParameter!!
                serviceCode = serviceMap[registerService.serviceId]?.code
            }
        }.takeIf {
            it.isNotEmpty()
        }?.let {
            eventPublisher.publishEvent(LisPrescribedServiceEvent(it))
        }

//CLS -> Radiology (Chuan Doan Hinh ANH)
        registerServices.filter {
            serviceGroupTypeMap[it.serviceGroupId] == ServiceType.CDHA.code
        }.map { registerService ->
            modelMapper.map(registerService, ClsPrescribedService::class.java).apply {
                serviceGroupCode = serviceGroupCodeMap[registerService.serviceGroupId]
                testParameter = serviceMap[registerService.serviceId]?.testParameter!!
                registerServiceId = registerService.id
            }
        }.takeIf {
            it.isNotEmpty()
        }?.let {
            eventPublisher.publishEvent(RadiologyPrescribedServiceEvent(it))
        }

    }
}