package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceRequestDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServicePrice
import vn.vietlife.adminservice.business.category.exception.ServiceNotFoundException
import vn.vietlife.adminservice.business.category.repository.ServicePriceRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServicePriceService(
    repository: ServicePriceRepository,
    objectMapper: ObjectMapper,
    private val modelMapper: ModelMapper
) : ACategoryService<ServicePrice>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_PRICE

    fun create(dto: ServicePriceRequestDTO): ServicePrice {
        //TODO: xu ly file
        val servicePrice = ServicePrice().apply {
            modelMapper.map(dto, this)
            id = null
        }
        return repository.save(servicePrice)
    }

    fun update(id: Long, dto: ServicePriceRequestDTO): ServicePrice {
        return repository.findById(id).orElseThrow { ServiceNotFoundException("notFound", "ServicePriceNotFound") }
            .apply {
                modelMapper.map(dto, this)
                this.id = id
                repository.save(this)
            }
    }

    fun delete(id: Long): ServicePrice {
        return repository.findById(id).orElseThrow { ServiceNotFoundException("notFound", "ServicePriceNotFound") }
            .apply {
                isDeleted = true
                repository.save(this)
            }
    }
}