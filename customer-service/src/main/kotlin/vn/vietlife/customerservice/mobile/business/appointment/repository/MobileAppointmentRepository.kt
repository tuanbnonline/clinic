package vn.vietlife.customerservice.mobile.business.appointment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.customerservice.business.appointment.entity.Appointment
import vn.vietlife.customerservice.mobile.business.appointment.dto.request.SearchAppointmentRequest
import vn.vietlife.customerservice.mobile.business.appointment.dto.response.SearchAppointmentProjection
import java.time.LocalDateTime
import java.util.UUID

@Repository
interface MobileAppointmentRepository : JpaRepository<Appointment, UUID> {

    @Query(
        value = """
               select
                   apm.id                as id,
                   apm.customer_name     as customerName,
                   apm.phone_booking     as phoneBooking,
                   apm.time_appointment  as timeAppointment,
                   'service_combo'       as serviceCombo,
                  (
                    select string_agg(
                        case
                            when ss.name is not null and doctor.full_name is not null then ss.name || ' - ' || doctor.full_name
                            when ss.name is not null then ss.name
                            when doctor.full_name is not null then doctor.full_name
                          end,'; '
                    )
                    from  hms.appointment_detail ad
                         left join system.sys_service ss on ad.service_id = ss.id and ss.is_deleted = false and ss.is_active = true
                         left join system.sys_employee doctor on ad.emp_service = doctor.id and doctor.is_deleted = false and doctor.is_active = true
                         where  apm.id = ad.appointment_id and ad.is_deleted = false and ad.is_active = true
                    )                   as serviceDoctor,
                   'reasonForVisit'         as reasonForVisit,
                    apm.note              as note
                from hms.appointments apm
                where apm.is_deleted = false
                    and apm.is_active = true
                    and apm.phone_booking = :#{#request.phone}
                    AND (coalesce(:fromDate,null) is null or apm.time_appointment >= :fromDate)
                    AND (coalesce(:toDate,null) is null or apm.time_appointment <= :toDate)
                ORDER BY apm.time_appointment desc
        """,
        countQuery = """
               select
                   count(*)
                from hms.appointments apm
                where apm.is_deleted = false
                    and apm.is_active = true
                    and apm.phone_booking = :#{#request.phone}
                    AND (coalesce(:fromDate,null) is null or apm.time_appointment >= :fromDate)
                    AND (coalesce(:toDate,null) is null or apm.time_appointment <= :toDate)
        """,
        nativeQuery = true
    )
    fun search(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        request: SearchAppointmentRequest,
        pageable: Pageable
    ): Page<SearchAppointmentProjection>

}