package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.entity.PharmaPriceRate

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
}