package vn.vietlife.customerservice.business.saleline.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.customerservice.business.saleline.dto.projection.SaleLineLevelProjection
import vn.vietlife.customerservice.business.saleline.entity.SaleLineLevel
import java.util.UUID

interface SaleLineLevelRepository : JpaRepository<SaleLineLevel, UUID> {

    fun findByIdAndIsActiveAndIsDeleted(
        id: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): SaleLineLevel?


    @Query(
        """
        select sll.id
        from hms.sale_line_level sll
        where sll.is_active = true
          and sll.is_deleted = false
          and sll.level > :currentLevel
        order by sll.level asc
        limit 1
    """,
        nativeQuery = true
    )
    fun getLevelByCurrentLevelId(@Param("currentLevel") currentLevel: Int?): UUID?

    @Query(
        """
        select sll.level
        from hms.sale_line_level sll
        where sll.is_active = true
          and sll.is_deleted = false
          and sll.id = :id
    """,
        nativeQuery = true
    )
    fun getLevelById(@Param("id") id: UUID?): Int?

    @Query(
        """
        select sll.id
        from hms.sale_line_level sll
        where sll.is_active = true
          and sll.is_deleted = false
          and sll.level = :level
    """,
        nativeQuery = true
    )
    fun getLevelByLevel(@Param("level") level: Int?): UUID?

    @Query(
        """
        select sll.id,
               sll.level
        from hms.sale_line_level sll
        where sll.is_active = true
          and sll.is_deleted = false
        order by sll.level asc
    """,
        nativeQuery = true
    )
    fun getSaleLineLevelList(): List<SaleLineLevelProjection>

}