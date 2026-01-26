package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.business.dto.projection.RegisterServiceProjection
import vn.vietlife.paraclinicalservice.business.dto.response.SurgeryProcedureResultGeneral
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultProcedure
import java.util.*

@Repository
interface ServiceResultProcedureRepository : JpaRepository<ServiceResultProcedure, UUID> {
    fun findFirstByResultHeaderId(resultHeaderId: UUID): ServiceResultProcedure?

    @Query(
        """
        select srp
        from ServiceResultProcedure srp
            join ServiceResultHeader srh on srp.resultHeaderId = srh.id
        where srh.isDeleted = false and srh.isActive = true
        and srh.registerServiceId = :registerServiceId
    """
    )
    fun findByRegisterServiceId(registerServiceId: UUID): ServiceResultProcedure?

    @Query(
        """
        select srp.*,srp.practice_method as practiceMethodId,srp.anesthesia_type as anesthesiaTypeId,
        srh.reported_by as reportedById, srh.signed_by as signedById,srh.reported_at as reportedTime,
        srp.result_conclusion as conclusion, srh.signed_at as signedTime,
        signedBy.full_name as signedByName,
        reportedBy.full_name as reportedByName,
        srh.dept_service as deptServiceId,
        practiceMethod.name as practiceMethodName,
        anesthesiaType.name as anesthesiaTypeName
        from hms.service_result_procedure srp
            join hms.service_result_header srh on srp.result_header_id = srh.id
            left join system.sys_employee signedBy on srh.signed_by = signedBy.id and signedBy.is_active = true and signedBy.is_deleted = false 
            left join system.sys_employee reportedBy on srh.reported_by = reportedBy.id and reportedBy.is_active = true and reportedBy.is_deleted = false 
            left join system.sys_category practiceMethod on srp.practice_method = practiceMethod.id and practiceMethod.is_active = true and practiceMethod.is_deleted = false 
            left join system.sys_category anesthesiaType on srp.anesthesia_type = anesthesiaType.id and anesthesiaType.is_active = true and anesthesiaType.is_deleted = false 
        where srh.register_service_id = :registerServiceId
    """, nativeQuery = true
    )
    fun findByRegisterServiceIdDetail(registerServiceId: UUID): SurgeryProcedureResultGeneral?

    @Query(
        """
        select rs.id as id, rs.status as status,srh.id as serviceResultHeader
        from hms.service_result_procedure srp
                 join hms.service_result_header srh on srp.result_header_id = srh.id and srh.is_deleted = false and srh.is_active = true
                 join hms.register_service rs on srh.register_service_id = rs.id and rs.is_deleted = false and rs.is_active = true 
        where srp.id = :id
    """, nativeQuery = true
    )
    fun getRegisterServiceById(id: UUID): RegisterServiceProjection?
}