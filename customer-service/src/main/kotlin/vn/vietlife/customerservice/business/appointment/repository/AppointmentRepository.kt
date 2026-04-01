package vn.vietlife.customerservice.business.appointment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.customer.AppointmentStatus
import vn.vietlife.customerservice.business.appointment.dto.request.CountAppointmentDTO
import vn.vietlife.customerservice.business.appointment.dto.request.SearchAppointmentRequestDTO
import vn.vietlife.customerservice.business.appointment.dto.response.projection.AppointmentProjection
import vn.vietlife.customerservice.business.appointment.entity.Appointment
import java.util.*

interface AppointmentRepository : JpaRepository<Appointment, UUID> {

    @Query(
        """
        select apm.id                as id,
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
               social.name           as customerSocialName,
               apm.customer_add      as customerAdd,
               apm.customer_add_id   as customerAddId,
               apm.customer_full_add as customerFullAdd,
               apm.register_type     as registerType,
               apm.time_appointment  as timeAppointment,
               apm.note              as note,
               apm.status            as status,
               apm.time_accept       as timeAccept,
               (
                select string_agg(
                    case
                        when ss.name is not null and doctor.full_name is not null then ss.name || ' - ' || doctor.full_name
                        when ss.name is not null then ss.name
                        when doctor.full_name is not null then doctor.full_name
                        else ''
                      end,'; '
                )
                from  hms.appointment_detail ad
                     left join system.sys_service ss on ad.service_id = ss.id and ss.is_deleted = false and ss.is_active = true
                     left join system.sys_employee doctor on ad.emp_service = doctor.id and doctor.is_deleted = false and doctor.is_active = true
                     where  apm.id = ad.appointment_id and ad.is_deleted = false and ad.is_active = true
                )                   as serviceDoctor,
                apm.canceled_at as canceledAt,
                apm.canceled_by as canceledById,
                apm.accepted_by as acceptedById,
                cancelEmployee.full_name as canceledByName,
                acceptEmployee.full_name as acceptedByName
        from hms.appointments apm
             left join system.sys_category gender
                       on apm.gender_id = gender.id and gender.is_active = true and gender.is_deleted = false
             left join system.sys_category resource
                       on apm.resource_id = resource.id and resource.is_active = true and resource.is_deleted = false
             left join system.sys_category social
                       on apm.customer_social = social.id and social.is_active = true and social.is_deleted = false
             left join system.sys_employee employee on apm.emp_received_id = employee.id
             left join system.sys_employee cancelEmployee on apm.canceled_by = cancelEmployee.id
             left join system.sys_employee acceptEmployee on apm.accepted_by = acceptEmployee.id
        where apm.is_deleted = false
        and (coalesce(:#{#search.resourceId},null) is null or apm.resource_id = :#{#search.resourceId})
        and (coalesce(:#{#search.empReceivedId},null) is null or apm.emp_received_id = :#{#search.empReceivedId})
        and (coalesce(:#{#search.status},null) is null or apm.status = cast(:#{#search.status?.name} as hms.appointment_status) )
        and (coalesce(:#{#search.customerName},null) is null or lower(apm.customer_name) like concat('%',lower(:#{#search.customerName}),'%') )
        and (coalesce(:#{#search.customerPhone},null) is null or lower(apm.customer_phone) like concat('%',lower(:#{#search.customerPhone}),'%') )
        and (coalesce(:#{#search.timeAppointmentFrom},null) is null or date(apm.time_appointment) >= :#{#search.timeAppointmentFrom} )
        and (coalesce(:#{#search.timeAppointmentTo},null) is null or date(apm.time_appointment) <= :#{#search.timeAppointmentTo} )
        and (coalesce(:#{#search.siteId},null) is null or apm.site_id = :#{#search.siteId} )
        and (
            coalesce(:#{#search.empDoctorId}, null) is null
            or exists (
                select 1
                from hms.appointment_detail ad
                where ad.appointment_id = apm.id
                  and ad.emp_service = :#{#search.empDoctorId}
                  and ad.is_deleted = false
                  and ad.is_active = true
            )
        )
    """, countQuery = """
        select count(1)
        from hms.appointments apm
        where apm.is_deleted = false
        and (coalesce(:#{#search.resourceId},null) is null or apm.resource_id = :#{#search.resourceId})
        and (coalesce(:#{#search.empReceivedId},null) is null or apm.emp_received_id = :#{#search.empReceivedId})
        and (coalesce(:#{#search.status},null) is null or apm.status = cast(:#{#search.status?.name} as hms.appointment_status) )
        and (coalesce(:#{#search.customerName},null) is null or lower(apm.customer_name) like concat('%',lower(:#{#search.customerName}),'%') )
        and (coalesce(:#{#search.customerPhone},null) is null or lower(apm.customer_phone) like concat('%',lower(:#{#search.customerPhone}),'%') )
        and (coalesce(:#{#search.timeAppointmentFrom},null) is null or date(apm.time_appointment) >= :#{#search.timeAppointmentFrom} )
        and (coalesce(:#{#search.timeAppointmentTo},null) is null or date(apm.time_appointment) <= :#{#search.timeAppointmentTo} )
        and (coalesce(:#{#search.siteId},null) is null or apm.site_id = :#{#search.siteId} )       
        and (
            coalesce(:#{#search.empDoctorId}, null) is null
            or exists (
                select 1
                from hms.appointment_detail ad
                where ad.appointment_id = apm.id
                  and ad.emp_service = :#{#search.empDoctorId}
                  and ad.is_deleted = false
                  and ad.is_active = true
            )
        )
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
            select apd.appointment_id as appointment_id, string_agg(e.full_name,', ') as doctorNames
            from hms.appointment_detail apd 
                left join system.sys_employee e on apd.emp_service = e.id and e.is_deleted = false and e.is_active = true
            where apd.is_deleted = false and apd.is_active = true
            group by apd.appointment_id
        )  
        select apm.id                as id,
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
               social.name           as customerSocialName,
               apm.customer_add      as customerAdd,
               apm.customer_add_id   as customerAddId,
               apm.customer_full_add as customerFullAdd,
               apm.register_type     as registerType,
               apm.time_appointment  as timeAppointment,
               apm.note              as note,
               apm.status            as status,
               apm.time_accept       as timeAccept,
               case 
                    when apm.register_id is not null then true
                    else false
               end                  as appointmentResult,
                da.doctorNames      as doctorNames
        from hms.appointments apm
             left join system.sys_category gender
                       on apm.gender_id = gender.id and gender.is_active = true and gender.is_deleted = false
             left join system.sys_category resource
                       on apm.resource_id = resource.id and resource.is_active = true and resource.is_deleted = false
             left join system.sys_category social
                       on apm.customer_social = social.id and social.is_active = true and social.is_deleted = false
             left join system.sys_employee employee on apm.emp_received_id = employee.id
             left join detailAgg da on apm.id = da.appointment_id 
        where apm.is_deleted = false
        and apm.customer_id = :customerId
        and apm.status  != cast(:#{#apmStatusCreating.name} as hms.appointment_status)
    """, countQuery = """
        select count(1)
        from hms.appointments apm
        where apm.is_deleted = false
        and apm.customer_id = :customerId
        and apm.status != cast(:#{#apmStatusCreating.name} as hms.appointment_status)
        """,
        nativeQuery = true
    )
    fun getAppointmentByCustomerId(
        customerId: UUID,
        pageable: Pageable,
        apmStatusCreating: AppointmentStatus = AppointmentStatus.CREATING,
        apmStatusCanceled: AppointmentStatus = AppointmentStatus.CANCELED
    ): Page<AppointmentProjection>

    @Query(
        """
        select count(a.id) as countId
        from hms.appointments a
            left join hms.appointment_detail ad on a.id = ad.appointment_id and a.is_deleted = false and a.is_active = true
        where (coalesce(:#{#request.appointmentId},null) is null or a.id != :#{#request.appointmentId})
        and ad.service_id = :#{#request.serviceId}
        and ad.emp_service = :#{#request.empService}
        and to_char(a.time_appointment, 'YYYY-MM-DD HH24:MI') = to_char(to_timestamp(:#{#request.timeAppointment}, 
                    'YYYY-MM-DD"T"HH24:MI:SS'), 'YYYY-MM-DD HH24:MI')
        and ad.is_deleted = false
        and ad.is_active = true
    """, nativeQuery = true
    )
    fun countAppointmentCheckingTimeAppointment(request: CountAppointmentDTO): Int
}