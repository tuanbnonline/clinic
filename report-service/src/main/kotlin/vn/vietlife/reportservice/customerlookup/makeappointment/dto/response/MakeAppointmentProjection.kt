package vn.vietlife.reportservice.customerlookup.makeappointment.dto.response

import java.time.LocalDate

interface MakeAppointmentProjection {
    fun getResourceName(): String?
    fun getPhoneBooking(): String?
    fun getMakeAppEmpStaff(): String?
    fun getServiceName(): String?
    fun getMakeAppEmpDoctor(): String?
    fun getTimeBooking(): LocalDate?
    fun getTimeAppointment(): LocalDate?
    fun getStatus(): String?
    fun getTimeAccept(): LocalDate?
}