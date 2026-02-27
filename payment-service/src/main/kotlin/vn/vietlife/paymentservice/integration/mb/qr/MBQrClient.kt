package vn.vietlife.paymentservice.integration.mb.qr

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import vn.vietlife.paymentservice.business.merchant.dto.request.CreateQRRequest
import vn.vietlife.paymentservice.business.merchant.dto.request.RefundQRRequest
import vn.vietlife.paymentservice.business.merchant.dto.response.CreateQRResponse
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.paymentservice.integration.bank.qr.BankQrClient
import vn.vietlife.paymentservice.integration.mb.auth.MBTokenProvider
import vn.vietlife.paymentservice.integration.mb.client.MBFeignClient
import vn.vietlife.paymentservice.integration.mb.config.MBProperties
import vn.vietlife.paymentservice.integration.mb.dto.request.MBCreateQRFeignRequest
import java.time.format.DateTimeFormatter

@Component
@Qualifier("mbQr")
class MBQrClient(
    private val mbFeignClient: MBFeignClient,
    private val tokenProvider: MBTokenProvider,
    private val props: MBProperties,
) : BankQrClient {
    //Active duration theo đơn vị phút, quy định MB
    private val activeDuration = 2L

    private val terminalId = "VIETLIFE19"

    override fun getBankType(): BankType = BankType.MB

    override fun createQr(request: CreateQRRequest): CreateQRResponse {

        val mbCreateQRRequest = MBCreateQRFeignRequest(
            activeDuration = activeDuration,
            terminalID = request.terminalId ?: terminalId,
            transactionAmount = request.transactionAmount,
            referenceLabelTime = request.referenceLabelTime?.format(DateTimeFormatter.ofPattern("yyMMddHHmmSS")),
            referenceLabelCode = request.referenceLabelCode,
            isUpdate = if (request.isUpdate) 1 else 0,
        )

        if (mbCreateQRRequest.qrcodeType in mutableListOf(3, 4)) {
            if (mbCreateQRRequest.referenceLabelCode == null) {
                throw RuntimeException("Mã đơn hàng không được để trống")
            }
            if (mbCreateQRRequest.referenceLabelTime == null) {
                throw RuntimeException("Thời gian cho đơn hàng mua sản phẩm không được để trống")
            }
        }

        val response = mbFeignClient.createQr(
            authorization = tokenProvider.getToken(),
            secretKey = props.secretKey,
            clientMessageId = request.clientMessageId,
            username = props.username,
            request = mbCreateQRRequest,
        )
        return CreateQRResponse(
            accountQR = response.data?.accountQR,
            qrCode = response.data?.qrcode!!,
            activeDuration = activeDuration * 60,
            expireAt = request.referenceLabelTime?.plusMinutes(activeDuration),
            referenceLabelCode = request.referenceLabelCode!!
        )
    }

    override fun refundQr(request: RefundQRRequest): CreateQRResponse {
        TODO("Not yet implemented")
    }
}
