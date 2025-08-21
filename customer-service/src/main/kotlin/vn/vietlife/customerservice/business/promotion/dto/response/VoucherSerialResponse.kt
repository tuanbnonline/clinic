package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.Voucher
import vn.vietlife.customerservice.business.promotion.entity.VoucherSerial
import java.io.Serializable
import java.time.LocalDateTime
import java.util.*

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.VoucherSerial}
 */
data class VoucherSerialResponse(
    var id: UUID? = null,
    var voucherId: UUID? = null,
    var serial: String? = null,
    var used: Boolean? = false,
    var customerId: UUID? = null,
    var refDoc: UUID? = null,
    var date: LocalDateTime? = null,
    var docNum: String? = null,
    var issuedDate: LocalDateTime? = null,

    var voucherVersion: Int? = null,
) : Serializable {
    constructor(voucherSerial: VoucherSerial, voucher: Voucher) : this(
        id = voucherSerial.id,
        voucherId = voucherSerial.voucherId,
        serial = voucherSerial.serial,
        used = voucherSerial.used,
        customerId = voucherSerial.customerId,
        refDoc = voucherSerial.refDoc,
        date = voucherSerial.date,
    )
}