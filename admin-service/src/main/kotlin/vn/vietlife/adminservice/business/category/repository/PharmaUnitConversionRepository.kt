package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.PharmaUnitConversion
import java.util.*

interface PharmaUnitConversionRepository : JpaRepository<PharmaUnitConversion, UUID> {
    fun existsByPharmaIdAndSourceUnit(pharmaId: UUID, sourceUnit: UUID): Boolean
    fun findAllByPharmaId(pharmaId: UUID): List<PharmaUnitConversion>

    @Query(
        """
        select coalesce(max(puc.level),0) 
        from PharmaUnitConversion puc
        where puc.pharmaId = :pharmaId
    """
    )
    fun getCurrentLevelPharmaId(pharmaId: UUID): Int

    fun findFirstByPharmaIdOrderByLevelDesc(pharmaId: UUID): PharmaUnitConversion?
    fun findFirstByPharmaIdAndLevel(pharmaId: UUID, level: Int): PharmaUnitConversion?

    @Query(
        """
            WITH RECURSIVE path_cte AS
             (SELECT *
                FROM system.sys_pharma_unit_conversion c1
                WHERE c1.source_unit = :sourceUnit
                  and c1.pharma_id = :pharmaId
                UNION ALL
                SELECT c2.*
                FROM system.sys_pharma_unit_conversion c2
                         JOIN path_cte p
                              ON c2.source_unit = p.destination_unit and c2.pharma_id = p.pharma_id)
            SELECT *
            FROM path_cte where destination_unit is not null
        """,
        nativeQuery = true,
    )
    fun getAllUnitConversionFormSourceToDestination(
        pharmaId: UUID,
        sourceUnit: UUID,
        destinationUnit: UUID? = null,
    ): List<PharmaUnitConversion>

    @Query(
        """
        select unit
        from PharmaUnitConversion p
            left join Category unit on p.sourceUnit = unit.id and unit.isDeleted = false
        where p.pharmaId = :pharmaId
        order by p.level asc
    """
    )
    fun getAllPharmaSourceUnits(pharmaId: UUID): List<Category>



}