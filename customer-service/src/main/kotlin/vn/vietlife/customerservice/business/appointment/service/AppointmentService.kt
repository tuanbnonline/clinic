package vn.vietlife.customerservice.business.appointment.service

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletResponse
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.customer.AppointmentStatus
import vn.vietlife.customerservice.business.appointment.dto.import.AppointmentListDTO
import vn.vietlife.customerservice.business.appointment.dto.request.*
import vn.vietlife.customerservice.business.appointment.dto.response.AppointmentDTO
import vn.vietlife.customerservice.business.appointment.dto.response.AppointmentDetailDTO
import vn.vietlife.customerservice.business.appointment.dto.response.projection.AppointmentProjection
import vn.vietlife.customerservice.business.appointment.dto.response.projection.RegisterPolicyProjection
import vn.vietlife.customerservice.business.appointment.entity.Appointment
import vn.vietlife.customerservice.business.appointment.entity.AppointmentDetail
import vn.vietlife.customerservice.business.appointment.exception.AppointmentNotFoundException
import vn.vietlife.customerservice.business.appointment.repository.AppointmentDetailRepository
import vn.vietlife.customerservice.business.appointment.repository.AppointmentRepository
import vn.vietlife.customerservice.ultil.DateFormat
import vn.vietlife.customerservice.ultil.EasyExcelUtil
import vn.vietlife.customerservice.ultil.GenericMapper
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.dto.response.feign.RegisterPolicyFeignResponse
import java.time.LocalDateTime
import java.util.*

@Service
@Transactional
class AppointmentService(
    private val appointmentRepository: AppointmentRepository,
    private val appointmentDetailService: AppointmentDetailService,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val outpatientClient: OutpatientClient,
    private val objectMapper: ObjectMapper,
    private val appointmentDetailRepository: AppointmentDetailRepository,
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
        val services = appointmentDetailService.getAllDetailByAppointmentId(id)
        val rawData = outpatientClient.getAllByAppointmentId(id).data

        val registerPolicyList: List<RegisterPolicyFeignResponse> =
            objectMapper.convertValue(
                rawData,
                object : TypeReference<List<RegisterPolicyFeignResponse>>() {}
            )

        return AppointmentDTO(appointment).apply {
            this.services = services.map { modelMapper.map(it, AppointmentDetailDTO::class.java) }

            val rs = this.registerPoliciesInfo

            registerPolicyList.forEach { item ->
                val projection = object : RegisterPolicyProjection {
                    override fun getId() = item.id
                    override fun getSiteId() = item.siteId
                    override fun getRegisterId() = item.registerId
                    override fun getComboId() = item.comboId
                    override fun getVoucherId() = item.voucherId
                    override fun getPromotionId() = item.promotionId
                    override fun getMemberCardId() = item.memberCardId
                    override fun getPricePolicyId() = item.pricePolicyId
                    override fun getSerial() = item.serial
                    override fun getRefId() = item.refId
                    override fun getRefValue() = item.refValue
                }

                when {
                    item.comboId != null -> rs.combos.add(projection)
                    item.voucherId != null -> rs.vouchers.add(projection)
                    item.memberCardId != null -> rs.memberCards.add(projection)
                    item.promotionId != null -> rs.promotions.add(projection)
                    item.pricePolicyId != null -> rs.pricePolicies.add(projection)
                }
            }
        }
    }

    fun createAppointment(request: AppointmentRequestDTO): Appointment {
        //Update dich vu
        return appointmentRepository.save(
            modelMapper.map(request, Appointment::class.java).apply {
                timeBooking = LocalDateTime.now()
            }
        ).also {
            if (!request.services.isNullOrEmpty()) {
                createDetailAppointments(it.id!!, request.services!!)
            }
            val feignRegisterPolicies = request.registerPoliciesInfo.toFeignRequest()
            outpatientClient.createRegisterPolicies(feignRegisterPolicies, it.id!!)

        }
    }

    fun updateAppointment(id: UUID, request: AppointmentRequestDTO): Appointment {
        return getById(id).run {
            modelMapper.map(request, this)
            appointmentRepository.save(this)
        }.apply {
            updateDetailAppointment(id, request.services!!)
            val feignRegisterPolicies = request.registerPoliciesInfo.toFeignRequest()
            outpatientClient.createRegisterPolicies(feignRegisterPolicies, id)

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
            this.acceptedBy = requestUtils.getEmployeeId()
            appointmentRepository.save(this)
        }
    }

    fun cancelAppointment(id: UUID): Appointment {
        return getById(id).apply {
            this.status = AppointmentStatus.CANCELED
            appointmentRepository.save(this)
            canceledBy = requestUtils.getEmployeeId()
            canceledAt = LocalDateTime.now()
        }
    }

    fun deleteById(id: UUID): Appointment {
        return getById(id).apply {
            this.isDeleted = true
            appointmentRepository.save(this)
        }
    }

    fun assignRegisterToAppointmentAndComplete(id: UUID, registerId: UUID?): Appointment {
        return getById(id).run {
            this.registerId = registerId
            this.status = AppointmentStatus.COMPLETED
            this.registerAt = LocalDateTime.now()
            appointmentRepository.save(this)
        }
    }

    fun getAllAppointmentByPatientId(patientId: UUID, pageable: Pageable): Page<AppointmentProjection> {
        return appointmentRepository.getAppointmentByCustomerId(patientId, pageable)
    }

    fun downloadImportTemplate(
        searchModel: SearchAppointmentRequestDTO,
        response: HttpServletResponse,
    ) {
        val appointmentProjectionList = appointmentRepository.search(searchModel.apply {
            siteId = requestUtils.getSiteId()
        }, Pageable.unpaged()).content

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
        list: List<AppointmentProjection>,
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

    fun countAppointmentCheckingTimeAppointment(request: CountAppointmentDTO): Int {
        return appointmentRepository.countAppointmentCheckingTimeAppointment(request)
    }

    fun RegisterPolicyRequest.toFeignRequest()
            : vn.vietlife.utils.feign.dto.request.outpatient.RegisterPolicyRequest =
        vn.vietlife.utils.feign.dto.request.outpatient.RegisterPolicyRequest(
            siteId = siteId,
            registerId = registerId,
            comboId = comboId,
            voucherId = voucherId,
            promotionId = promotionId,
            memberCardId = memberCardId,
            pricePolicyId = pricePolicyId
        )

    fun RegisterPoliciesRequestDTO.toFeignRequest()
            : vn.vietlife.utils.feign.dto.request.outpatient.RegisterPoliciesRequestDTO {

        return vn.vietlife.utils.feign.dto.request.outpatient.RegisterPoliciesRequestDTO(
            promotions = promotions.map { it.toFeignRequest() }.toMutableList(),
            vouchers = vouchers.map { it.toFeignRequest() }.toMutableList(),
            memberCards = memberCards.map { it.toFeignRequest() }.toMutableList(),
            combos = combos.map { it.toFeignRequest() }.toMutableList(),
            pricePolicies = pricePolicies.map { it.toFeignRequest() }.toMutableList()
        )
    }

    fun cloneNew(targetAppointmentId: UUID): Appointment {
        val targetAppointment = getById(targetAppointmentId)
        val details = appointmentDetailService.getAllByAppointmentId(targetAppointmentId)
        val newAppointment = targetAppointment.clone().apply {
            status = AppointmentStatus.CREATING
            id = null

        }
        appointmentRepository.save(newAppointment)
        val newDetails = details.map {
            it.clone().apply {
                id = null
                appointmentId = newAppointment.id
            }
        }
        appointmentDetailRepository.saveAll(newDetails)
        return newAppointment
    }

}