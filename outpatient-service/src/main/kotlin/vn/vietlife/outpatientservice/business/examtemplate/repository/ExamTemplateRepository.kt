package vn.vietlife.outpatientservice.business.examtemplate.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.SearchExamTemplate
import vn.vietlife.outpatientservice.business.examtemplate.dto.response.ExamTemplateProjection
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamTemplate
import java.util.*

interface ExamTemplateRepository : JpaRepository<ExamTemplate, UUID>, ExamTemplateRepositoryCustom {
    fun findByIdAndIsDeleted(id: UUID, isDeleted: Boolean = false): ExamTemplate?

    @Query(
        """
        select et.*,s.name as serviceName,e.full_name as ownerName,createdBy.full_name as createdByName
        from hms.exam_template et
            left join system.sys_service s on et.service_id = s.id and s.is_deleted = false
            left join system.sys_employee e on et.owner = e.id and e.is_deleted = false
            left join system.sys_user u on et.created_by = u.id
            left join system.sys_employee createdBy on u.employee_id = createdBy.id and createdBy.is_deleted = false
        where et.is_deleted = false
        and (coalesce(:#{#search.keyword}, null) is null 
            or unaccent(et.code) ilike concat('%',unaccent(:#{#search.keyword}),'%')
            or unaccent(et.name) ilike concat('%',unaccent(:#{#search.keyword}),'%'))
        and (coalesce(:#{#search.serviceName}, null) is null 
            or unaccent(s.name) ilike concat('%',unaccent(:#{#search.serviceName}),'%'))
        and (coalesce(:#{#search.ownerName}, null) is null 
            or unaccent(e.full_name) ilike concat('%',unaccent(:#{#search.ownerName}),'%'))
    """, nativeQuery = true
    )
    fun search(search: SearchExamTemplate, pageable: Pageable): Page<ExamTemplateProjection>

    fun findByServiceIdAndProtocolIdAndIsDeletedFalseAndIsActiveTrue(
        serviceId: UUID,
        protocolId: UUID
    ): List<ExamTemplate>
}