package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.PharmaPriceRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.PharmaPrice
import vn.vietlife.adminservice.business.category.exception.CategoryNotFoundException
import vn.vietlife.adminservice.business.category.exception.PharmaPriceInvalidException
import vn.vietlife.adminservice.business.category.exception.PharmaPriceNotFoundException
import vn.vietlife.adminservice.business.category.exception.ServicePriceNotFoundException
import vn.vietlife.adminservice.business.category.repository.CategoryRepository
import vn.vietlife.adminservice.business.category.repository.PharmaPriceRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.utils.feign.common.FileClient
import java.time.LocalDate
import java.util.*

@Service
class PharmaPriceService(
    override val repository: PharmaPriceRepository,
    private val pharmaPriceDetailTempService: PharmaPriceDetailTempService,
    private val categoryRepository: CategoryRepository,
    objectMapper: ObjectMapper,
    private val modelMapper: ModelMapper,
    private val fileClient: FileClient,
) : ACategoryService<PharmaPrice>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.PHARMA_PRICE

    fun create(dto: PharmaPriceRequestDTO): PharmaPrice {
        val pharmaPrice = PharmaPrice().apply {
            modelMapper.map(dto, this)
            id = null
        }
        repository.save(pharmaPrice)
        //Upload file
        dto.attachment?.let {
            fileClient.uploadLocalSingleFile(
                it,
                objectId = pharmaPrice.id!!,
                ObjectType.SERVICE_PRICE
            )
        }

        return pharmaPrice
    }

    fun searchPharmaPrice(dto: SearchModel, pageable: Pageable): Page<out Any>? {
        return searchCommon(dto.apply {
            if (dto.keyword?.isBlank() == true) {
                dto.keyword = null
            }
        }, pageable)
    }

    fun update(id: UUID, dto: PharmaPriceRequestDTO): PharmaPrice {
        return repository.findById(id).orElseThrow { ServicePriceNotFoundException("notFound", "PharmaPriceNotFound") }
            .apply {
                modelMapper.map(dto, this)
                this.id = id
                repository.save(this)
                pharmaPriceDetailTempService.updateTempByPharmaPrice(this)
            }
    }

    fun delete(id: UUID): PharmaPrice {
        return repository.findById(id).orElseThrow { ServicePriceNotFoundException("notFound", "ServicePriceNotFound") }
            .apply {
                isDeleted = true
                repository.save(this)
            }
    }

    fun apply(id: UUID): Boolean {
        //Tim trang thai chua duyet
        val approveStateId =
            categoryRepository.findApproveId(groupCode = "PHARMA_PRICE_STATE") ?: throw CategoryNotFoundException(
                "notFound",
                "Can not find approve state id"
            )
        //Kiem tra trang thai duyet neu chua thi bao loi
        findById(id).run {
            if (this.state != approveStateId) {
                throw PharmaPriceInvalidException("cannotApply", "Chưa phê duyệt, không thể áp dụng")
            }
            if (this.isActive) {
                throw PharmaPriceInvalidException("cannotApply", "Không thể áp dụng lại bảng giá đang áp dụng")
            }
        }
        //TH1: chua den ngay hieu luc thi không có gì xảy ra
        //TH2: đến ngày hiệu lực thì cập nhật vào bảng detail và history
        val csp = findById(id)
        //TH chua den ngay hieu luc
        if (csp.date!!.isAfter(LocalDate.now())) {
            throw PharmaPriceInvalidException("chuaDenNgayHieuLuc", "Chưa đến ngày hiệu lực")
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
            pharmaPriceDetailTempService.transferToDetailAndHistory(csp)
        }

        return true

    }

    fun approve(id: UUID): Boolean {
        val approveStateId =
            categoryRepository.findApproveId(groupCode = CategoryGroupCode.PHARMA_PRICE_STATE.code)
                ?: throw CategoryNotFoundException(
                    "notFound",
                    "Can not find approve state id"
                )
        //Chuyen trang thai hien tai
        findById(id).run {
            if (this.state == approveStateId) {
                throw PharmaPriceInvalidException("approved", "Can not approved again")
            }
            this.state = approveStateId
            repository.save(this)
        }
        return true

    }

    fun findByIdDetail(id: UUID): PharmaPriceDTO {
        return repository.findByIdDetail(id) ?: throw PharmaPriceNotFoundException(
            "notFound",
            "PharmaPriceNotFound"
        )
    }
}