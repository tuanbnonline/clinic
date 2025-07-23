package vn.vietlife.outpatientservice.business.cls

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.cls.dto.ServiceParameterTestResultProjection
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultTest

interface ClsServiceTestResultRepository : JpaRepository<ClsServiceResultTest, Long> {
    @Query(
        """
        SELECT 
 		 hcstr.id AS testId,
		 ss.id AS serviceId,
		 ss.code AS serviceCode,
		 ss.name AS serviceName,
         ss.test_parameter AS hasParameter,
		 ssg.id AS serviceGroupId,
		 ssg.code AS serviceGroupCode,
		 ssg.name AS serviceGroupName,
		 ssp.id AS parameterId,
		 ssp.parameter_code AS parameterCode,
		 ssp.parameter_name AS parameterName,
		 ssp.unit AS unit,
		 ssp.type_data AS typeData,
		 hcstr.status AS status
        FROM hms.cls_service_test_result hcstr
		
        LEFT JOIN system.sys_service ss ON ss.id=hcstr.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE 
		LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE AND ssg.code IN ('XNHH','XNNT','XNSH','XNGPB','XNVS','XNTBH')
		LEFT JOIN system.lis_service_parameter ssp ON ssp.id=hcstr.parameter_id AND ssp.is_deleted = FALSE AND ssp.is_active = TRUE
		WHERE hcstr.service_header_id =:serviceHeaderId
    """, nativeQuery = true
    )
    fun findAllByServiceHeaderId(serviceHeaderId: Long): List<ServiceParameterTestResultProjection>
    fun findAllByIdIn(testIds: List<Long>): List<ClsServiceResultTest>

    @Query(
        """
        SELECT 
 		 hcstr.id AS testId,
		 ss.id AS serviceId,
		 ss.code AS serviceCode,
		 ss.name AS serviceName,
         ss.test_parameter AS hasParameter,
		 ssg.id AS serviceGroupId,
		 ssg.code AS serviceGroupCode,
		 ssg.name AS serviceGroupName,
		 ssp.id AS parameterId,
		 ssp.parameter_code AS parameterCode,
		 ssp.parameter_name AS parameterName,
		 ssp.unit AS unit,
		 ssp.type_data AS typeData,
		 hcstr.status AS status
 
        FROM hms.cls_service_test_result hcstr
		
        LEFT JOIN system.sys_service ss ON ss.id=hcstr.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE 
		LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE AND ssg.code IN ('XNHH','XNNT','XNSH','XNGPB','XNVS','XNTBH')
		LEFT JOIN system.lis_service_parameter ssp ON ssp.id=hcstr.parameter_id AND ssp.is_deleted = FALSE AND ssp.is_active = TRUE
		LEFT JOIN hms.cls_specimen hcp ON hcp.sid=hcstr.sid AND hcp.is_deleted = FALSE AND hcp.is_active = TRUE
		WHERE hcstr.id IN :testIds
    """, nativeQuery = true
    )
    fun findAllByTestId(testIds: List<Long>): List<ServiceParameterTestResultProjection>
}