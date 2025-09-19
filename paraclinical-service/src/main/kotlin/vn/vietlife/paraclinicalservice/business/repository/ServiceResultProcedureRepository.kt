package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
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
        select srp.*
        from hms.service_result_procedure srp
            join hms.service_result_header srh on srp.result_header_id = srh.id
        where srh.register_service_id = :registerServiceId
    """, nativeQuery = true
    )
    fun findByRegisterServiceIdDetail(registerServiceId: UUID): SurgeryProcedureResultGeneral?
}