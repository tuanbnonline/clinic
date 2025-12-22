package vn.vietlife.utils.feign.dto.request.payment

import java.math.BigDecimal
import java.util.*

interface IInvoiceDetail {
    var id: UUID?
    var invoiceId: UUID?
    var itemId: UUID?
    var itemCode: String?
    var itemName: String?
    var unit: String?
    var quantity: Long?
    var price: BigDecimal?
    var amount: BigDecimal?
    var vatRate: BigDecimal?
    var vatAmount: BigDecimal?
    var discount: BigDecimal?
    var totalLineAmount: BigDecimal?
}