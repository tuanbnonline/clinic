package vn.vietlife.customerservice.business.appointment.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.appointment.dto.response.projection.AppointmentDetailProjection
import vn.vietlife.customerservice.business.appointment.entity.AppointmentDetail
import java.util.*

interface AppointmentDetailRepository : JpaRepository<AppointmentDetail, UUID> {
    fun findByAppointmentIdAndIsActiveAndIsDeleted(
        appointmentId: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): MutableList<AppointmentDetail>

    fun findAllByAppointmentIdAndIsActiveAndIsDeleted(
        appointmentId: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): MutableList<AppointmentDetail>

    @Query(
        """
        select *,s.name as serviceName,
        s.code as serviceCode,
         sg.name as serviceGroupName,
         st.name as serviceTypeName,
         st.id as serviceTypeId,
         st.code as serviceTypeCode,
         e.full_name as empServiceName
        from hms.appointment_detail ad
            left join system.sys_service s on ad.service_id = s.id and s.is_deleted = false
            left join system.sys_service_group sg on ad.service_group_id = sg.id and sg.is_deleted = false
            left join system.sys_category st on sg.type_id = st.id and st.is_deleted = false
            left join system.sys_employee e on e.id = ad.emp_service and e.is_deleted = false
        where ad.appointment_id = :appointmentId
        and ad.is_deleted = false
    """, nativeQuery = true
    )
    fun getAllByAppointmentId(appointmentId: UUID): List<AppointmentDetailProjection>
    fun getAppointmentDetailsByAppointmentId(appointmentId: UUID): List<AppointmentDetail>
    fun getAppointmentDetailsByAppointmentIdAndIsDeleted(
        appointmentId: UUID,
        isDeleted: Boolean = false,
    ): MutableList<AppointmentDetail>
}