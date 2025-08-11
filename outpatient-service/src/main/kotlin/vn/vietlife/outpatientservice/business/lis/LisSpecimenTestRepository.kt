package vn.vietlife.outpatientservice.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTest
import vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis.ServiceParameterTestResultProjection
import java.util.*

@Repository
interface LisSpecimenTestRepository : JpaRepository<SpecimenTest, UUID> {

    @Query(
        """
            SELECT 
                 hst.id AS testId,
                 hst.sid AS sid,
                 ss.id AS serviceId,
                 ss.code AS serviceCode,
                 ss.name AS serviceName,
                 ss.test_parameter AS testParameter,
                 ssg.id AS serviceGroupId,
                 ssg.code AS serviceGroupCode,
                 ssg.name AS serviceGroupName,
                 ssp.id AS parameterId,
                 ssp.parameter_code AS parameterCode,
                 ssp.parameter_name AS parameterName,
                 ssp.unit AS unit,
                 ssp.type_data AS typeData,
                 hst.status AS status,
                 sla.id AS labAnalyzerId,
                 sla.name AS labAnalyzerName
            FROM hms.cls_specimen_test hst
            
            LEFT JOIN system.sys_service ss ON ss.id=hst.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE 
            LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE AND ssg.code IN ('XNHH','XNNT','XNSH','XNGPB','XNVS','XNTBH')
            LEFT JOIN system.lis_service_parameter ssp ON ssp.id=hst.parameter_id AND ssp.is_deleted = FALSE AND ssp.is_active = TRUE
            LEFT JOIN hms.cls_specimen hcp ON hcp.sid=hst.sid AND hcp.is_deleted = FALSE AND hcp.is_active = TRUE
            LEFT JOIN system.lis_lab_analyzer sla ON sla.id=hcp.lab_analyzer_id AND sla.is_deleted = FALSE AND sla.is_active = TRUE
            WHERE hcp.register_order_id=:registerOrderId
    """, nativeQuery = true
    )
    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceParameterTestResultProjection>
    fun findAllBySid(sid: String?): List<SpecimenTest>

}
