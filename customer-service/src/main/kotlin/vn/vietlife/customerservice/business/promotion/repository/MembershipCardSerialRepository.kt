package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.customer.MembershipSerialStatus
import vn.vietlife.customerservice.business.promotion.dto.projection.MembershipSerialProjection
import vn.vietlife.customerservice.business.promotion.dto.request.SearchCardSerialRequest
import vn.vietlife.customerservice.business.promotion.entity.MembershipSerial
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
                mc.code as membershipCode,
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
                mc.code as membershipCode,
                ms.membership_publish_id as membershipPublishId,
                mcm.is_main_customer as isMain,
                relation.name as relationName
        from hms.membership_serial ms
                left join hms.membership_publish mp on ms.membership_publish_id = mp.id 
                 left join hms.membership_card mc on mc.id = mp.membership_id and mc.is_active = true and mc.is_deleted = false
                 left join hms.patient p on p.id = ms.customer_id
                 left join hms.membership_card_member mcm on ms.id = mcm.membership_card_serial_id and mcm.is_deleted = false
                 left join system.sys_category relation on relation.id = mcm.relation_id and relation.is_deleted = false
        where (coalesce(:#{#search.membershipId},null) is null or ms.membership_id = :#{#search.membershipId})
        and (coalesce(:#{#search.serial},null) is null or lower(ms.serial) like concat('%', lower(:#{#search.serial}),'%') )
        and (coalesce(:#{#search.customerId},null) is null or mcm.customer_id = :#{#search.customerId} ) 
        and (coalesce(:#{#search.membershipSerialId},null) is null or ms.id = :#{#search.membershipSerialId} )
    """, nativeQuery = true
    )
    fun searchWithMember(search: SearchCardSerialRequest, pageable: Pageable): Page<MembershipSerialProjection>


    @Query(
        """
        select  ms.id as id,
                ms.serial as serial,
                p.full_name as customerName,
                p.code as customerCode,
                ms.issue_date as issueDate,
                ms.membership_id as membershipId,
                mc.code as membershipCode,
                ms.membership_publish_id as membershipPublishId
        from hms.membership_serial ms
                left join hms.membership_publish mp on ms.membership_publish_id = mp.id 
                 left join hms.membership_card mc on mc.id = mp.membership_id and mc.is_active = true and mc.is_deleted = false
                 left join system.sys_category membershipType on mc.type = membershipType.id and membershipType.is_active = true and membershipType.is_deleted = false
                 left join hms.patient p on p.id = ms.customer_id
                 left join hms.membership_card_member mcm on ms.id = mcm.membership_card_serial_id and mcm.is_deleted = false
        where (coalesce(:#{#search.membershipId},null) is null or ms.membership_id = :#{#search.membershipId})
        and (coalesce(:#{#search.serial},null) is null or lower(ms.serial) like concat('%', lower(:#{#search.serial}),'%') )
        and (coalesce(:#{#search.customerId},null) is null or mcm.customer_id = :#{#search.customerId})
        and (coalesce(:#{#search.membershipSerialId},null) is null or ms.id = :#{#search.membershipSerialId} )
        and membershipType.code = :#{#closeMemberCode.code}
    """, nativeQuery = true
    )
    fun searchCloseMemberCard(
        search: SearchCardSerialRequest, pageable: Pageable,
        closeMemberCode: CategoryGroupCode = CategoryGroupCode.CLOSE_MEMBER
    ): Page<MembershipSerialProjection>

    fun findByIdAndIsDeleted(id: UUID, isDeleted: Boolean = false): MembershipSerial?

    fun findAllByMembershipIdAndStatusNot(
        membershipId: UUID,
        status: MembershipSerialStatus,
    ): MutableList<MembershipSerial>

    fun findBySerialAndStatus(serial: String, status: MembershipSerialStatus): MembershipSerial?


}