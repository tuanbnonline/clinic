package vn.vietlife.customerservice.business.promotion.service

import jakarta.servlet.http.HttpServletResponse
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.customer.VoucherStatus
import vn.vietlife.customerservice.business.promotion.dto.request.*
import vn.vietlife.customerservice.business.promotion.dto.response.ExportVouchersDTO
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherProjection
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherResponse
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherServicesResponse
import vn.vietlife.customerservice.business.promotion.entity.Voucher
import vn.vietlife.customerservice.business.promotion.exception.*
import vn.vietlife.customerservice.business.promotion.repository.VoucherRepository
import vn.vietlife.service.JdbcExcelExportService
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.mapper.AnnotationExportMapper
import java.util.*

@Service
@Transactional
class VoucherService(
    private val repository: VoucherRepository,
    private val voucherSerialService: VoucherSerialService,
    private val voucherServicesService: VoucherServicesService,
    private val voucherPublishService: VoucherPublishService,
    private val modelMapper: ModelMapper,
    private val jdbcExcelExportService: JdbcExcelExportService,
    private val jdbcStreamingService: JdbcStreamingService
) {

    fun create(request: VoucherRequest): Voucher? {
        repository.findFirstByCodeAndIsActiveAndIsDeletedOrderByCreatedAtDesc(request.code).let {
            if (it != null) {
                throw VoucherDuplicatedException(
                    "existed",
                    "Voucher với mã ${request.code} đã được đăng ký",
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
            .orElseThrow { throw MembershipCardNotFoundException("notFound", "Không tìm thấy voucher") }
    }

    fun update(id: UUID, request: VoucherRequest): Voucher? {
        val voucher = getById(id)
        if (voucher.status != VoucherStatus.NEW) {
            throw VoucherNotValidException("notValid", "Voucher không thể cập nhật")
        }
        voucher.apply {
            type = request.type
            code = request.code
            name = request.name
            discountPercent = request.discountPercent
            discountAmount = request.discountAmount
            type = request.type
            valid = request.valid
            discountType = request.discountType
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
                throw VoucherNotNewException("voucherNotNew", "Voucher không ở trạng thái mới")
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
            throw VoucherCannotIssueException("cannotIssue", "Voucher ${voucher.name} không thể phát hành")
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
            .map {
                VoucherServicesResponse(it)
            }
        return rs
    }

    fun getAllByCode(code: String): List<Voucher> {
        return repository.findAllByCodeAndIsActiveAndIsDeleted(code)
    }

    private fun saveVoucherServices(voucherId: UUID, services: List<VoucherServiceRequest>) {
        voucherServicesService.deleteAllVoucherServicesByVoucherCode(voucherId)
        voucherServicesService.saveAllVoucherServicesWithVoucherId(voucherId, services)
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
            voucherSerialService.deleteSerialByVoucherId(id)
        }
    }

    fun exportJdbcStreaming(
        searchModel: SearchVoucherRequest,
        response: HttpServletResponse
    ) {

        val (sql, params) = repository.buildExportSql(
            search = searchModel,
        )

        jdbcStreamingService.checkHasData(sql, params)

        val mapper = AnnotationExportMapper(ExportVouchersDTO::class.java)

        jdbcExcelExportService.export(
            response = response,
            templatePath = "/template/export/vouchers-template.xlsx",
            sheetName = "Sheet1",
            fileName = "vouchers-template.xlsx",
            sql = sql,
            params = params,
            mapper = mapper::map
        )
    }

}