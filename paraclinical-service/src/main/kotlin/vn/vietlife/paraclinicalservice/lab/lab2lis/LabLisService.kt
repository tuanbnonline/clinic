package vn.vietlife.paraclinicalservice.lab.lab2lis

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.event.EventListener
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.event.TransactionalEventListener
import vn.vietlife.paraclinicalservice.lab.event.Lab2LisEvent
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenTestRepository
import vn.vietlife.utils.feign.common.LisClient

class Lab2LisDTO(
//    val order: Any,
//    val orderDetails: Any,
    val specimens: Any,
    val specimenTests: Any
)

@Service
class ClsLisService(
    val lisClient: LisClient,
    val specimenService: SpecimenService,
    val specimenTestRepository: SpecimenTestRepository,
    val objectMapper: ObjectMapper
) {
    val logger: Logger = LoggerFactory.getLogger(ClsLisService::class.java)


    @TransactionalEventListener
    fun onCls2LisEvent(event: Lab2LisEvent) {
        val specimenTestIds = event.specimenTestIds
        val specimenTests = specimenTestRepository.findAllById(specimenTestIds)
        val specimens = specimenService.findAllBySidIn(specimenTests.map { it.sid!! }.toSet())
//        val order = registerOrderService.findById(specimen.registerOrderId!!)
//        val orderDetails = registerServiceService.findAllByRegisterOrderId(specimen.registerOrderId!!)
        try {
            val json = objectMapper.writeValueAsString(
                Lab2LisDTO(
//                    order = order,
//                    orderDetails = orderDetails,
                    specimens = specimens,
                    specimenTests = specimenTests
                )
            )
            lisClient.sendHis2Lis(json)
        } catch (e: Exception) {
            logger.error(e.message, e)
        }
    }
}