package vn.vietlife.customerservice.business.promotion.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.promotion.dto.request.CancelVoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherPublishRequest
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherServiceRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherProjection
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherResponse
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherServicesResponse
import vn.vietlife.customerservice.business.promotion.entity.Voucher
import vn.vietlife.customerservice.business.promotion.entity.VoucherStatus
import vn.vietlife.customerservice.business.promotion.exception.MembershipCardNotFoundException
import vn.vietlife.customerservice.business.promotion.exception.VoucherCannotIssueException
import vn.vietlife.customerservice.business.promotion.exception.VoucherDuplicatedException
import vn.vietlife.customerservice.business.promotion.exception.VoucherNotFoundException
import vn.vietlife.customerservice.business.promotion.exception.VoucherNotNewException
import vn.vietlife.customerservice.business.promotion.exception.VoucherNotValidException
import vn.vietlife.customerservice.business.promotion.repository.VoucherRepository
import java.util.*

@Service
@Transactional
class VoucherService(
    private val repository: VoucherRepository,
    private val voucherSerialService: VoucherSerialService,
    private val voucherServicesService: VoucherServicesService,
    private val voucherPublishService: VoucherPublishService,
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
            status = VoucherStatus.NEW
        }
        repository.save(entity)
        saveVoucherServices(entity.id!!, request.services)
        return entity
    }


    fun getById(id: UUID): Voucher {
        return repository.findByIdAndIsActiveAndIsDeleted(id)
            .orElseThrow { throw MembershipCardNotFoundException("notFound", "Membership card not found") }
    }

    fun update(id: UUID, request: VoucherRequest): Voucher? {
        val voucher = getById(id)
        if (voucher.status != VoucherStatus.NEW) {
            throw VoucherNotValidException("notValid", "voucher cannot update")
        }
        voucher.apply {
            type = request.type
            code = request.code
            name = request.name
            discountPercent = request.discountPercent
            type = request.type
            valid = request.valid

        }
        saveVoucherServices(id, request.services)

        repository.save(voucher)
        return voucher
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

    fun issueVoucher(request: VoucherPublishRequest): Voucher? {
        val voucher = getById(request.voucherId)
        if (voucher.status == VoucherStatus.CANCELED || voucher.status == VoucherStatus.EXPIRED) {
            throw VoucherCannotIssueException("cannotIssue", "Voucher ${voucher.name} cannot issued")
        }
        voucher.status = VoucherStatus.USED
        repository.save(voucher)

        voucherPublishService.publish(request, voucher)
        return voucher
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

    fun getByIdDetail(id: UUID): VoucherResponse {
        val rs = modelMapper.map(getById(id), VoucherResponse::class.java)
        rs.services = voucherServicesService.getAllDetailByVoucherId(id)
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

    private fun saveVoucherServices(voucherId: UUID, services: List<VoucherServiceRequest>) {
        voucherServicesService.deleteAllVoucherServicesByVoucherCode(voucherId)
        voucherServicesService.saveAllVoucherServicesWithVoucherCode(voucherId, services)
    }

    fun cancelVoucher(request: CancelVoucherRequest): Voucher {
        return getById(request.voucherId).apply {
            status = VoucherStatus.CANCELED
            repository.save(this)
        }.also {
            voucherSerialService.cancelSerialByVoucherId(request.voucherId)
        }
    }

    fun deleteById(id: UUID): Voucher {
        return getById(id).apply {
            isDeleted = true
            repository.save(this)
        }
    }

}