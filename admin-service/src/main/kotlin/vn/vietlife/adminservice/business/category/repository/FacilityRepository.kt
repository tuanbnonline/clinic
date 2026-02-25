package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.BaseCategory
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.FacilityDTO
import vn.vietlife.adminservice.business.category.entity.Facility
import vn.vietlife.core.constant.FixedCategoryCode
import java.util.*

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
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<FacilityDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.BaseCategory(f) FROM Facility f
            JOIN EmployeePartnerOrg  epo ON f.id = epo.orgId AND epo.isDeleted = FALSE AND epo.isActive = TRUE 
        WHERE epo.partnerId = :doctorId
    """
    )
    fun findByDoctorId(doctorId: UUID): List<BaseCategory>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.BaseCategory(f) 
        FROM Facility f
            JOIN Category c ON f.typeFacilityId = c.id AND c.isDeleted = FALSE AND c.isActive = TRUE 
        WHERE c.code = :#{#typeFacilityCode.code}
        AND f.isDeleted = FALSE
        ORDER BY f.orderNum
    """
    )
    fun findCooperate(
        typeFacilityCode: FixedCategoryCode = FixedCategoryCode.COOPERATE_CODE,
    ): List<BaseCategory>

    @Query(
        """
        SELECT f FROM Facility f
        WHERE unaccent(f.name) ILIKE unaccent(:keyword) AND f.isDeleted = FALSE AND f.isActive = TRUE
    """
    )
    fun search(keyword: String): List<Facility>
}