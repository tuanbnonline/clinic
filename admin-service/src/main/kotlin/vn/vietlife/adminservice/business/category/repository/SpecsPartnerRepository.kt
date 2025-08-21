package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.SpecsPartnerDTO
import vn.vietlife.adminservice.business.category.entity.SpecsPartner

@Repository
interface SpecsPartnerRepository : ICategoryHasCodeRepository<SpecsPartner> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.SpecsPartnerDTO(
            c,c.name
        )
        FROM SpecsPartner c
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<SpecsPartnerDTO>
}