package vn.vietlife.customerservice.business.appointment.service

import jakarta.servlet.http.HttpServletResponse
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.customer.AppointmentStatus
import vn.vietlife.customerservice.business.appointment.dto.import.AppointmentListDTO
import vn.vietlife.customerservice.business.appointment.dto.request.AppointmentRequestDTO
import vn.vietlife.customerservice.business.appointment.dto.request.AppointmentRequestDetailDTO
import vn.vietlife.customerservice.business.appointment.dto.request.SearchAppointmentRequestDTO
import vn.vietlife.customerservice.business.appointment.dto.response.AppointmentDTO
import vn.vietlife.customerservice.business.appointment.dto.response.AppointmentDetailDTO
import vn.vietlife.customerservice.business.appointment.dto.response.projection.AppointmentProjection
import vn.vietlife.customerservice.business.appointment.entity.Appointment
import vn.vietlife.customerservice.business.appointment.entity.AppointmentDetail
import vn.vietlife.customerservice.business.appointment.exception.AppointmentNotFoundException
import vn.vietlife.customerservice.business.appointment.repository.AppointmentRepository
import vn.vietlife.customerservice.ultil.DateFormat
import vn.vietlife.customerservice.ultil.EasyExcelUtil
import vn.vietlife.customerservice.ultil.GenericMapper
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.number.NumberService
import java.time.LocalDateTime
import java.util.*

@Service
@Transactional
class AppointmentService(
    private val appointmentRepository: AppointmentRepository,
    private val appointmentDetailService: AppointmentDetailService,
    private val modelMapper: ModelMapper,
    private val numberService: NumberService,
    private val requestUtils: RequestUtils,
) {

    fun search(search: SearchAppointmentRequestDTO, pageable: Pageable): Page<AppointmentProjection> {
        return appointmentRepository.search(search.apply {
            siteId = requestUtils.getSiteId()
        }, pageable)
    }

    fun getById(id: UUID): Appointment {
        return appointmentRepository.findFirstByIdAndIsActiveTrueAndIsDeletedFalse(id)
    }

    fun getByIdMoreDetail(id: UUID): AppointmentDTO {
        val appointment = getById(id)
        val services = appointmentDetailService.getAllByAppointmentId(id)
        return AppointmentDTO(appointment).apply {
            this.services = services.map { modelMapper.map(it, AppointmentDetailDTO::class.java) }
        }
    }

    fun createAppointment(request: AppointmentRequestDTO): Appointment {
        //Update dich vu

        return appointmentRepository.save(
            modelMapper.map(request, Appointment::class.java)
        ).also {
            if (!request.services.isNullOrEmpty()) {
                createDetailAppointments(it.id!!, request.services!!)
            }
        }
    }

    fun updateAppointment(id: UUID, request: AppointmentRequestDTO): Appointment {
        return getById(id).run {
            modelMapper.map(request, this)
            appointmentRepository.save(this)
        }.apply {
            updateDetailAppointment(id, request.services!!)
        }
    }

    fun createDetailAppointments(
        appointmentId: UUID,
        services: List<AppointmentRequestDetailDTO>,
    ): List<AppointmentDetail> {
        return appointmentDetailService.createAll(appointmentId, services)
    }

    //TODO: tối ưu bằng cách chỉ lưu những gì thay đổi
    fun updateDetailAppointment(appointmentId: UUID, services: List<AppointmentRequestDetailDTO>) {
        appointmentDetailService.deleteAllByAppointmentId(appointmentId)
        createDetailAppointments(appointmentId, services)
    }

    fun confirmAppointment(id: UUID): Appointment {
        return getById(id).apply {
            this.status = AppointmentStatus.CONFIRMED
            this.timeAccept = LocalDateTime.now()
            appointmentRepository.save(this)
        }
    }

    fun cancelAppointment(id: UUID): Appointment {
        return getById(id).apply {
            this.status = AppointmentStatus.CANCELED
            appointmentRepository.save(this)
        }
    }

    fun deleteById(id: UUID): Appointment {
        return getById(id).apply {
            this.isDeleted = true
            appointmentRepository.save(this)
        }
    }

    fun assignRegisterToAppointmentAndComplete(id: UUID, registerId: UUID): Appointment {
        return getById(id).run {
            this.registerId = registerId
            this.status = AppointmentStatus.COMPLETED
            appointmentRepository.save(this)
        }
    }

    fun getAllAppointmentByPatientId(patientId: UUID, pageable: Pageable): Page<AppointmentProjection> {
        return appointmentRepository.getAppointmentByCustomerId(patientId, pageable)
    }

    fun downloadImportTemplate(
        searchModel: SearchAppointmentRequestDTO,
        response: HttpServletResponse
    ) {
        val appointmentProjectionList =
            appointmentRepository.search(searchModel, Pageable.unpaged()).content

        if (appointmentProjectionList.isEmpty()) {
            throw AppointmentNotFoundException(
                "appointmentIsEmpty",
                "Không có Danh sách lịch hẹn"
            )
        }

        EasyExcelUtil.writeExcelToResponse(
            data = mapToDTOList(appointmentProjectionList),
            dataClass = AppointmentListDTO::class.java,
            response = response,
            sheetName = "appointment_list",
            fileName = "appointment_list.xlsx"
        )
    }

    fun mapToDTOList(
        list: List<AppointmentProjection>
    ): List<AppointmentListDTO> {

        return GenericMapper.mapList(list) { projection, index ->
            AppointmentListDTO(
                index = index,
                status = projection.getStatus().toLabel(),
                resourceName = projection.getResourceName(),
                customerName = projection.getCustomerName(),
                dateOfBirth = DateFormat.formatDate(projection.getDateOfBirth()),
                genderName = projection.getGenderName(),
                customerPhone = projection.getCustomerPhone(),
                pricePurchase = projection.getServiceDoctor(),
                timeBooking = DateFormat.formatDateTime(projection.getTimeBooking()),
                timeAppointment = DateFormat.formatDateTime(projection.getTimeAppointment()),
                timeAccept = DateFormat.formatDateTime(projection.getTimeAccept()),
                note = projection.getNote(),
                empReceivedName = projection.getEmpReceivedName()
            )
        }
    }

    private val STATUS_LABEL_MAP = mapOf(
        AppointmentStatus.CREATING to "Tạo mới",
        AppointmentStatus.CONFIRMED to "Đã xác nhận",
        AppointmentStatus.COMPLETED to "Hoàn thành",
        AppointmentStatus.CANCELED to "Hủy"
    )

    fun AppointmentStatus?.toLabel(): String =
        this?.let { STATUS_LABEL_MAP[it] } ?: ""

}