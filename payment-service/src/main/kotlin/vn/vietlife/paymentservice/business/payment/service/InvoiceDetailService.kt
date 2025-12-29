package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceDetailModel
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponseDTO
import vn.vietlife.paymentservice.business.payment.entity.InvoiceDetail
import vn.vietlife.paymentservice.business.payment.repository.InvoiceDetailRepository
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.number.addMC
import vn.vietlife.utils.number.mulMC
import vn.vietlife.utils.number.subtractMC
import java.math.BigDecimal
import java.util.*

@Service
class InvoiceDetailService(
    private val invoiceDetailRepository: InvoiceDetailRepository,
    private val adminClient: AdminClient,
) {

    fun createAllWhenPayment(
        listRegisterService: List<RegisterServiceResponseDTO>?,
        invoiceHeaderId: UUID?,
    ): List<InvoiceDetail> {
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
        val invoiceDetails = listFeeDetail
            ?.map { dto ->

                val quantity = dto.quantity ?: 0
                val price = dto.price ?: BigDecimal.ZERO
                val discount = dto.discount ?: BigDecimal.ZERO

                val amount = price.mulMC(BigDecimal.valueOf(quantity))
                val vatRate = BigDecimal.ZERO
                val vatAmount = BigDecimal.ZERO

                val totalLineAmount = amount
                    .addMC(vatAmount)
                    .subtractMC(discount)

                InvoiceDetail().apply {
                    id = null
                    invoiceId = invoiceHeaderId

                    itemId = dto.itemId
                    itemCode = dto.itemCode
                    itemName = dto.itemName
                    unit = dto.unit

                    this.quantity = quantity
                    this.price = price
                    this.amount = amount

                    this.vatRate = vatRate
                    this.vatAmount = vatAmount

                    this.discount = discount
                    this.totalLineAmount = totalLineAmount
                }
            }
            ?: emptyList()
        invoiceDetailRepository.saveAll(invoiceDetails)
        return invoiceDetails
    }


}