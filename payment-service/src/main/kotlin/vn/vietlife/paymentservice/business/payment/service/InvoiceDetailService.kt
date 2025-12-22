package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceDetailModel
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponseDTO
import vn.vietlife.paymentservice.business.payment.entity.InvoiceDetail
import vn.vietlife.paymentservice.business.payment.repository.InvoiceDetailRepository
import vn.vietlife.utils.feign.common.AdminClient
import java.math.BigDecimal
import java.util.*

@Service
class InvoiceDetailService(
    private val invoiceDetailRepository: InvoiceDetailRepository,
    private val adminClient: AdminClient,
) {

    fun createAllWhenPayment(listRegisterService: List<RegisterServiceResponseDTO>?, invoiceHeaderId: UUID?): List<InvoiceDetail> {
        val lstInvoiceDetail = listRegisterService?.map { dto ->
            val sysService = dto.sId?.let { adminClient.getServiceById(it).data }
            InvoiceDetail().apply {
                id = null
                invoiceId = invoiceHeaderId
                itemId = dto.sId
                itemCode = sysService?.code
                itemName = sysService?.name
                unit = null
                quantity = dto.quantity
                price = dto.price
                amount = (dto.price ?: BigDecimal.ZERO)
                    .multiply(BigDecimal(dto.quantity ?: 0))
                vatRate = null
                vatAmount = null
                discount = dto.discount
                totalLineAmount = (amount ?: BigDecimal.ZERO)
                    .add(vatAmount ?: BigDecimal.ZERO)
                    .subtract(discount ?: BigDecimal.ZERO)
            }
        } ?: emptyList()
        invoiceDetailRepository.saveAll(lstInvoiceDetail)

        return lstInvoiceDetail
    }

    fun createAllByFee(listFeeDetail: List<InvoiceDetailModel>?, invoiceHeaderId: UUID?): List<InvoiceDetail> {
        val lstInvoiceDetail = listFeeDetail?.map { dto ->
            val sysService = dto.serviceId?.let { adminClient.getServiceById(it).data }
            InvoiceDetail().apply {
                id = null
                invoiceId = invoiceHeaderId
                itemId = dto.serviceId
                itemCode = sysService?.code
                itemName = sysService?.name
                unit = null
                quantity = dto.quantity
                price = dto.price
                amount = (dto.price ?: BigDecimal.ZERO)
                    .multiply(BigDecimal(dto.quantity ?: 0))
                vatRate = BigDecimal.ZERO
                vatAmount = BigDecimal.ZERO
                discount = dto.discount ?: BigDecimal.ZERO
                totalLineAmount = (amount ?: BigDecimal.ZERO)
                    .add(vatAmount ?: BigDecimal.ZERO)
                    .subtract(discount ?: BigDecimal.ZERO)
            }
        } ?: emptyList()
        invoiceDetailRepository.saveAll(lstInvoiceDetail)

        return lstInvoiceDetail
    }

    fun createAllByFeePharma(listFeeDetail: List<InvoiceDetailModel>?, invoiceHeaderId: UUID?): List<InvoiceDetail> {
        val lstInvoiceDetail = listFeeDetail?.map { dto ->
            InvoiceDetail().apply {
                id = null
                invoiceId = invoiceHeaderId
                itemId = dto.serviceId
                itemCode = dto.serviceCode
                itemName = dto.serviceName
                unit = null
                quantity = dto.quantity
                price = dto.price
                amount = (dto.price ?: BigDecimal.ZERO)
                    .multiply(BigDecimal(dto.quantity ?: 0))
                vatRate = BigDecimal.ZERO
                vatAmount = BigDecimal.ZERO
                discount = dto.discount ?: BigDecimal.ZERO
                totalLineAmount = (amount ?: BigDecimal.ZERO)
                    .add(vatAmount ?: BigDecimal.ZERO)
                    .subtract(discount ?: BigDecimal.ZERO)
            }
        } ?: emptyList()
        invoiceDetailRepository.saveAll(lstInvoiceDetail)

        return lstInvoiceDetail
    }


}