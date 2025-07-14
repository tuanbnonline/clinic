package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.projection.MembershipSerialProjection
import vn.vietlife.customerservice.business.promotion.dto.request.SearchCardSerialRequest
import vn.vietlife.customerservice.business.promotion.entity.MembershipSerial

interface MembershipCardSerialRepository : JpaRepository<MembershipSerial, Long> {

    @Query(
        """
        select  ms.id as id,
                ms.serial as serial,
                p.full_name as customerName,
                p.code as customerCode,
                p.phone_number as customerPhone,
                ms.issue_date as issueDate,
                ms.version as version
        from membership_serial ms
                 left join membership_card mc on mc.id = ms.card_type_id and mc.is_active = true and mc.is_deleted = false
                 left join his_patient p on p.id = ms.customer_id
        where (coalesce(:#{#search.cardCode},null) is null or mc.code = :#{#search.cardCode})
        and (coalesce(:#{#search.serial},null) is null or lower(ms.serial) like concat('%', lower(:#{#search.serial}),'%') )
        and (coalesce(:#{#search.customerId},null) is null or ms.customer_id = :#{#search.customerId} )
        order by mc.version
    """, nativeQuery = true
    )
    fun search(search: SearchCardSerialRequest, pageable: Pageable): Page<MembershipSerialProjection>

    fun findByIdAndIsDeleted(id: Long, isDeleted: Boolean = false): MembershipSerial?
    fun existsByCardTypeIdInAndIsDeleted(cardTypeIds: List<Long>, isDeleted: Boolean = false): Boolean
}