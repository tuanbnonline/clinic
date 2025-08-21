package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.entity.PharmaPriceRate
import java.math.BigDecimal
import java.util.*

interface PharmaPriceRateRepository : JpaRepository<PharmaPriceRate, UUID> {
    @Query(
        """
        SELECT ppr
        FROM PharmaPriceRate ppr
        WHERE ppr.pharmaType = :pharmaType
        AND (COALESCE(:pharmaGroup,null) IS NULL OR ppr.pharmaGroup = :pharmaGroup )
    """
    )
    fun findByPharmaTypeAndPharmaGroup(pharmaType: UUID, pharmaGroup: UUID?): MutableList<PharmaPriceRate>

    @Query(
        """
       SELECT ppr
       FROM Pharma p
            LEFT JOIN PharmaPriceRate ppr ON p.pharmaType = ppr.pharmaType AND (p.pharmaGroup = ppr.pharmaGroup OR (ppr.pharmaGroup IS NULL AND p.pharmaGroup is null))
       WHERE (COALESCE(ppr.minPrice,null) IS NULL OR ppr.minPrice < :price ) 
       AND (COALESCE(ppr.maxPrice,null) IS NULL OR ppr.maxPrice > :price)
       AND p.id = :pharmaId
    """
    )
    fun findByPharmaId(pharmaId: UUID, price: BigDecimal): PharmaPriceRate?
}