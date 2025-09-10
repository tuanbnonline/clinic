package vn.vietlife.outpatientservice.business.cls_lis

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.event.EventListener
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.event.Cls2LisEvent
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenService
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenTestService
import vn.vietlife.outpatientservice.business.register.service.RegisterOrderService
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.utils.feign.LisClient

class Cls2LisDTO(
    val order: Any,
    val orderDetails: Any,
    val specimen: Any,
    val specimenTests: Any
)

@Service
class ClsLisService(
    val lisClient: LisClient,
    val registerOrderService: RegisterOrderService,
    val registerServiceService: RegisterServiceService,
    val labSpecimenService: LabSpecimenService,
    val labSpecimenTestService: LabSpecimenTestService,
    val objectMapper: ObjectMapper
) {
    val logger: Logger = LoggerFactory.getLogger(ClsLisService::class.java)


    @EventListener
    @Async
    fun onCls2LisEvent(event: Cls2LisEvent) {
        val sid = event.sid
        val specimen = labSpecimenService.findBySid(sid)
        val specimenTests = labSpecimenTestService.findAllBySid(sid)
        val order = registerOrderService.findById(specimen.registerOrderId!!)
        val orderDetails = registerServiceService.findAllByRegisterOrderId(specimen.registerOrderId!!)
        try {
            val json = objectMapper.writeValueAsString(
                Cls2LisDTO(
                    order = order,
                    orderDetails = orderDetails,
                    specimen = specimen,
                    specimenTests = specimenTests
                )
            )
            lisClient.sendHis2Lis(json)
        } catch (e: Exception) {
            logger.error(e.message, e)
        }
    }
}