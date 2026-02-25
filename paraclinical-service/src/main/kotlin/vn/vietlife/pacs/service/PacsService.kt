package vn.vietlife.pacs.service

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import vn.vietlife.pacs.dto.response.OrderResponse
import vn.vietlife.paraclinicalservice.business.entity.PacsResultEntity
import vn.vietlife.paraclinicalservice.business.repository.PacsResultRepository
import vn.vietlife.utils.feign.dto.request.pacs.OrderRequest
import vn.vietlife.utils.feign.dto.request.pacs.OrderRequestSendResult

@Service
class PacsService(
    private val pacsResultRepository: PacsResultRepository,
    private val objectMapper: ObjectMapper,
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    fun createOrder(request: OrderRequest): OrderResponse {
        logger.info("[PACS_ORDER]: $request")
        return OrderResponse(
            status = "CREATED",
            data = null,
            code = "SUCCESS",
        )
    }

    fun saveResultPacsToHis(request: OrderRequestSendResult) {
        try {
            val resultJson: JsonNode = objectMapper.valueToTree(request)
            val registerServicePacsCode = ((request.entry[1] as Map<*, *>)["resource"] as Map<*, *>)["id"] as String ?: ""
            val pacsResult = PacsResultEntity().apply {
                pacsCode = registerServicePacsCode
                result = resultJson
            }
            pacsResultRepository.save(pacsResult)
            logger.info("[save result Pacs To His] success: $request")
        } catch (e: Exception) {
            logger.warn("[save result Pacs To His] Error: ${e.message}", e)
            throw RuntimeException(e.message ?: "Invalid PACS result request", e)
        }
    }
}