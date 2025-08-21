package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.projection.PromotionRegisterTypeProjection
import vn.vietlife.customerservice.business.promotion.entity.PromotionRegisterType
import java.util.*

interface PromotionRegisterTypeRepository : JpaRepository<PromotionRegisterType, UUID> {
    fun deleteAllByProgramId(programId: UUID)


    @Query(
        """
        SELECT pv.id AS id,
                register.name AS registerTypeName,
                register.id AS registerTypeId,
                 price.name AS priceTypeName,
                 price.id AS priceTypeId
        FROM hms.promotion_register_type pv
         LEFT JOIN system.sys_category register
                   ON register.id = pv.register_type AND register.is_deleted = false AND register.is_active = true
         LEFT JOIN system.sys_category price
                   ON price.id = pv.price_type AND price.is_deleted = false AND price.is_active = true
        WHERE pv.program_id = :programId
    """, nativeQuery = true
    )
    fun findByProgramId(programId: UUID): MutableList<PromotionRegisterTypeProjection>
}