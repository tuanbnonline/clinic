package vn.vietlife.customerservice.business.promotion.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.*
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherProjection
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherResponse
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherServicesResponse
import vn.vietlife.customerservice.business.promotion.entity.Voucher
import vn.vietlife.customerservice.business.promotion.entity.VoucherStatus
import vn.vietlife.customerservice.business.promotion.exception.*
import vn.vietlife.customerservice.business.promotion.repository.VoucherRepository
import java.time.temporal.ChronoUnit

@Service
@Transactional
class VoucherService(
    private val repository: VoucherRepository,
    private val voucherSerialService: VoucherSerialService,
    private val voucherServicesService: VoucherServicesService,
    private val modelMapper: ModelMapper,
) {

    fun create(request: VoucherRequest): Voucher? {
        repository.findFirstByCodeAndIsActiveAndIsDeletedOrderByCreatedAtDesc(request.code).let {
            if (it != null) {
                throw VoucherDuplicatedException(
                    "existed",
                    "Voucher with code ${request.code} is already registered",
                )
            }
        }
        val entity = modelMapper.map(request, Voucher::class.java).apply {
            version = 0
            status = VoucherStatus.NEW
        }
        saveVoucherServices(entity.code!!, request.services)
        repository.save(entity)
        return entity
    }


    fun getById(id: Long): Voucher {
        return repository.findByIdAndIsActiveAndIsDeleted(id)
            .orElseThrow { throw MembershipCardNotFoundException("notFound", "Membership card not found") }
    }

    fun update(code: String, request: VoucherRequest): Voucher? {
        val firstVoucher = getByCode(code)
        if (firstVoucher.status != VoucherStatus.NEW) {
            throw VoucherNotValidException("notValid", "voucher cannot update")
        }
        firstVoucher.apply {
            type = request.type
            name = request.name
            discountPercent = request.discountPercent
            type = request.type
            note = request.note
            isActive = request.isActive
            validTo = if (quantity != null) validFrom?.plusMonths(request.monthDuration!!) else null
        }
        saveVoucherServices(code, request.services)

        repository.save(firstVoucher)
        return firstVoucher
    }


    fun search(search: SearchVoucherRequest, pageable: Pageable): Page<VoucherResponse> {
        return repository.search(search, pageable)
    }

    fun searchDetail(search: SearchVoucherRequest, pageable: Pageable): Page<VoucherProjection> {
        return repository.searchDetail(search, pageable)
    }

    fun deleteByCode(code: String): Boolean {
        getAllByCode(code).map {
            if (it.status != VoucherStatus.NEW) {
                throw VoucherNotNewException("voucherNotNew", "Voucher is not new")
            }
            it.isDeleted = true
            repository.save(it)
            it
        }
        return true
    }

    fun issueVoucher(request: VoucherSerialRequest): Voucher? {
        //Lay voucher co cung code va version 0
        val voucher = repository.findFirstByCodeAndIsActiveAndIsDeletedOrderByCreatedAtDesc(request.voucherCode)
            ?: throw VoucherNotFoundException("notFound", "Voucher with code ${request.voucherCode} not found")
        if (voucher.status == VoucherStatus.CANCELED || voucher.status == VoucherStatus.EXPIRED) {
            throw VoucherCannotIssueException("cannotIssue", "Voucher with code ${request.voucherCode} cannot issued")
        }
        voucher.status = VoucherStatus.USED
        repository.save(voucher)

        val newVersionVoucher = voucher.clone().apply {
            version = version!! + 1
            id = null
            issuedDate = request.issuedDate
            docNum = request.docNum
            voucher.status = VoucherStatus.USED
            repository.save(this)
        }
        newVersionVoucher.voucherSerial = voucherSerialService.createByVoucher(request, newVersionVoucher)

        return newVersionVoucher
    }

    fun getByCode(code: String): Voucher {
        return repository.findFirstByCodeAndIsActiveAndIsDeletedOrderByCreatedAtDesc(code).let {
            if (it == null) {
                throw VoucherNotFoundException(
                    "not found",
                    "Voucher with code $code not found",
                )
            }
            it
        }
    }

    fun getByCodeDetail(code: String): VoucherResponse {
        val rs = modelMapper.map(getByCode(code), VoucherResponse::class.java)

        rs.monthDuration =
            if (rs.validTo != null && rs.validFrom != null)
                ChronoUnit.MONTHS.between(rs.validFrom, rs.validTo) else null
        rs.services = voucherServicesService.getAllDetailByVoucherCode(code)
            .map { element ->
                VoucherServicesResponse(
                    id = element.getId(),
                    voucherCode = element.getVoucherCode(),
                    serviceId = element.getServiceId(),
                    serviceCode = element.getServiceCode(),
                    serviceName = element.getServiceName(),
                    serviceGroupName = element.getServiceGroupName(),
                )
            }
        return rs
    }

    fun getAllByCode(code: String): List<Voucher> {
        return repository.findAllByCodeAndIsActiveAndIsDeleted(code)
    }

    private fun saveVoucherServices(voucherCode: String, services: List<VoucherServiceRequest>) {
        voucherServicesService.deleteAllVoucherServicesByVoucherCode(voucherCode)
        voucherServicesService.saveAllVoucherServicesWithVoucherCode(voucherCode, services)
    }

    fun cancelVoucher(request: CancelVoucherRequest): Boolean {
        getAllByCode(request.voucherCode).map {
            it.status = VoucherStatus.CANCELED
            repository.save(it)
        }
        return true
    }

}