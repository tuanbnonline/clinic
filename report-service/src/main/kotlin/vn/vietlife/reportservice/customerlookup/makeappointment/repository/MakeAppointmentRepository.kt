package vn.vietlife.reportservice.customerlookup.makeappointment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.reportservice.customerlookup.makeappointment.dto.request.MakeAppointmentSearchRequest
import vn.vietlife.reportservice.customerlookup.makeappointment.dto.response.MakeAppointmentProjection
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import java.util.UUID

interface MakeAppointmentRepository: JpaRepository<PrintReportEntity, UUID> {

    @Query(
        value = """
         SELECT
            DISTINCT on (ad.id, a.time_booking)
            resourceCat.name AS resourceName,
            a.phone_booking AS phoneBooking,
            makeAppEmpStaff.name AS makeAppEmpStaff,
            CASE
                WHEN service.name IS NULL AND makeAppEmpDoctor.name IS NULL THEN NULL
                ELSE COALESCE(service.name, '') ||
                     CASE WHEN service.name IS NOT NULL AND makeAppEmpDoctor.name IS NOT NULL THEN ' - ' ELSE '' END ||
                     COALESCE(makeAppEmpDoctor.name, '')
                END AS serviceName,
            a.time_booking AS timeBooking,
            a.time_appointment AS timeAppointment,
            CASE a.status
                WHEN 'CREATING' THEN 'Đang tạo'
                WHEN 'CONFIRMED' THEN 'Đã xác nhận'
                WHEN 'COMPLETED' THEN 'Hoàn thành'
                WHEN 'CANCELED' THEN 'Đã hủy'
                ELSE a.status::text
            END::text AS status, 
            a.time_accept AS timeAccept
          FROM hms.appointment_detail ad
            LEFT JOIN hms.appointments a on a.id = ad.appointment_id
            LEFT JOIN hms.patient p on p.id = a.customer_id
            LEFT JOIN hms.register reg ON  reg.patient_id = p.id
            LEFT JOIN system.sys_category resourceCat on resourceCat.id = a.resource_id
            LEFT JOIN system.sys_employee makeAppEmpStaff on makeAppEmpStaff.id = a.emp_received_id
            LEFT JOIN system.sys_service service ON service.id = ad.service_id
            LEFT JOIN system.sys_employee makeAppEmpDoctor on makeAppEmpDoctor.id = ad.emp_service
            LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
         WHERE p.is_deleted = FALSE
          AND p.is_active = TRUE
          AND a.is_deleted = FALSE
          AND a.is_active = TRUE
          AND ad.is_deleted = FALSE
          AND ad.is_active = TRUE
          AND (coalesce(:#{#searchParam.customerCode},null) is null or p.code ILIKE CONCAT('%', lower(:#{#searchParam.customerCode}), '%'))
          AND (coalesce(:#{#searchParam.customerName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
          AND (coalesce(:#{#searchParam.customerGender},null) is null or gender_cat.id = :#{#searchParam.customerGender})
          AND (coalesce(:#{#searchParam.customerDob},null) is null or p.date_of_birth = :#{#searchParam.customerDob})
          AND (coalesce(:#{#searchParam.customerPhone},null) is null or p.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.customerPhone}), '%'))
          AND (coalesce(:#{#searchParam.customerAddress},null) is null or reg.address_detail ILIKE CONCAT('%', lower(:#{#searchParam.customerAddress}), '%'))
          AND (coalesce(:#{#searchParam.registerDateStart},null) is null or reg.register_date >= :#{#searchParam.registerDateStart})
          AND (coalesce(:#{#searchParam.registerDateEnd},null) is null or reg.register_date <= :#{#searchParam.registerDateEnd})
        ORDER BY a.time_booking DESC
    """,
        countQuery = """
        SELECT COUNT(DISTINCT ad.id)
        FROM hms.appointment_detail ad
            LEFT JOIN hms.appointments a on a.id = ad.appointment_id
            LEFT JOIN hms.patient p on p.id = a.customer_id
            LEFT JOIN hms.register reg ON  reg.patient_id = p.id
            LEFT JOIN system.sys_category resourceCat on resourceCat.id = a.resource_id
            LEFT JOIN system.sys_employee makeAppEmpStaff on makeAppEmpStaff.id = a.emp_received_id
            LEFT JOIN system.sys_service service ON service.id = ad.service_id
            LEFT JOIN system.sys_employee makeAppEmpDoctor on makeAppEmpDoctor.id = ad.emp_service
            LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
         WHERE p.is_deleted = FALSE
          AND p.is_active = TRUE
          AND a.is_deleted = FALSE
          AND a.is_active = TRUE
          AND ad.is_deleted = FALSE
          AND ad.is_active = TRUE
          AND (coalesce(:#{#searchParam.customerCode},null) is null or p.code ILIKE CONCAT('%', lower(:#{#searchParam.customerCode}), '%'))
          AND (coalesce(:#{#searchParam.customerName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
          AND (coalesce(:#{#searchParam.customerGender},null) is null or gender_cat.id = :#{#searchParam.customerGender})
          AND (coalesce(:#{#searchParam.customerDob},null) is null or p.date_of_birth = :#{#searchParam.customerDob})
          AND (coalesce(:#{#searchParam.customerPhone},null) is null or p.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.customerPhone}), '%'))
          AND (coalesce(:#{#searchParam.customerAddress},null) is null or reg.address_detail ILIKE CONCAT('%', lower(:#{#searchParam.customerAddress}), '%'))
          AND (coalesce(:#{#searchParam.registerDateStart},null) is null or reg.register_date >= :#{#searchParam.registerDateStart})
          AND (coalesce(:#{#searchParam.registerDateEnd},null) is null or reg.register_date <= :#{#searchParam.registerDateEnd})
    """,
        nativeQuery = true
    )
    fun makeAppointmentSearch(
        searchParam: MakeAppointmentSearchRequest,
        pageable: Pageable
    ): Page<MakeAppointmentProjection>

}