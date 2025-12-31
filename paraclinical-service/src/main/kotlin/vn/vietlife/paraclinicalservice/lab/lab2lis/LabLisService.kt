package vn.vietlife.paraclinicalservice.lab.lab2lis

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.event.EventListener
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import vn.vietlife.paraclinicalservice.lab.event.Lab2LisEvent
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenTestService
import vn.vietlife.utils.feign.common.LisClient

class Lab2LisDTO(
//    val order: Any,
//    val orderDetails: Any,
    val specimen: Any,
    val specimenTests: Any
)

@Service
class ClsLisService(
    val lisClient: LisClient,
//    val registerOrderService: RegisterOrderService,
//    val registerServiceService: RegisterServiceService,
    val specimenService: SpecimenService,
    val labSpecimenTestService: SpecimenTestService,
    val objectMapper: ObjectMapper
) {
    val logger: Logger = LoggerFactory.getLogger(ClsLisService::class.java)


    @EventListener
    @Async
    fun onCls2LisEvent(event: Lab2LisEvent) {
        val sid = event.sid
        val specimen = specimenService.findBySid(sid)
        val specimenTests = labSpecimenTestService.findAllBySid(sid)
//        val order = registerOrderService.findById(specimen.registerOrderId!!)
//        val orderDetails = registerServiceService.findAllByRegisterOrderId(specimen.registerOrderId!!)
        try {
            val json = objectMapper.writeValueAsString(
                Lab2LisDTO(
//                    order = order,
//                    orderDetails = orderDetails,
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