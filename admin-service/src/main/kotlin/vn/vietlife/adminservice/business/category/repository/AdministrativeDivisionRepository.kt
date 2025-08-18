package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.AdministrativeDivisionSearchModel
import vn.vietlife.adminservice.business.category.entity.AdministrativeDivision
import java.util.*

interface AdministrativeDivisionRepository : JpaRepository<AdministrativeDivision, UUID> {


    @Query(
        """
        select e.*
        from  sysytem.sys_administrative_division e
        where (coalesce(:#{#searchModel.keyword},null) is null or 
                (
                    unaccent(e.full_name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%')
                or unaccent(e.short_name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%')
               )  
        )
    """,
        nativeQuery = true
    )
    fun search(searchModel: AdministrativeDivisionSearchModel, pageable: Pageable): Page<AdministrativeDivision>
}