package vn.vietlife.customerservice.business.appointment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.appointment.dto.request.SearchAppointmentRequestDTO
import vn.vietlife.customerservice.business.appointment.dto.response.projection.AppointmentProjection
import vn.vietlife.customerservice.business.appointment.entity.Appointment
import vn.vietlife.customerservice.business.appointment.entity.AppointmentStatus
import java.util.*

interface AppointmentRepository : JpaRepository<Appointment, UUID> {

    @Query(
        """
        SELECT apm.id                as id,
               apm.emp_received_id   as empReceivedId,
               employee.full_name    as empReceivedName,
               apm.resource_id       as resourceId,
               resource.name         as resourceName,
               apm.referrer          as referrer,
               apm.phone_booking     as phoneBooking,
               apm.time_booking      as timeBooking,
               apm.customer_id       as customerId,
               apm.customer_name     as customerName,
               apm.date_of_birth     as dateOfBirth,
               apm.year_of_birth     as yearOfBirth,
               apm.age               as age,
               apm.gender_id         as genderId,
               gender.name           as genderName,
               apm.customer_phone    as customerPhone,
               apm.customer_email    as customerEmail,
               apm.customer_social   as customerSocial,
               apm.customer_add      as customerAdd,
               apm.customer_add_id   as customerAddId,
               apm.customer_full_add AS customerFullAdd,
               apm.register_type     as registerType,
               apm.time_appointment  as timeAppointment,
               apm.note              as Note,
               apm.status            as Status,
               apm.time_accept       as timeAccept,
               (
                SELECT string_agg(
                    case
                        when ss.name IS NOT NULL AND doctor.name IS NOT NULL then ss.name || ' - ' || doctor.name
                        when ss.name IS NOT NULL then ss.name
                        when doctor.name IS NOT NULL then doctor.name
                        else ''
                      end,'; '
                )
                from  hms.appointment_detail ad
                     LEFT JOIN system.sys_service ss ON ad.service_id = ss.id AND ss.is_deleted = false AND ss.is_active = true
                     LEFT JOIN system.sys_employee doctor ON ad.emp_service = doctor.id AND doctor.is_deleted = false AND doctor.is_active = true
                     where  apm.id = ad.appointment_id AND ad.is_deleted = false AND ad.is_active = true
                )                   as serviceDoctor
        FROM hms.appointments apm
             LEFT JOIN system.sys_category gender
                       ON apm.gender_id = gender.id AND gender.is_active = true AND gender.is_deleted = false
             LEFT JOIN system.sys_category resource
                       ON apm.resource_id = resource.id AND resource.is_active = true AND resource.is_deleted = false
             LEFT JOIN system.sys_employee employee ON apm.emp_received_id = employee.id
        WHERE apm.is_deleted = false
        AND (COALESCE(:#{#search.resourceId}, NULL) IS NULL OR apm.resource_id = :#{#search.resourceId})
        AND (COALESCE(:#{#search.empReceivedId}, NULL) IS NULL OR apm.emp_received_id = :#{#search.empReceivedId})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR apm.status = :#{#search.status})
        AND (COALESCE(:#{#search.customerName}, NULL) IS NULL OR LOWER(UNACCENT(apm.customer_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.customerName}, '%')))
        AND (COALESCE(:#{#search.customerPhone}, NULL) IS NULL OR LOWER(UNACCENT(apm.customer_phone)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.customerPhone}, '%')))
        AND (COALESCE(:#{#search.timeAppointmentFrom}, NULL) IS NULL OR date(apm.time_appointment) >= :#{#search.timeAppointmentFrom})
        AND (COALESCE(:#{#search.timeAppointmentTo}, NULL) IS NULL OR date(apm.time_appointment) <= :#{#search.timeAppointmentTo})
    """, countQuery = """
        SELECT count(1)
        FROM hms.appointments apm
        WHERE apm.is_deleted = false
        AND (COALESCE(:#{#search.resourceId}, NULL) IS NULL OR apm.resource_id = :#{#search.resourceId})
        AND (COALESCE(:#{#search.empReceivedId}, NULL) IS NULL OR apm.emp_received_id = :#{#search.empReceivedId})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR apm.status = :#{#search.status})
        AND (COALESCE(:#{#search.customerName}, NULL) IS NULL OR LOWER(UNACCENT(apm.customer_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.customerName}, '%')))
        AND (COALESCE(:#{#search.customerPhone}, NULL) IS NULL OR LOWER(UNACCENT(apm.customer_phone)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.customerPhone}, '%')))
        AND (COALESCE(:#{#search.timeAppointmentFrom}, NULL) IS NULL OR date(apm.time_appointment) >= :#{#search.timeAppointmentFrom})
        AND (COALESCE(:#{#search.timeAppointmentTo}, NULL) IS NULL OR date(apm.time_appointment) <= :#{#search.timeAppointmentTo})
    """,
        nativeQuery = true
    )
    fun search(
        search: SearchAppointmentRequestDTO,
        pageable: Pageable
    ): Page<AppointmentProjection>

    fun findFirstByIdAndIsActiveTrueAndIsDeletedFalse(id: UUID): Appointment

    @Query(
        """
        with detailAgg as(
            SELECT apd.appointment_id AS appointment_id, string_agg(e.full_name,', ') AS doctorNames
            FROM hms.appointment_detail apd 
                LEFT JOIN system.sys_employee e ON apd.emp_service = e.id AND e.is_deleted = false AND e.is_active = true
            WHERE apd.is_deleted = false AND apd.is_active = true
            GROUP BY apd.appointment_id
        )  
        SELECT apm.id                as id,
               apm.emp_received_id   as empReceivedId,
               employee.full_name    as empReceivedName,
               apm.resource_id       as resourceId,
               resource.name         as resourceName,
               apm.referrer          as referrer,
               apm.phone_booking     as phoneBooking,
               apm.time_booking      as timeBooking,
               apm.customer_id       as customerId,
               apm.customer_name     as customerName,
               apm.date_of_birth     as dateOfBirth,
               apm.year_of_birth     as yearOfBirth,
               apm.age               as age,
               apm.gender_id         as genderId,
               gender.name           as genderName,
               apm.customer_phone    as customerPhone,
               apm.customer_email    as customerEmail,
               apm.customer_social   as customerSocial,
               apm.customer_add      as customerAdd,
               apm.customer_add_id   as customerAddId,
               apm.customer_full_add AS customerFullAdd,
               apm.register_type     as registerType,
               apm.time_appointment  as timeAppointment,
               apm.note              as note,
               apm.status            as status,
               apm.time_accept       as timeAccept,
               case 
                    when apm.register_id IS NOT NULL then true
                    else false
               end                  as appointmentResult,
                da.doctorNames      as doctorNames
        FROM hms.appointments apm
             LEFT JOIN system.sys_category gender
                       ON apm.gender_id = gender.id AND gender.is_active = true AND gender.is_deleted = false
             LEFT JOIN system.sys_category resource
                       ON apm.resource_id = resource.id AND resource.is_active = true AND resource.is_deleted = false
             LEFT JOIN system.sys_employee employee ON apm.emp_received_id = employee.id
             LEFT JOIN detailAgg da ON apm.id = da.appointment_id 
        WHERE apm.is_deleted = false
        AND apm.customer_id = :customerId
        AND apm.status  != :apmStatusCreating
    """, countQuery = """
        SELECT count(1)
        FROM hms.appointments apm
        WHERE apm.is_deleted = false
        AND apm.customer_id = :customerId
        AND apm.status != :apmStatusCreating
        """,
        nativeQuery = true
    )
    fun getAppointmentByCustomerId(
        customerId: UUID,
        pageable: Pageable,
        apmStatusCreating: AppointmentStatus = AppointmentStatus.CREATING,
        apmStatusCanceled: AppointmentStatus = AppointmentStatus.CANCELED
    ): Page<AppointmentProjection>
}