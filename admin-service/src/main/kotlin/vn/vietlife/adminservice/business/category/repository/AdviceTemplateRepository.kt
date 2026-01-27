package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.AdviceTemplateSearchRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.*
import vn.vietlife.adminservice.business.category.entity.AdviceTemplate
import vn.vietlife.core.constant.CategoryGroupCode
import java.util.UUID

@Repository
interface AdviceTemplateRepository : ICategoryHasCodeRepository<AdviceTemplate> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.DepartmentDTO(
            d, s.name, c1.name, c2.name, d2.name, e.fullName    
        )
        from Department d
            left join Site s on s.id = d.siteId and s.isDeleted = false and s.isActive = true
            left join Category c1 on c1.id = d.blockId and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on c2.id = d.typeId and c2.isActive = true and c2.isDeleted = false 
            left join Department d2 on d.parentId = d2.id and d2.isActive = true and d2.isDeleted = false
            left join Employee e on d.managerId = e.id and e.isActive = true and e.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(d.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(d.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and d.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<DepartmentDTO>

    @Query(
        """
        select
            advice_template.id as adviceTemplateId,
            speciality_category.name as specialityName,
            advice_template.created_at as createdAt,
            advice_template.last_updated_at as updatedAt
        
        from system.advice_template
        left join system.sys_category speciality_category
            on speciality_category.id = system.advice_template.speciality_id
            and speciality_category.group_code = :categoryGroupCode
        where advice_template.is_deleted = false
        and (coalesce(:#{#search.specialityName},null) is null or speciality_category.name ILIKE CONCAT('%', lower(:#{#search.specialityName}), '%'))
        and (coalesce(:#{#search.specialityCode},null) is null or speciality_category.code ILIKE CONCAT('%', lower(:#{#search.specialityCode}), '%'))
    """, nativeQuery = true
    )
    fun searchAdviceTemplate(search: AdviceTemplateSearchRequestDTO,
                             categoryGroupCode: String = CategoryGroupCode.SPECIALITY.name,
                             pageable: Pageable): Page<AdviceTemplateSearchProjection>



    @Query(
        """
        select
            speciality_category.name as specialityName,
            advice_template.created_at as createdAt,
            advice_template.last_updated_at as updatedAt
        
        from system.advice_template
        left join system.sys_category speciality_category
            on speciality_category.id = system.advice_template.speciality_id
            and speciality_category.group_code = :categoryGroupCode
        where advice_template.is_deleted = false
        and advice_template.id = :adviceTemplateId
    """, nativeQuery = true
    )
    fun getAdviceTemplateById(adviceTemplateId: UUID,
                             categoryGroupCode: String = CategoryGroupCode.SPECIALITY.name): AdviceTemplateDetailProjection?

    @Query(
        """
         SELECT
             scat_speciality.id as specialityId,
             scat_speciality.name as specialityName
         FROM system.sys_category scat_speciality
         WHERE scat_speciality.is_active = TRUE
         AND scat_speciality.is_deleted = FALSE
         AND scat_speciality.group_code = :categoryGroupCode
    """, nativeQuery = true
    )
    fun getSpecialityList(
        categoryGroupCode: String = CategoryGroupCode.SPECIALITY.name,
    ): List<SpecialityProjection>
}