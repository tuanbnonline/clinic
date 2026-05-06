package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewEntity
import java.util.*

interface ExamOverviewRepository : JpaRepository<ExamOverviewEntity, UUID> {
    fun findByExamId(examId: UUID): ExamOverviewEntity?

    @Query(
        """
        WITH patient_registers AS (
            SELECT
                r.id AS register_id,
                r.patient_id,
                r.created_at,
                ROW_NUMBER() OVER (
                    PARTITION BY r.patient_id
                    ORDER BY r.created_at DESC
                ) AS rn_register
            FROM hms.register r
            WHERE r.patient_id = :patientId
        ),
        second_latest_register AS (
            SELECT
                pr.patient_id,
                pr.register_id
            FROM patient_registers pr
            WHERE pr.rn_register = 2
        ),
        latest_exam_in_second_register AS (
            SELECT
                e.id AS exam_id,
                e.register_id,
                e.created_at,
                ROW_NUMBER() OVER (
                    PARTITION BY e.register_id
                    ORDER BY e.created_at DESC
                ) AS rn_exam
            FROM hms.exam e
            JOIN second_latest_register s
                ON s.register_id = e.register_id
        )
        SELECT
            eo.past_medical_history
        FROM second_latest_register s
        JOIN latest_exam_in_second_register le
            ON le.register_id = s.register_id
           AND le.rn_exam = 1
        JOIN hms.exam_overview eo
            ON eo.exam_id = le.exam_id
    """, nativeQuery = true
    )
    fun findLatestPastMedicalHistoryByPatientId(patientId: UUID): String?
}