package vn.vietlife.paymentservice.business.merchant.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.response.MerchantOrderUpdateResponse
import vn.vietlife.paymentservice.integration.mb.dto.request.MBBankMerchantOrderUpdateRequest

@Service
class MerchantOrderUpdateService(
) {
    fun updateOrder(request: MBBankMerchantOrderUpdateRequest): MerchantOrderUpdateResponse {
        //QR type 1 chú ý billNumber

        //QR type 2 chú ý consumerLabelTerm

        //QR type 4 chú ý referenceLabelCode

        return MerchantOrderUpdateResponse(
            resCode = "00",
            resDesc = "Giao dịch thành công"
        )

    }
}