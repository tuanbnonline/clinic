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
        select  ms.id as id,
                ms.serial as serial,
                p.full_name as customerName,
                p.code as customerCode,
                p.phone_number as customerPhone,
                ms.issue_date as issueDate,
                mp.version as version,
                ms.membership_id as membershipId,
                ms.membership_publish_id as membershipPublishId
        from hms.membership_serial ms
                left join hms.membership_publish mp on ms.membership_publish_id = mp.id 
                 left join hms.membership_card mc on mc.id = mp.membership_id and mc.is_active = true and mc.is_deleted = false
                 left join hms.patient p on p.id = ms.customer_id
        where (coalesce(:#{#search.membershipId},null) is null or ms.membership_id = :#{#search.membershipId})
        and (coalesce(:#{#search.serial},null) is null or lower(ms.serial) like concat('%', lower(:#{#search.serial}),'%') )
        and (coalesce(:#{#search.customerId},null) is null or ms.customer_id = :#{#search.customerId} )
        and (coalesce(:#{#search.membershipSerialId},null) is null or ms.id = :#{#search.membershipSerialId} )
    """, nativeQuery = true
    )
    fun search(search: SearchCardSerialRequest, pageable: Pageable): Page<MembershipSerialProjection>

    fun findByIdAndIsDeleted(id: UUID, isDeleted: Boolean = false): MembershipSerial?

    fun findAllByMembershipIdAndStatusNot(
        membershipId: UUID,
        status: MembershipSerialStatus,
    ): MutableList<MembershipSerial>

    fun findBySerialAndStatus(serial: String, status: MembershipSerialStatus): MembershipSerial?
}