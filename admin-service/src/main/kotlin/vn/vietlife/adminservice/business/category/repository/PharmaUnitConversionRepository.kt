package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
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


}