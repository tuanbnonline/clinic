package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.AdministrativeDivisionSearchModel
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.AdministrativeDivision
import java.util.*

interface AdministrativeDivisionRepository : JpaRepository<AdministrativeDivision, UUID>,
    ICategoryRepository<AdministrativeDivision> {

    @Query(
        """
        select e.*
        from system.sys_administrative_division e
        where (coalesce(:#{#searchModel.keyword},null) is null or 
                (
                    unaccent(e.full_name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%')
                or unaccent(e.short_name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%')
               )  
        )
    """,
        nativeQuery = true
    )
    override fun searchCommon(
        searchModel: SearchModel,
        pageable: Pageable,
    ): Page<out AdministrativeDivision>

    @Query(
        """
        select e.*
        from system.sys_administrative_division e
        where (coalesce(:#{#searchModel.keyword},null) is null or 
                (
                    unaccent(e.full_name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%')
                or unaccent(e.short_name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%')
               ))
        and (e.type = any(cast(:#{#searchModel.typeNames} as system.administrative_division_type[])) )
        
    """,
        nativeQuery = true
    )
    fun search(searchModel: AdministrativeDivisionSearchModel, pageable: Pageable): Page<AdministrativeDivision>
}