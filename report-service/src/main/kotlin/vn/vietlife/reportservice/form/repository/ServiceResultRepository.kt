package vn.vietlife.reportservice.form.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.form.payload.projection.serviceresult.ServiceResultFunctionTestProjection
import vn.vietlife.reportservice.form.payload.projection.serviceresult.ServiceResultRadiologyProjection
import java.util.*

interface ServiceResultRepository : JpaRepository<PrintReportEntity, UUID> {

    @Query(
        """
        select * from hms.patient
    """, nativeQuery = true
    )
    fun getServiceResultFunctionTest(): ServiceResultFunctionTestProjection

    @Query(
        """
            select *
            from hms.service_result_radiology srd
            where srd.id = :resultRadiologyId
    """, nativeQuery = true
    )
    fun getServiceResultRadiology(resultRadiologyId: UUID): ServiceResultRadiologyProjection
}