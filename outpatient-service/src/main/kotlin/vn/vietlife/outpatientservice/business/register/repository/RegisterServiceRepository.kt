package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.response.IOutpatientVisit
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity

interface RegisterServiceRepository : JpaRepository<RegisterServiceEntity, Long> {
    @Query(
        """
            SELECT r.code          AS registerCode,
                   p.id            AS patientId,
                   p.code          AS pid,
                   p.full_name     AS fullName,
                   p.gender        AS genderId,
                   gender.name     AS genderName,
                   p.phone_number  AS phoneNumber,
                   p.full_address  AS address,
                   p.id_num        AS citizenId,
                   r.prioritize    AS priority,
                   r.priority_type AS priorityId,
                   priority.name   AS priorityName,
                   ''              AS diagnosis,
                   0               AS treatmentPlanId,
                   ''              AS treatmentPlanName,
                   r.status        AS examinationStatus,
                   rs.service_id   AS serviceId,
                   s.name          AS serviceName,
                   0               AS doctorId,
                   ''              AS doctorName,
                   r.create_at     AS createdAt,
                   r.register_type AS registerType
            FROM hms.his_register_service rs
                     LEFT JOIN hms.his_patient p ON rs.patient_id = p.id
                     LEFT JOIN hms.his_register r ON rs.register_id = r.id
                     LEFT JOIN system.sys_category gender ON p.gender = gender.id
                     LEFT JOIN system.sys_category priority ON r.priority_type = priority.id
                     LEFT JOIN system.sys_service s ON rs.service_id = s.id
    """, nativeQuery = true
    )
    fun search(): List<IOutpatientVisit>

    @Query(
        """
            SELECT r.code          AS registerCode,
                   p.id            AS patientId,
                   p.code          AS pid,
                   p.full_name     AS fullName,
                   p.gender        AS genderId,
                   gender.name     AS genderName,
                   p.phone_number  AS phoneNumber,
                   p.full_address  AS address,
                   p.id_num        AS citizenId,
                   r.prioritize    AS priority,
                   r.priority_type AS priorityId,
                   priority.name   AS priorityName,
                   ''              AS diagnosis,
                   0               AS treatmentPlanId,
                   ''              AS treatmentPlanName,
                   r.status        AS examinationStatus,
                   rs.service_id   AS serviceId,
                   s.name          AS serviceName,
                   0               AS doctorId,
                   ''              AS doctorName,
                   r.create_at     AS createdAt,
                   r.register_type AS registerType
            FROM hms.his_register_service rs
                     LEFT JOIN hms.his_patient p ON rs.patient_id = p.id
                     LEFT JOIN hms.his_register r ON rs.register_id = r.id
                     LEFT JOIN system.sys_category gender ON p.gender = gender.id
                     LEFT JOIN system.sys_category priority ON r.priority_type = priority.id
                     LEFT JOIN system.sys_service s ON rs.service_id = s.id
            WHERE r.code = :registerCode
    """, nativeQuery = true
    )
    fun getByCode(registerCode: String): IOutpatientVisit
}