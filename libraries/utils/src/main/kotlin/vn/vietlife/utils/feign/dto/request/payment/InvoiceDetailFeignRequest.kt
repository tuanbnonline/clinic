package vn.vietlife.utils.feign.dto.request.payment

import java.math.BigDecimal
import java.util.*

data class InvoiceDetailFeignRequest(
    override var id: UUID? = null,
    override var invoiceId: UUID? = null,
    override var itemId: UUID? = null,
    override var itemCode: String? = null,
    override var itemName: String? = null,
    override var unit: String? = null,
    override var quantity: Long? = null,
    override var price: BigDecimal? = null,
    override var amount: BigDecimal? = null,
    override var vatRate: BigDecimal? = null,
    override var vatAmount: BigDecimal? = null,
    override var discount: BigDecimal? = null,
    override var totalLineAmount: BigDecimal? = null,
) : IInvoiceDetail
