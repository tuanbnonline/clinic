package vn.vietlife.customerservice.business.promotion.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherServiceRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherResponse
import vn.vietlife.customerservice.business.promotion.entity.Voucher
import vn.vietlife.customerservice.business.promotion.entity.VoucherStatus
import vn.vietlife.customerservice.business.promotion.exception.MembershipCardNotFoundException
import vn.vietlife.customerservice.business.promotion.exception.VoucherDuplicatedException
import vn.vietlife.customerservice.business.promotion.exception.VoucherNotFoundException
import vn.vietlife.customerservice.business.promotion.repository.VoucherRepository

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
        saveMembershipCardServices(entity.code!!, request.services)
        repository.save(entity)
        return entity
    }


    fun getById(id: Long): Voucher {
        return repository.findByIdAndIsActiveAndIsDeleted(id)
            .orElseThrow { throw MembershipCardNotFoundException("notFound", "Membership card not found") }
    }

    fun update(id: Long, request: VoucherRequest): Voucher? {
        getById(id)
        val entity = modelMapper.map(request, Voucher::class.java).apply { this.id = id }
        repository.save(entity)
        return entity
    }


    fun search(search: SearchVoucherRequest, pageable: Pageable): Page<Voucher> {
        return repository.search(search, pageable)
    }

    fun deleteByCode(code: String): Boolean {
        getAllByCode(code).map {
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
        voucher.status = VoucherStatus.USED
        repository.save(voucher)

        val newVersionVoucher = voucher.clone().apply {
            version = version!! + 1
            id = null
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
        rs.services = voucherServicesService.getAllDetailByVoucherCode(code)
        return rs
    }

    fun getAllByCode(code: String): List<Voucher> {
        return repository.findAllByCodeAndIsActiveAndIsDeleted(code)
    }

    private fun saveMembershipCardServices(voucherCode: String, services: List<VoucherServiceRequest>) {
        voucherServicesService.deleteAllVoucherServicesByVoucherCode(voucherCode)
        voucherServicesService.saveAllVoucherServicesWithVoucherCode(voucherCode, services)
    }

}