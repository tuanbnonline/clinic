package vn.vietlife.pacs.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import vn.vietlife.pacs.dto.request.OrderRequest
import vn.vietlife.pacs.dto.response.OrderResponse
import java.time.format.DateTimeFormatter

@Service
class PacsService {

    val logger = LoggerFactory.getLogger(this::class.java)

    fun createOrder(request: OrderRequest) : OrderResponse {
        logger.info("[PACS_ORDER]: $request")
        return OrderResponse(
            status = "CREATED",
            data = null,
            code = "SUCCESS",
        )
    }

//    fun createOrder(request: OrderRequest): OrderResponse {
//        val mbCreateQRRequest = MBCreateQRFeignRequest(
//            terminalID = request.terminalId,
//            transactionAmount = request.transactionAmount,
//            referenceLabelTime = request.referenceLabelTime?.format(DateTimeFormatter.ofPattern("yyMMddHHmm")),
//            referenceLabelCode = request.referenceLabelCode,
//            isUpdate = if (request.isUpdate) 1 else 0,
//        )
//
//        if (mbCreateQRRequest.qrcodeType in mutableListOf(3, 4)) {
//            if (mbCreateQRRequest.referenceLabelCode == null) {
//                throw RuntimeException("Mã đơn hàng không được để trống")
//            }
//            if (mbCreateQRRequest.referenceLabelTime == null) {
//                throw RuntimeException("Thời gian cho đơn hàng mua sản phẩm không được để trống")
//            }
//        }
//
//        val response = mbFeignClient.createQr(
//            authorization = tokenProvider.getToken(),
//            secretKey = props.secretKey,
//            clientMessageId = request.clientMessageId,
//            username = props.username,
//            request = mbCreateQRRequest,
//        )
//        return CreateQRResponse(
//            accountQR = response.data?.accountQR,
//            qrCode = response.data?.qrcode!!,
//        )
//    }
}