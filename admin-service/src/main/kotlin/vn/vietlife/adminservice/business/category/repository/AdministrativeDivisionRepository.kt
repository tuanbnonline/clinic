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
        SELECT e.*
        FROM system.sys_administrative_division e
        WHERE (COALESCE(:#{#searchModel.keyword}, NULL) IS NULL OR 
                (
                    UNACCENT(e.full_name) ILIKE CONCAT('%',UNACCENT(:#{#searchModel.keyword}), '%')
                OR UNACCENT(e.short_name) ILIKE CONCAT('%',UNACCENT(:#{#searchModel.keyword}), '%')
               )  
        )
    """,
        nativeQuery = true
    )
    fun search(searchModel: AdministrativeDivisionSearchModel, pageable: Pageable): Page<AdministrativeDivision>
}