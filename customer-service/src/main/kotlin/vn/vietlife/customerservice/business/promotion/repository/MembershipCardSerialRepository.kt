package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.projection.MembershipSerialProjection
import vn.vietlife.customerservice.business.promotion.dto.request.SearchCardSerialRequest
import vn.vietlife.customerservice.business.promotion.entity.MembershipSerial
import vn.vietlife.customerservice.business.promotion.entity.MembershipSerialStatus
import java.util.*

interface MembershipCardSerialRepository : JpaRepository<MembershipSerial, UUID> {

    @Query(
        """
        select  ms.id AS id,
                ms.serial AS serial,
                p.full_name AS customerName,
                p.code AS customerCode,
                p.phone_number AS customerPhone,
                ms.issue_date AS issueDate,
                ms.version AS version,
                ms.membership_id AS membershipId,
                ms.membership_publish_id AS membershipPublishId
        FROM hms.membership_serial ms
                 LEFT JOIN hms.membership_card mc ON mc.id = ms.card_type_id AND mc.is_active = true AND mc.is_deleted = false
                 LEFT JOIN hms.patient p ON p.id = ms.customer_id
        WHERE (COALESCE(:#{#search.membershipId}, NULL) IS NULL OR ms.membership_id = :#{#search.membershipId})
        AND (COALESCE(:#{#search.serial}, NULL) IS NULL OR LOWER(UNACCENT(ms.serial)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.serial}, '%')))
        AND (COALESCE(:#{#search.customerId}, NULL) IS NULL OR ms.customer_id = :#{#search.customerId})
        ORDER BY mc.version
    """, nativeQuery = true
    )
    fun search(search: SearchCardSerialRequest, pageable: Pageable): Page<MembershipSerialProjection>

    fun findByIdAndIsDeleted(id: UUID, isDeleted: Boolean = false): MembershipSerial?

    fun findAllByMembershipIdAndStatusNot(
        membershipId: UUID,
        status: MembershipSerialStatus,
    ): MutableList<MembershipSerial>
}