package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.MembershipCard
import vn.vietlife.customerservice.business.promotion.entity.MembershipSerial
import vn.vietlife.customerservice.business.promotion.entity.MembershipSerialStatus
import java.io.Serializable
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.MembershipSerial}
 */
data class MembershipSerialResponse(
    var id: UUID? = null,
    var cardTypeId: UUID? = null,
    var serial: String? = null,
    var customerId: UUID? = null,
    var issueDate: LocalDate? = null,
    var expireDate: LocalDate? = null,
    var status: MembershipSerialStatus? = null,
    var docNum: String? = null,
    var issuedDate: LocalDateTime? = null,

    var version: Int? = null,
) : Serializable {
    constructor(serial: MembershipSerial, card: MembershipCard) : this(
        id = serial.id,
        cardTypeId = serial.membershipPublishId,
        serial = serial.serial,
        customerId = serial.customerId,
        issueDate = serial.issueDate,
        expireDate = serial.expireDate,
        status = serial.status
    )
}