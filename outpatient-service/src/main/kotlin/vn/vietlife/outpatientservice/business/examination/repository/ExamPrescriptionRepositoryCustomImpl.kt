package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.examination.dto.request.PrescriptionHistoriesByRegisterSearch

@Repository
class ExamPrescriptionRepositoryCustomImpl: ExamPrescriptionRepositoryCustom {

    override fun buildExportSql(
        searchModel: PrescriptionHistoriesByRegisterSearch,
        type: String,
        userStatus: String,
        params: MutableList<Any>
    ): String {
        val sql = StringBuilder()

        sql.append(
            """
        SELECT 
            r.site_id              AS siteId,
            s.name                 AS siteName,
            r.id                   AS registerId,
            r.code                 AS registerCode,
            e.id                   AS examId,
            e.exam_number          AS examCode,
            ep.type                AS type,
            ep.id                  AS prescriptionId,
            ep.code                AS prescriptionCode,
            ep.prescription_date   AS prescriptionDate,
            ep.status              AS prescriptionStatus,
            e.exam_status          AS examStatus,
            e.doctor_id            AS doctorId,
            emp.full_name          AS doctorName,
            psd.created_at         AS dispensingDate,
            psd.delivery_person_id AS dispenserId,
            dp.full_name           AS dispenserName,
            epd.item_id            AS pharmaId,
            p.name                 AS pharmaName,
            epd.total_qty          AS pharmaQuantity,
            epd.unit_use           AS pharmaUnitUseId,
            unitUse.name           AS pharmaUnitUseName

        FROM hms.exam_prescription ep

        LEFT JOIN hms.exam_prescription_detail epd 
            ON epd.prescription_id = ep.id 

        LEFT JOIN system.sys_pharma p 
            ON epd.item_id = p.id 
            AND p.is_deleted = false 
            AND p.is_active = true

        LEFT JOIN system.sys_category unitUse 
            ON unitUse.id = epd.unit_use 
            AND unitUse.is_deleted = false 
            AND unitUse.is_active = true

        LEFT JOIN hms.exam e 
            ON e.id = ep.exam_id 
            AND e.is_deleted = false 
            AND e.is_active = true

        LEFT JOIN hms.register r 
            ON r.id = e.register_id 
            AND r.is_deleted = false 
            AND r.is_active = true

        LEFT JOIN system.sys_employee emp 
            ON emp.id = e.doctor_id 
            AND emp.is_deleted = false 
            AND emp.is_active = true

        LEFT JOIN hms.pharma_document_pres pds 
            ON pds.prescription_id = ep.id 
            AND pds.register_id = r.id

        LEFT JOIN hms.pharma_stock_document psd 
            ON psd.id = pds.psd_id 
            AND psd.is_deleted = false 
            AND psd.is_active = true

        LEFT JOIN system.sys_site s 
            ON r.site_id = s.id 
            AND s.is_deleted = false 
            AND s.is_active = true

        LEFT JOIN system.sys_user u 
            ON psd.delivery_person_id = u.id 
            AND u.status = CAST(? AS system.user_status)

        LEFT JOIN system.sys_employee dp 
            ON u.employee_id = dp.id 
            AND dp.is_deleted = false 
            AND dp.is_active = true

        WHERE ep.type = CAST(? AS hms.exam_prescription_type)
        """
        )

        params.add(userStatus)
        params.add(type)


        if (searchModel.registerId != null) {
            sql.append(" AND r.id = ? ")
            params.add(searchModel.registerId)
        }

        if (!searchModel.keyword.isNullOrBlank() && searchModel.keyword != "null") {
            sql.append(
                """
            AND unaccent(lower(ep.code)) ILIKE unaccent(lower(?))
            """.trimIndent()
            )
            params.add("%${searchModel.keyword!!.trim()}%")
        }

        sql.append(" ORDER BY ep.prescription_date DESC ")

        return sql.toString()
    }

}
