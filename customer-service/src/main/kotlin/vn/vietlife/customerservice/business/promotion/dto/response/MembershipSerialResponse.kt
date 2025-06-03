package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.MembershipCard
import vn.vietlife.customerservice.business.promotion.entity.MembershipSerial
import vn.vietlife.customerservice.business.promotion.entity.MembershipStatus
import java.io.Serializable
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.MembershipSerial}
 */
data class MembershipSerialResponse(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: String? = null,
    var id: Long? = null,
    var cardTypeId: Long? = null,
    var serial: String? = null,
    var customerId: Long? = null,
    var issueDate: LocalDate? = null,
    var expireDate: LocalDate? = null,
    var status: MembershipStatus? = null,
    var isDeleted: Boolean? = false,
    var docNum: String? = null,
    var issuedDate: LocalDateTime? = null,

    var version: Int? = null,
) : Serializable {
    constructor(serial: MembershipSerial, card: MembershipCard) : this(
        createdAt = serial.createdAt,
        createdBy = serial.createdBy,
        lastUpdatedAt = serial.lastUpdatedAt,
        lastUpdatedBy = serial.lastUpdatedBy,
        id = serial.id,
        cardTypeId = serial.cardTypeId,
        serial = serial.serial,
        customerId = serial.customerId,
        issueDate = serial.issueDate,
        expireDate = serial.expireDate,
        status = serial.status,
        isDeleted = serial.isDeleted,
        docNum = card.docNum,
        issuedDate = card.issuedDate,
        version = card.version,
    )
}