package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.core.constant.customer.VoucherStatus
import java.util.*

interface VoucherProjection {
    fun getId(): UUID?
    fun getType(): UUID?
    fun getTypeName(): String?
    fun getCode(): String?
    fun getName(): String?
    fun getQuantity(): Int?
    fun getStatus(): VoucherStatus?
}