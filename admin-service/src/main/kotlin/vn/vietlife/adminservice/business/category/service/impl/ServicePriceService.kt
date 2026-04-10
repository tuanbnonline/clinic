package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServicePrice
import vn.vietlife.adminservice.business.category.exception.CategoryNotFoundException
import vn.vietlife.adminservice.business.category.exception.ServicePriceInvalidException
import vn.vietlife.adminservice.business.category.exception.ServicePriceNotFoundException
import vn.vietlife.adminservice.business.category.repository.CategoryRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.FileClient
import java.time.LocalDate
import java.util.*

@Service
@Transactional
class ServicePriceService(
    override val repository: ServicePriceRepository,
    private val servicePriceDetailTempService: ServicePriceDetailTempService,
    private val categoryRepository: CategoryRepository,
    objectMapper: ObjectMapper,
    private val modelMapper: ModelMapper,
    private val fileClient: FileClient,
    private val requestUtils: RequestUtils,
) : ACategoryService<ServicePrice>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_PRICE

    fun create(dto: ServicePriceRequestDTO): ServicePrice {
        val servicePrice = ServicePrice().apply {
            modelMapper.map(dto, this)
            id = null
//            version = currentVersion + 1
        }
        repository.save(servicePrice)
        //Upload file
        dto.attachment?.let {
            fileClient.uploadLocalSingleFile(
                it,
                objectId = servicePrice.id!!,
                ObjectType.SERVICE_PRICE
            )
        }

        return servicePrice
    }

    fun searchServicePrice(dto: SearchModel, pageable: Pageable): Page<out Any>? {
        return searchCommon(dto, pageable)
    }


    fun update(id: UUID, dto: ServicePriceRequestDTO): ServicePrice {
        return repository.findById(id).orElseThrow { ServicePriceNotFoundException("notFound", "ServicePriceNotFound") }
            .apply {
                modelMapper.map(dto, this)
                this.id = id
                repository.save(this)
                servicePriceDetailTempService.updateTempByServicePrice(this)
            }
    }

    fun delete(id: UUID): ServicePrice {
        return repository.findById(id).orElseThrow { ServicePriceNotFoundException("notFound", "ServicePriceNotFound") }
            .apply {
                isDeleted = true
                repository.save(this)
            }
    }

    fun apply(id: UUID): Boolean {
        //Tim trang thai chua duyet
        val approveStateId =
            categoryRepository.findApproveId(groupCode = "PRICE_STATE") ?: throw CategoryNotFoundException(
                "notFound",
                "Không tìm thấy trạng thái phê duyệt"
            )
        //Kiem tra trang thai duyet neu chua thi bao loi
        findById(id).run {
            if (this.state != approveStateId) {
                throw ServicePriceInvalidException("cannotApply", "Chưa phê duyệt, không thể áp dụng")
            }
            if (this.isActive) {
                throw ServicePriceInvalidException("cannotApply", "Không thể áp dụng lại bảng giá đang áp dụng")
            }
        }
        //TH1: chua den ngay hieu luc thi không có gì xảy ra
        //TH2: đến ngày hiệu lực thì cập nhật vào bảng detail và history
        val csp = findById(id)
        //TH chua den ngay hieu luc
        if (csp.date!!.isAfter(LocalDate.now())) {
            throw ServicePriceInvalidException("chuaDenNgayHieuLuc", "Chưa đến ngày hiệu lực")
        }
        //TH đã đến ngày hiệu lực
        else {
            val currentVersion = repository.findCurrentVersionBySiteIdAndPriceTypeAndIsActiveAndIsDeleted(
                csp.siteId!!, csp.priceType!!
            )
            //Bỏ bảng giá cũ với siteId,priceTypeId, gán bảng giá cũ trong service_price isActive = false
            repository.findBySiteIdAndPriceTypeAndIsActiveAndIsDeleted(csp.siteId!!, csp.priceType!!).forEach {
                it.isActive = false
                repository.save(it)
            }
            csp.isActive = true
            csp.version = currentVersion + 1
            repository.save(csp)

            //Copy bang temp -> detail voi co csp = id
            //Luu xong vao detail luu tiep vao bang history
            servicePriceDetailTempService.transferToDetailAndHistory(csp)
        }

        return true

    }

    fun findByIdDetail(id: UUID): ServicePriceDTO {
        return repository.findByIdDetail(id)
            ?: throw ServicePriceNotFoundException(
                "notFound",
                "ServicePriceNotFound"
            )
    }

    fun approve(id: UUID): Boolean {
        val approveStateId =
            categoryRepository.findApproveId(groupCode = CategoryGroupCode.PRICE_STATE.code)
                ?: throw CategoryNotFoundException(
                    "notFound",
                    "Không tìm thấy trạng thái phê duyệt"
                )
        //Chuyen trang thai hien tai
        findById(id).run {
            if (this.state == approveStateId) {
                throw ServicePriceInvalidException("approved", "Can not approved again")
            }
            this.state = approveStateId
            repository.save(this)
        }
        return true
    }

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServicePriceDTO> {
        val siteIdLogin = requestUtils.getSiteId()
        return repository.searchCommonCustom(siteIdLogin, searchModel, pageable)
    }
}