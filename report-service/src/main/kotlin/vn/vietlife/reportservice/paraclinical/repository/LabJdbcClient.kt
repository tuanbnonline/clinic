package vn.vietlife.reportservice.paraclinical.repository

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import vn.vietlife.core.constant.outpatient.ExamIcdType
import vn.vietlife.core.constant.outpatient.ExaminationDocType
import vn.vietlife.reportservice.paraclinical.dto.serviceresult.LabResultHeaderProjection
import vn.vietlife.reportservice.paraclinical.dto.serviceresult.RoutineServiceParameterTestResultProjection
import java.util.*

@Component
class LabJdbcClient(val jdbcClient: JdbcClient) {

    fun findPrintResultHeaderByRegisterId(
        registerId: UUID,
        serviceTypeCode: String,
        resultHeaderStatus: String
    ): List<LabResultHeaderProjection> {
        val SQLfindPrintResultHeaderByRegisterId =
            """
            SELECT
                    sss.name AS siteName,
                    sss.full_add AS siteAddress,
                    sss.phone_number AS sitePhone,
                    sss.website,
                    sss.email AS siteEmail,
                    hsrh.id AS resultHeaderId,
                    hsrh.code AS resultHeaderCode,
                    hsrh.register_order_id AS registerOrderId,
                    sssg.code AS serviceGroupCode,
                    hp.code AS customerCode,
                    hp.full_name AS patientFullName,
                    UPPER(UNACCENT(hp.full_name)) AS patientFullNameUnaccent,
                    hp.date_of_birth AS patientDateOfBirth,
                    sc_gender.name AS patientGender,
                    hr.full_address AS patientAddress,
                    concat_ws(' - ', NULLIF(hei.icd_code, ''), NULLIF(hei.icd_content, '')) AS diagnosis,
                    hr.code AS registerCode,

                    se_user_order.full_name AS userOrderName,
                    hro.created_at AS orderAt,
                    hro.register_order_number AS registerOrderNumber,
                    hro.is_out_service AS isOutService,

                    se_collected_by.full_name AS collectedByName,
                    hs.collected_at AS collectedAt,
                    hs.sid,
                    sc_sampling_site.name AS samplingSite,

                    se_signed_by.full_name AS signedByName,
                    MAX(hro.created_at) OVER (PARTITION BY hsrh.register_order_id) AS signedAt,
                    se_reported_by.full_name AS reportedByName,
                    MAX(hsrh.reported_at) OVER (PARTITION BY hro.register_id) AS reportedAt

            FROM hms.service_result_header hsrh
            LEFT JOIN system.sys_service_group sssg ON sssg.id=hsrh.service_group_id AND sssg.is_deleted = FALSE AND sssg.is_active = TRUE
            LEFT JOIN system.sys_employee se_signed_by ON se_signed_by.id=hsrh.signed_by AND se_signed_by.is_deleted = FALSE AND se_signed_by.is_active = TRUE
            LEFT JOIN system.sys_employee se_reported_by ON se_reported_by.id=hsrh.reported_by AND se_reported_by.is_deleted = FALSE AND se_reported_by.is_active = TRUE

            LEFT JOIN hms.specimen hs ON hs.register_order_id = hsrh.register_order_id AND hs.is_deleted = FALSE AND hs.is_active = TRUE
            LEFT JOIN system.sys_employee se_collected_by ON se_collected_by.id=hs.collected_by AND se_collected_by.is_deleted = FALSE AND se_collected_by.is_active = TRUE

            LEFT JOIN hms.register_order hro ON hro.id=hsrh.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
            LEFT JOIN system.sys_employee se_user_order ON se_user_order.id=hro.user_order AND se_user_order.is_deleted = FALSE AND se_user_order.is_active = TRUE
            LEFT JOIN hms.register hr ON hr.id=hro.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
            LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
            LEFT JOIN system.sys_category sc_gender ON sc_gender.id=hp.gender AND sc_gender.is_deleted = FALSE AND sc_gender.is_active = TRUE
            LEFT JOIN system.sys_category sc_sampling_site ON sc_sampling_site.id=hs.sampling_site AND sc_sampling_site.is_deleted = FALSE AND sc_sampling_site.is_active = TRUE
            LEFT JOIN system.sys_category sc_service_group_type ON sc_service_group_type.id=sssg.type_id AND sc_service_group_type.is_deleted = FALSE AND sc_service_group_type.is_active = TRUE
            LEFT JOIN hms.exam he ON hro.exam_id = he.id AND he.exam_doc_type = cast(:examDocType as hms.examination_doc_type)
            LEFT JOIN hms.exam_icd hei ON hei.exam_id=he.id AND hei.is_primary = TRUE AND hei.type = cast(:examIcdType as hms.exam_icd_type) 
            LEFT JOIN system.sys_site sss ON sss.id=hr.site_id AND sss.is_deleted = FALSE AND sss.is_active = TRUE
            WHERE hsrh.is_deleted = FALSE AND hsrh.is_active = TRUE
                AND sc_service_group_type.code = :serviceTypeCode
                AND hro.register_id = :registerId
            """
        return jdbcClient.sql(SQLfindPrintResultHeaderByRegisterId)
            .param("registerId", registerId)
//            .param("resultHeaderStatus", resultHeaderStatus)
            .param("examDocType", ExaminationDocType.PRIMARY.name)
            .param("examIcdType", ExamIcdType.PRELIMINARY.name)
            .param("serviceTypeCode", serviceTypeCode)
            .query(LabResultHeaderProjection::class.java)
            .list()
    }

    fun findPrintResultHeaderByResultHeaderId(
        resultHeaderId: UUID,
//        resultHeaderStatus: String,
        serviceTypeCode: String
    ): Optional<LabResultHeaderProjection> {
        val SQLfindPrintResultHeaderByResultHeaderId =
            """
            SELECT
                    sss.name AS siteName,
                    sss.full_add AS siteAddress,
                    sss.phone_number AS sitePhone,
                    sss.website,
                    sss.email AS siteEmail,

                    hsrh.id AS resultHeaderId,
                    hsrh.code AS resultHeaderCode,
                    hsrh.register_order_id AS registerOrderId,
                    sssg.code AS serviceGroupCode,
                    hp.code AS customerCode,
                    hp.full_name AS patientFullName,
                    UPPER(UNACCENT(hp.full_name)) AS patientFullNameUnaccent,
                    hp.date_of_birth AS patientDateOfBirth,
                    sc_gender.name AS patientGender,
                    hr.full_address AS patientAddress,
                    concat_ws(' - ', NULLIF(hei.icd_code, ''), NULLIF(hei.icd_content, '')) AS diagnosis,
                    hr.code AS registerCode,

                    se_user_order.full_name AS userOrderName,
                    hro.created_at AS orderAt,
                    hro.register_order_number AS registerOrderNumber,
                    hro.is_out_service AS isOutService,

                    se_collected_by.full_name AS collectedByName,
                    hs.collected_at AS collectedAt,
                    hs.sid,
                    sc_sampling_site.name AS samplingSite,

                    se_signed_by.full_name AS signedByName,
                    MAX(hro.created_at) OVER (PARTITION BY hsrh.register_order_id) AS signedAt,
                    se_reported_by.full_name AS reportedByName,
                    MAX(hsrh.reported_at) OVER (PARTITION BY hro.register_id) AS reportedAt

            FROM hms.service_result_header hsrh
            LEFT JOIN system.sys_service_group sssg ON sssg.id=hsrh.service_group_id AND sssg.is_deleted = FALSE AND sssg.is_active = TRUE
            LEFT JOIN system.sys_employee se_signed_by ON se_signed_by.id=hsrh.signed_by AND se_signed_by.is_deleted = FALSE AND se_signed_by.is_active = TRUE
            LEFT JOIN system.sys_employee se_reported_by ON se_reported_by.id=hsrh.reported_by AND se_reported_by.is_deleted = FALSE AND se_reported_by.is_active = TRUE

            LEFT JOIN hms.specimen hs ON hs.register_order_id = hsrh.register_order_id AND hs.is_deleted = FALSE AND hs.is_active = TRUE
            LEFT JOIN system.sys_employee se_collected_by ON se_collected_by.id=hs.collected_by AND se_collected_by.is_deleted = FALSE AND se_collected_by.is_active = TRUE

            LEFT JOIN hms.register_order hro ON hro.id=hsrh.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
            LEFT JOIN system.sys_employee se_user_order ON se_user_order.id=hro.user_order AND se_user_order.is_deleted = FALSE AND se_user_order.is_active = TRUE
            LEFT JOIN hms.register hr ON hr.id=hro.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
            LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
            LEFT JOIN system.sys_category sc_gender ON sc_gender.id=hp.gender AND sc_gender.is_deleted = FALSE AND sc_gender.is_active = TRUE
            LEFT JOIN system.sys_category sc_sampling_site ON sc_sampling_site.id=hs.sampling_site AND sc_sampling_site.is_deleted = FALSE AND sc_sampling_site.is_active = TRUE
            LEFT JOIN system.sys_category sc_service_group_type ON sc_service_group_type.id=sssg.type_id AND sc_service_group_type.is_deleted = FALSE AND sc_service_group_type.is_active = TRUE
            LEFT JOIN hms.exam_icd hei ON hei.exam_id=hro.exam_id AND hei.is_primary = TRUE AND hei.type = cast(:examIcdType as hms.exam_icd_type)
            LEFT JOIN system.sys_site sss ON sss.id=hr.site_id AND sss.is_deleted = FALSE AND sss.is_active = TRUE
            WHERE hsrh.id = :resultHeaderId AND hsrh.is_deleted = FALSE AND hsrh.is_active = TRUE
                 AND sc_service_group_type.code = :serviceTypeCode
            """
        return jdbcClient.sql(SQLfindPrintResultHeaderByResultHeaderId)
            .param("resultHeaderId", resultHeaderId)
            .param("examIcdType", ExamIcdType.PRELIMINARY.name)
            .param("serviceTypeCode", serviceTypeCode)
            .query(LabResultHeaderProjection::class.java).optional()
    }

    fun findAllRoutineServiceTestResultAllByResultHeaderId(
        resultHeaderId: UUID,
        testIds: List<UUID>,
//        resultHeaderStatus: String,
        serviceTestStatus: String,
    ): List<RoutineServiceParameterTestResultProjection> {
        val SQLfindAllRoutineServiceTestAllByResultHeaderId =
            """
                SELECT
                 hcstr.id AS testId,
                 ss.id AS serviceId,
                 ss.code AS serviceCode,
                 ss.name AS serviceName,
                 ssg.id AS serviceGroupId,
                 ssg.code AS serviceGroupCode,
                 ssg.name AS serviceGroupName,
                 ss.test_parameter AS testParameter,
                 hcstr.parameter_id AS parameterId,
                 ssp.parameter_code AS parameterCode,
                 ssp.parameter_name AS parameterName,
                 ssp.order_num AS orderNum,
                 hcstr.result_value AS resultValue,
                 hcstr.unit AS unit,
                 hcstr.type_data AS typeData,
                 hcstr.reference_range AS referenceRange,
                 hcstr.abnormal_flag AS abnormalFlag,
                 hcstr.status AS status,
                 sm.name AS labAnalyzerName
                FROM hms.routine_service_test_result hcstr

                LEFT JOIN system.sys_service ss ON ss.id=hcstr.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
                LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
                LEFT JOIN system.service_parameter ssp ON ssp.id=hcstr.parameter_id AND ssp.is_deleted = FALSE AND ssp.is_active = TRUE

                LEFT JOIN  hms.service_result_header hcsrh ON hcsrh.id=hcstr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
                LEFT JOIN hms.specimen hcp ON hcp.register_order_id=hcsrh.register_order_id AND hcp.is_deleted = FALSE AND hcp.is_active = TRUE
                LEFT JOIN hms.specimen_test hst ON hcp.sid = hst.sid AND ss.id = hst.service_id AND ssp.id = hst.parameter_id 
                    AND hst.is_active = true and hst.is_deleted = false
                LEFT JOIN system.sys_machine sm ON hst.lab_analyzer_id = sm.id AND sm.is_active = TRUE AND sm.is_deleted = FALSE
                WHERE hcstr.result_header_id = :resultHeaderId
                    AND hcstr.result_value IS NOT NULL
                    AND hcstr.status = CAST(:serviceTestStatus AS hms.service_result_test_status)
                    AND hcstr.is_deleted = FALSE AND hcstr.is_active = TRUE
               ${if (testIds.isNotEmpty()) "AND hcstr.id IN (:testIds)" else ""}
                ORDER BY ssp.order_num
            """
        return jdbcClient.sql(SQLfindAllRoutineServiceTestAllByResultHeaderId)
            .param("resultHeaderId", resultHeaderId)
            .param("testIds", testIds)
//            .param("resultHeaderStatus", resultHeaderStatus)
            .param("serviceTestStatus", serviceTestStatus)
            .query(RoutineServiceParameterTestResultProjection::class.java)
            .list()
    }

//    fun findAllRoutineServiceTestResultAllByRegisterId(
//        registerId: UUID,
//        resultHeaderStatus: String,
//        serviceTestStatus: String,
//        serviceGroupCodes: List<String>
//    ): List<RoutineServiceParameterTestResultProjection> {
//        val SQLfindAllRoutineServiceTestAllByRegisterId =
//            """
//                SELECT
//                 hcstr.id AS testId,
//                 ss.id AS serviceId,
//                 ss.code AS serviceCode,
//                 ss.name AS serviceName,
//                 ssg.id AS serviceGroupId,
//                 ssg.code AS serviceGroupCode,
//                 ssg.name AS serviceGroupName,
//                 ss.test_parameter AS testParameter,
//                 hcstr.parameter_id AS parameterId,
//                 ssp.parameter_code AS parameterCode,
//                 ssp.parameter_name AS parameterName,
//                 ssp.order_num AS orderNum,
//                 hcstr.result_value AS resultValue,
//                 hcstr.unit AS unit,
//                 hcstr.type_data AS typeData,
//                 hcstr.reference_range AS referenceRange,
//                 hcstr.abnormal_flag AS abnormalFlag,
//                 hcstr.status AS status,
//                 hcstr.lab_analyzer_code AS labAnalyzerCode
//                FROM hms.routine_service_test_result hcstr
//
//                LEFT JOIN system.sys_service ss ON ss.id=hcstr.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
//                LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
//                LEFT JOIN system.service_parameter ssp ON ssp.id=hcstr.parameter_id AND ssp.is_deleted = FALSE AND ssp.is_active = TRUE
//
//                LEFT JOIN  hms.service_result_header hcsrh ON hcsrh.id=hcstr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
//                LEFT JOIN hms.specimen hcp ON hcp.register_order_id=hcsrh.register_order_id AND hcp.is_deleted = FALSE AND hcp.is_active = TRUE
//                WHERE hcstr.result_value IS NOT NULL
//                AND hcstr.is_deleted = FALSE AND hcstr.is_active = TRUE
//                AND hcsrh.status = cast(:resultHeaderStatus as hms.cls_service_result_header_status)
//                AND hcstr.status = CAST(:serviceTestStatus AS hms.service_result_test_status)
//                AND hcp.register_id = :registerId
//                AND ssg.code IN (:serviceGroupCodes)
//                ORDER BY ssg.id,ss.id,ssp.order_num
//            """
//        return jdbcClient.sql(SQLfindAllRoutineServiceTestAllByRegisterId)
//            .param("registerId", registerId)
//            .param("resultHeaderStatus", resultHeaderStatus)
//            .param("serviceTestStatus", serviceTestStatus)
//            .param("serviceGroupCodes", serviceGroupCodes)
//            .query(RoutineServiceParameterTestResultProjection::class.java)
//            .list()
//    }

    fun findAllRoutineServiceTestResultAllByRegisterId(
        registerId: UUID,
        resultHeaderStatus: String,
        serviceGroupCodes: List<String>
    ): List<RoutineServiceParameterTestResultProjection> {
        val SQLfindAllRoutineServiceTestAllByRegisterId =
            """
                SELECT 
                 hcstr.id AS testId,
                 ss.id AS serviceId,
                 ss.code AS serviceCode,
                 ss.name AS serviceName,
                 ssg.id AS serviceGroupId,
                 ssg.code AS serviceGroupCode,
                 ssg.name AS serviceGroupName,
                 ss.test_parameter AS testParameter,
                 hcstr.parameter_id AS parameterId,
                 ssp.parameter_code AS parameterCode,
                 ssp.parameter_name AS parameterName,
                 ssp.order_num AS orderNum,
                 hcstr.result_value AS resultValue,
                 hcstr.unit AS unit,
                 hcstr.type_data AS typeData,
                 hcstr.reference_range AS referenceRange,
                 hcstr.abnormal_flag AS abnormalFlag,
                 hcstr.status AS status,
                 sm.name AS labAnalyzerName
                FROM hms.routine_service_test_result hcstr
                
                LEFT JOIN system.sys_service ss ON ss.id=hcstr.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE 
                LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
                LEFT JOIN system.service_parameter ssp ON ssp.id=hcstr.parameter_id AND ssp.is_deleted = FALSE AND ssp.is_active = TRUE
                
                LEFT JOIN  hms.service_result_header hcsrh ON hcsrh.id=hcstr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
                LEFT JOIN hms.specimen hcp ON hcp.register_order_id=hcsrh.register_order_id AND hcp.is_deleted = FALSE AND hcp.is_active = TRUE
                LEFT JOIN hms.specimen_test hst ON hcp.sid = hst.sid AND ss.id = hst.service_id AND ssp.id = hst.parameter_id 
                    AND hst.is_active = true and hst.is_deleted = false
                LEFT JOIN system.sys_machine sm ON hst.lab_analyzer_id = sm.id AND sm.is_active = TRUE AND sm.is_deleted = FALSE
                WHERE hcstr.result_value IS NOT NULL
                AND hcstr.is_deleted = FALSE AND hcstr.is_active = TRUE
                AND hcsrh.status = cast(:resultHeaderStatus as hms.cls_service_result_header_status)
                AND hcp.register_id = :registerId 
                AND ssg.code IN (:serviceGroupCodes)
                ORDER BY ssg.id,ss.id,ssp.order_num
            """
        return jdbcClient.sql(SQLfindAllRoutineServiceTestAllByRegisterId)
            .param("registerId", registerId)
            .param("resultHeaderStatus", resultHeaderStatus)
            .param("serviceGroupCodes", serviceGroupCodes)
            .query(RoutineServiceParameterTestResultProjection::class.java)
            .list()
    }


    fun findAllTBHServiceTestResultAllByResultHeaderId(resultHeaderId: UUID): Map<String, Any> {
        val SQLfindAllTBHServiceTestAllByResultHeaderId =
            """
                SELECT 
                 hcstr.id AS testId,
                 hcstr.is_vaginal_discharge AS "KHI_HU",
                 hcstr.is_ulcer AS "LOET",
                 hcstr.is_cervicitis AS "VIEM_TU_CUNG",
                 hcstr.is_cervical_erosion AS "LO_TUYEN",
                 hcstr.is_polyp AS "POLYPE",
                 hcstr.is_vaginitis AS "VIEM_AM_DAO",
                 hcstr.is_lesion AS "TON_THUONG_U",
                 hcstr.is_hemorrhage AS "CHAY_MAU",
                 hcstr.is_specific_inflammation AS "VIEM_DAC_HIEU",
                 hcstr.mild AS "VIEM_KO_DH_NHE",
                 hcstr.moderate AS "VIEM_KO_DH_VUA",
                 hcstr.severe AS "VIEM_KO_DH_NANG",
                 hcstr.trichomonas AS "VDH_TRICHOMONAS",
                 hcstr.fungus AS "VDH_NAM",
                 hcstr.chlamydia AS "VDH_CHLAMYDIA", 
                 hcstr.hpv AS "VIRUS_HPV",
                 hcstr.herpes AS "VIRUS_HERPES",
                 hcstr.tbh_dysplasia AS "DI_SAN",
                 hcstr.tbh_ascus AS "ASCUS",
                 hcstr.tbh_cin_i AS "LS_NHE",
                 hcstr.tbh_cin_ii_iii AS "LS_VUA_NANG",
                 hcstr.tbh_invasive_epithelial_carcinoma AS "BIEU_BI_XAM_NHAP",
                 hcstr.tbh_augs AS "AUGS",
                 hcstr.tbh_scc AS "UT_BIEU_MO_TUYEN",
                 hcsrh.conclusion AS "KET_LUAN" 
                FROM hms.cytology_service_test_result hcstr
                LEFT JOIN  hms.service_result_header hcsrh ON hcsrh.id=hcstr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
                WHERE hcstr.result_header_id = ?
            """
        return jdbcClient.sql(SQLfindAllTBHServiceTestAllByResultHeaderId).param(resultHeaderId)
            .query().singleRow()
    }


    fun findAllGPBServiceTestResultAllByResultHeaderId(resultHeaderId: UUID): Map<String, Any> {
        val SQLfindAllGPBServiceTestAllByResultHeaderId =
            """
                SELECT 
                 hcstr.id AS testId,
                 sc.name AS "PP_NHUOM",
                 hcstr.gross_description AS "DAI_THE",
                 hcstr.microscopic_description AS "VI_THE",
                 hcstr.histopathological_diagnosis AS "CD_MO_BENH_HOC",
                 hcstr.interpretation AS "BAN_LUAN",
                 hcstr.recommendations AS "KHUYEN_NGHI",
                 hcstr.consultation AS "HOI_CHAN",
                 hcsrh.conclusion AS "KET_LUAN" 
                FROM hms.pathology_service_test_result hcstr
                LEFT JOIN  hms.service_result_header hcsrh ON hcsrh.id=hcstr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
                LEFT JOIN system.sys_category sc ON sc.id=hcstr.staining_method_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
                WHERE hcstr.result_header_id = ?
            """
        return jdbcClient.sql(SQLfindAllGPBServiceTestAllByResultHeaderId).param(resultHeaderId)
            .query().singleRow()
    }

    fun findFullNameByEmployeeId(employeeId: UUID): String {
        return jdbcClient.sql(
            """
            SELECT full_name FROM system.sys_employee WHERE id=?
        """.trimIndent()
        ).param(employeeId)
            .query(String::class.java)
            .single()
    }


    //----------------------------------------------------------XN VI SINH-------------------------------------------------------------------//
//SOI TUOI, NHUOM GRAM
    fun findMicroscopyStainServiceTestResultAllByResultHeaderId(resultHeaderId: UUID): MutableMap<String, Any> {
        val sql =
            """
                SELECT 
                 hmsstr.id,
                 hmsstr.direct_microscopy AS "directMicroscopy",
                 hmsstr.gram_stain AS "gramStain",
                 hmsstr.other_requirements  AS "otherRequirements"
                FROM hms.microscopy_stain_service_test_result hmsstr
                LEFT JOIN  hms.service_result_header hcsrh ON hcsrh.id=hmsstr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
                WHERE hmsstr.result_header_id = ? AND hmsstr.is_deleted = FALSE AND hmsstr.is_active = TRUE
            """
        return jdbcClient.sql(sql).param(resultHeaderId)
            .query().singleRow()
    }

    fun findAllMicroTestMethodByMicroscopyStainId(microscopyStainId: UUID): List<MutableMap<String, Any>> {
        val sql =
            """
                SELECT 
                 hmtm.object_id AS "objectId",
                 hmtm.cultivation AS "cultivation",
                 hmtm.normal_identify AS "normalIdentify",
                 hmtm.phoenix_identify AS "phoenixIdentify",
                 hmtm.normal_antibiogram AS "normalAntibiogram",
                 hmtm.phoenix_antibiogram AS "phoenixAntibiogram",
                 hmtm.mic_antibiogram  AS "micAntibiogram"             
                FROM hms.microbiology_test_method hmtm
                WHERE hmtm.micro_stain_id = ? AND hmtm.is_deleted = FALSE AND hmtm.is_active = TRUE
            """
        return jdbcClient.sql(sql).param(microscopyStainId)
            .query().listOfRows()
    }

    //TINH CHAT VI SINH VAT
    fun findMicroBiochemicalServiceTestResultAllByResultHeaderId(resultHeaderId: UUID): MutableMap<String, Any> {
        val sql =
            """
                SELECT 
                 hmbstr.id,
                 hmbstr.col1,
                 hmbstr.col2,
                 hmbstr.col3,
                 hmbstr.col4,
                 hmbstr.col5,
                 hmbstr.col6,
                 hmbstr.col7,
                 hmbstr.col8,
                 hmbstr.col9,
                 hmbstr.col10,
                 hmbstr.col11
                FROM hms.micro_biochemical_service_test_result hmbstr
                LEFT JOIN  hms.service_result_header hcsrh ON hcsrh.id=hmbstr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
                WHERE hmbstr.result_header_id = ? AND hmbstr.is_deleted = FALSE AND hmbstr.is_active = TRUE
            """
        return jdbcClient.sql(sql).param(resultHeaderId)
            .query().singleRow()
    }

    fun findAllMicroBiochemicalDetailByMicroBiochemicalId(microBiochemicalId: UUID): List<MutableMap<String, Any>> {
        val sql =
            """
                SELECT 
                 hmbstsd.description,
                 hmbstsd.object_id AS "objectId",
                 hmbstsd.checkbox1,
                 hmbstsd.checkbox2,
                 hmbstsd.checkbox3,
                 hmbstsd.checkbox4,
                 hmbstsd.checkbox5,
                 hmbstsd.checkbox6,
                 hmbstsd.checkbox7,
                 hmbstsd.checkbox8,
                 hmbstsd.checkbox9,
                 hmbstsd.checkbox10,
                 hmbstsd.checkbox11
                FROM hms.micro_biochemical_service_test_result_detail hmbstsd
                WHERE hmbstsd.micro_biochemical_id = ? AND hmbstsd.is_deleted = FALSE AND hmbstsd.is_active = TRUE
            """
        return jdbcClient.sql(sql).param(microBiochemicalId)
            .query().listOfRows()
    }

    //VI SINH VAT
    fun findAllMicroObservationServiceTestResultAllByResultHeaderId(resultHeaderId: UUID): List<MutableMap<String, Any>> {
        val sql =
            """
                SELECT 
                 hmstr.object_name AS "objectName",
                 hmstr.very_little AS "veryLittle",
                 hmstr.little,
                 hmstr.normal,
                 hmstr.much,
                 hmstr.very_much AS "veryMuch",
                 hmstr.vk_ml AS "vkMl"
                FROM hms.micro_observation_service_test_result hmstr
                LEFT JOIN  hms.service_result_header hcsrh ON hcsrh.id=hmstr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
                WHERE hmstr.result_header_id = ? AND hmstr.is_deleted = FALSE AND hmstr.is_active = TRUE
            """
        return jdbcClient.sql(sql).param(resultHeaderId)
            .query().listOfRows()
    }

    //Khang sinh do
    fun findAllAntibiogramServiceTestResultAllByResultHeaderId(resultHeaderId: UUID): List<MutableMap<String, Any>> {
        val sql =
            """
                SELECT 
                 hastr.antibiotic_name AS "antibioticName",
                 hastr.order1,
                 hastr.order2,
                 hastr.order3,
                 hastr.order4
                FROM hms.antibiogram_service_test_result hastr
                LEFT JOIN  hms.service_result_header hcsrh ON hcsrh.id=hastr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
                WHERE hastr.result_header_id = ? AND hastr.is_deleted = FALSE AND hastr.is_active = TRUE
            """
        return jdbcClient.sql(sql)
            .param(resultHeaderId)
            .query().listOfRows()
    }

    fun getAllResultHeaderByRegisterId(
        registerId: UUID,
        resultHeaderStatus: String,
        serviceTypeCode: String
    ): List<UUID> {
        return jdbcClient.sql(
            """
        SELECT h.id
        FROM hms.register r
            JOIN hms.register_order ro on r.id = ro.register_id and ro.is_deleted = false and ro.is_active = true
            JOIN hms.service_result_header h on ro.id = h.register_order_id and h.is_deleted = false and h.is_active = true
            JOIN system.sys_service_group serviceGroup on h.service_group_id = serviceGroup.id and serviceGroup.is_deleted = false
            JOIN system.sys_category serviceType on serviceGroup.type_id = serviceType.id and serviceType.is_deleted = false 
        WHERE r.id = :registerId
        AND serviceType.code = :serviceTypeCode
        """
        )
            .param("registerId", registerId)
            .param("serviceTypeCode", serviceTypeCode)
            .query(UUID::class.java)
            .list()
    }

}