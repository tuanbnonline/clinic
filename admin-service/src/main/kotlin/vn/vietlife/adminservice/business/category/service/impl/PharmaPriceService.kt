package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.PharmaPriceRequestDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.PharmaPrice
import vn.vietlife.adminservice.business.category.exception.CategoryNotFoundException
import vn.vietlife.adminservice.business.category.exception.ServicePriceInvalidException
import vn.vietlife.adminservice.business.category.exception.ServicePriceNotFoundException
import vn.vietlife.adminservice.business.category.repository.CategoryRepository
import vn.vietlife.adminservice.business.category.repository.PharmaPriceRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*

@Service
class PharmaPriceService(
    override val repository: PharmaPriceRepository,
    private val pharmaPriceDetailTempService: PharmaPriceDetailTempService,
    private val categoryRepository: CategoryRepository,
    objectMapper: ObjectMapper,
    private val modelMapper: ModelMapper
) : ACategoryService<PharmaPrice>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.PHARMA_PRICE

    fun create(dto: PharmaPriceRequestDTO): PharmaPrice {
        //TODO: xu ly file
        val currentVersion = repository.findCurrentVersion()
        val pharmaPrice = PharmaPrice().apply {
            modelMapper.map(dto, this)
            id = null
            version = currentVersion + 1
        }
        return repository.save(pharmaPrice)
    }

    fun searchPharmaPrice(dto: SearchModel, pageable: Pageable): Page<out Any>? {
        return searchCommon(dto, pageable)
    }

    fun update(id: UUID, dto: PharmaPriceRequestDTO): PharmaPrice {
        return repository.findById(id).orElseThrow { ServicePriceNotFoundException("notFound", "ServicePriceNotFound") }
            .apply {
                modelMapper.map(dto, this)
                this.id = id
                repository.save(this)
            }
    }

    fun delete(id: UUID): PharmaPrice {
        return repository.findById(id).orElseThrow { ServicePriceNotFoundException("notFound", "ServicePriceNotFound") }
            .apply {
                isDeleted = true
                repository.save(this)
            }
    }

    fun approve(id: UUID): Boolean {
        val approveStateId =
            categoryRepository.findApproveId(groupCode = "PHARMA_PRICE_STATE") ?: throw CategoryNotFoundException(
                "notFound",
                "Can not find approve state id"
            )
        //Chuyen trang thai hien tai
        findById(id).run {
            if (this.state == approveStateId) {
                throw ServicePriceInvalidException("approved", "Can not approved again")
            }
            this.state = approveStateId
            repository.save(this)
        }
        //Copy bang temp -> detail voi co csp = id
        //Luu xong bao detail luu tiep vao bang history
        pharmaPriceDetailTempService.transferToDetailAndHistory(id)

        return true

    }
}