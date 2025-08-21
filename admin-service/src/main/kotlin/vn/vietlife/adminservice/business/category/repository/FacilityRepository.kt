package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.FacilityDTO
import vn.vietlife.adminservice.business.category.entity.Facility

@Repository
interface FacilityRepository : ICategoryHasCodeRepository<Facility> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.FacilityDTO(
            c,c1.name,c2.name, c3.name,c4.name,c5.name
        )
        FROM Facility c
            LEFT JOIN Category c1 ON c.specialityFacilityId = c1.id AND c1.isDeleted = false AND c1.isActive = true
            LEFT JOIN Category c2 ON c.typeFacilityId = c2.id AND c2.isDeleted = false AND c2.isActive = true
            LEFT JOIN Category c3 ON c.groupFacilityId = c3.id AND c3.isDeleted = false AND c3.isActive = true
            LEFT JOIN Category c4 ON c.areaId = c4.id AND c4.isDeleted = false AND c4.isActive = true
            LEFT JOIN Category c5 ON c.provinceId = c5.id AND c5.isDeleted = false AND c5.isActive = true
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<FacilityDTO>
}