package vn.vietlife.outpatientservice.business.radiology

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import vn.vietlife.outpatientservice.business.event.RadPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.lis.entity.PathologyServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.radiology.entity.RadiologyServiceResult

@Service
class RadiologyService(
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val radiologyServiceResultRepository: RadiologyServiceResultRepository,
    val modelMapper: ModelMapper
) {
    fun onRadiologyPrescribedServiceEvent(event: RadPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices

        val prescribedServiceGroupMap = prescribedServices.groupBy { it.registerOrderId!! }
        prescribedServiceGroupMap.map { (registerOrderId, group) ->
            val prescribedService = group.first()
            ServiceResultHeader().apply {
                this@apply.registerOrderId = registerOrderId
                serviceGroupId = prescribedService.serviceGroupId
                registerOrderNumber = prescribedService.registerOrderNumber
                deptOrder = prescribedService.deptOrder
                status = ClsServiceResultHeaderStatus.DRAFT
            }
        }.let {
            clsServiceResultHeaderService.saveAll(it)
        }

        prescribedServices.map {
            modelMapper.map(it, RadiologyServiceResult::class.java).apply {
                registerServiceId = it.registerServiceId
            }
        }.also {
//            clsServiceResultHeaderService.saveAll(it)
        }

    }

}

