package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.entity.PharmaPriceRate
import java.math.BigDecimal

interface PharmaPriceRateRepository : JpaRepository<PharmaPriceRate, Long> {
    @Query(
        """
        select ppr
        from PharmaPriceRate ppr
        where ppr.pharmaType = :pharmaType
        and (coalesce(:pharmaGroup,null) is null or ppr.pharmaGroup = :pharmaGroup )
    """
    )
    fun findByPharmaTypeAndPharmaGroup(pharmaType: Long, pharmaGroup: Long?): MutableList<PharmaPriceRate>

    @Query(
        """
       select ppr
       from Pharma p
            left join PharmaPriceRate ppr on p.pharmaType = ppr.pharmaType and (p.pharmaGroup = ppr.pharmaGroup or (ppr.pharmaGroup is null and p.pharmaGroup is null))
       where (coalesce(ppr.minPrice,null) is null or ppr.minPrice < :price ) 
       and (coalesce(ppr.maxPrice,null) is null or ppr.maxPrice > :price)
       and p.id = :pharmaId
    """
    )
    fun findByPharmaId(pharmaId: Long, price: BigDecimal): PharmaPriceRate?
}