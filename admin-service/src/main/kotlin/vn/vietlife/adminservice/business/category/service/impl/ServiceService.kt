package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.LisServiceSearchRequest
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServiceDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryValidateException
import vn.vietlife.adminservice.business.category.exception.ServiceException
import vn.vietlife.adminservice.business.category.repository.ServiceGroupRepository
import vn.vietlife.adminservice.business.category.repository.ServiceRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.string.StringFormat
import java.util.*
import vn.vietlife.adminservice.business.category.entity.Service as ServiceEntity

@Service
class ServiceService(
    override val repository: ServiceRepository,
    private val serviceGroupRepository: ServiceGroupRepository,
    objectMapper: ObjectMapper,
    private val requestUtils: RequestUtils,
    private val modelMapper: ModelMapper,
) : ACategoryService<ServiceEntity>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE

    override fun create(entity: ServiceEntity): ServiceEntity {
        entity.code = generateCode()
        return repository.save(entity)
    }

    fun getServicesPriceByCombo(serviceComboId: UUID) = repository.findServicePrice(serviceComboId, requestUtils.getSiteId()!!)

    fun getServicesUnit() = repository.findServicesUnit()

    fun findServicePrice(registerTypeId: UUID) =
        repository.findServicePriceByGroup(
            registerTypeId,
            requestUtils.getSiteId()!!
        )

    fun getBySpeciality(speciality: UUID) =
        repository.findBySpeciality(speciality)

    fun generateCode(): String {
        val maxNumber = repository.findMaxCodeNumber() ?: 0
        if (maxNumber >= 99999) {
            throw CategoryValidateException("serviceCodeInvalid", "Mã dịch vụ vượt quá phạm vi (SE00001 - SE99999)")
        }
        val nextNumber = maxNumber + 1
        return "SE" + nextNumber.toString().padStart(5, '0')
    }

    fun findByIdDetail(id: UUID): ServiceDTO? {
        return repository.findByIdDetail(id)
    }

    fun findByIdsDetail(ids: List<UUID>): List<ServiceDTO> {
        return repository.findByIdsDetail(ids)
    }

    fun findAllDetailByIdIn(ids: List<UUID>): List<ServiceDTO> {
        val entities = repository.findAllByIdIn(ids)
        return entities.map {
            modelMapper.map(it, ServiceDTO::class.java)
        }
    }

    fun getExaminationServices() =
        repository.getExaminationServices(FixedCategoryCode.EXAMINATION_CODE.code)

    fun search(searchModel: LisServiceSearchRequest, pageable: Pageable): Page<ServiceDTO> {
        return repository.search(searchModel, pageable)
    }

    fun getAllService(): List<ServiceEntity> {
        return repository.findByIsActiveTrueAndIsDeletedFalse()
    }

    fun getByGroup(serviceGroupId: UUID) = repository.findByServiceGroupId(serviceGroupId)

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<out Any>? {

        return when (searchModel.hasPrice) {
            null, false -> {
                super.searchCommon(searchModel, pageable)
            }

            true -> {
                if (requestUtils.getSiteId() == null) {
                    throw ServiceException("siteIdNull", "Cơ sở không được để trống")
                }
                repository.searchHasPrice(searchModel, pageable, siteId = requestUtils.getSiteId()!!)
            }
        }
    }

    fun getByServiceGroupType(keyword: String, serviceGroupType: String) =
        repository.findByServiceTypeCode(StringFormat.addWildcards(keyword), serviceGroupType)

    fun getListServiceToPacs() = repository.getListServiceToPacs()

    fun checkToPacs(id: UUID): Boolean? {
        val service = repository.findById(id)
            .orElseThrow { RuntimeException("Không tìm thấy dịch vụ") }
        return service.isPacs ?: false
    }
}