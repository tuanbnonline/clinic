package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.Voucher
import vn.vietlife.customerservice.business.promotion.entity.VoucherSerial
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.VoucherSerial}
 */
data class VoucherSerialResponse(
    var id: Long? = null,
    var voucherId: Long? = null,
    var serial: String? = null,
    var used: Boolean? = false,
    var customerId: Long? = null,
    var refDoc: Long? = null,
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
        docNum = voucherSerial.docNum,
        issuedDate = voucherSerial.issuedDate,
        voucherVersion = voucher.version,
    )
}