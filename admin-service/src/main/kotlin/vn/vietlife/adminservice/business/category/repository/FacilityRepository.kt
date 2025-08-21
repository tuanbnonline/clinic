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
        select new vn.vietlife.adminservice.business.category.dto.response.FacilityDTO(
            c,c1.name,c2.name, c3.name,c4.name,c5.name
        )
        from Facility c
            left join Category c1 on c.specialityFacilityId = c1.id and c1.isDeleted = false and c1.isActive = true
            left join Category c2 on c.typeFacilityId = c2.id and c2.isDeleted = false and c2.isActive = true
            left join Category c3 on c.groupFacilityId = c3.id and c3.isDeleted = false and c3.isActive = true
            left join Category c4 on c.areaId = c4.id and c4.isDeleted = false and c4.isActive = true
            left join Category c5 on c.provinceId = c5.id and c5.isDeleted = false and c5.isActive = true
        where (coalesce(:#{#searchModel.name},null) is null or lower(function('unaccent', c.name)) like concat('%',lower(function('unaccent', :#{#searchModel.name})),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(function('unaccent', c.code)) like concat('%',lower(function('unaccent', :#{#searchModel.code})),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<FacilityDTO>
}