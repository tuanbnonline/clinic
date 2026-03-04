package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServiceGroupDTO
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import java.util.*

@Repository
interface ServiceGroupRepository : ICategoryHasCodeRepository<ServiceGroup> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceGroupDTO(
            sg,c1,st,specialty,null,accountingReportGroup,clinicalReportGroup
        ) 
        from ServiceGroup sg
            left join Category c1 on sg.typeId = c1.id and c1.isActive = true and c1.isDeleted = false
            left join Category st on sg.sampleTypeId = st.id and st.isActive = true and st.isDeleted = false
            left join Category specialty on sg.speciality = specialty.id and specialty.isActive = true and specialty.isDeleted = false
            left join Category accountingReportGroup on sg.accountingReportGroup = accountingReportGroup.id and accountingReportGroup.isActive = true and accountingReportGroup.isDeleted = false
            left join Category clinicalReportGroup on sg.clinicalReportGroup = clinicalReportGroup.id and clinicalReportGroup.isActive = true and clinicalReportGroup.isDeleted = false
        where
        (coalesce(:#{#searchModel.id},null) is null or sg.id = :#{#searchModel.id})
        and (:#{#searchModel.ids.isEmpty()} = TRUE OR sg.id IN :#{#searchModel.ids})
        and (coalesce(:#{#searchModel.name},null) is null or unaccent(sg.name) ilike concat('%', unaccent(:#{#searchModel.name}), '%'))
        and (coalesce(:#{#searchModel.code},null) is null or unaccent(sg.code) ilike concat('%', unaccent(:#{#searchModel.code}), '%'))
        and (:#{#searchModel.codes.isEmpty()} = TRUE OR sg.code IN :#{#searchModel.codes})
        and (coalesce(:#{#searchModel.typeCode},null) is null or unaccent(c1.code) ilike concat('%', unaccent(:#{#searchModel.typeCode}), '%'))
        and (coalesce(:#{#searchModel.isActive},null) is null or sg.isActive = :#{#searchModel.isActive})
        and sg.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceGroupDTO>

    @Query(
        """
        SELECT c.name FROM Category c
            JOIN ServiceGroup sg ON sg.typeId = c.id AND c.isDeleted = false AND c.isActive = true
        WHERE sg.id = :groupId AND sg.isDeleted = false AND sg.isActive = true 
    """
    )
    fun getGroupTypeName(groupId: UUID): String?
}