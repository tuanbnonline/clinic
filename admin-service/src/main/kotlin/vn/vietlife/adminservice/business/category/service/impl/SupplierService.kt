package vn.vietlife.adminservice.business.category.service.impl

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchSupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SupplierDTO
import vn.vietlife.adminservice.business.category.entity.Supplier
import vn.vietlife.adminservice.business.category.exception.SupplierNotFoundException
import vn.vietlife.adminservice.business.category.repository.SupplierRepository

@Service
class SupplierService(
    private val supplierRepository: SupplierRepository,
    private val modelMapper: ModelMapper,
) {
    fun getById(id: Long): Supplier {
        return supplierRepository.findById(id)
            .orElseThrow { SupplierNotFoundException("notFound", "Supplier with id $id not found") }
    }

    fun search(searchModel: SearchSupplierRequestDTO, pageable: Pageable): Page<SupplierDTO> {
        return supplierRepository.search(searchModel, pageable)
    }

    fun create(supplier: SupplierRequestDTO): Supplier {
        return supplierRepository.save(modelMapper.map(supplier.general, Supplier::class.java))
    }

    fun update(id: Long, supplier: SupplierRequestDTO): Supplier {
        getById(id)
        return supplierRepository.save(modelMapper.map(supplier.general, Supplier::class.java).apply { this.id = id })
    }

    fun delete(id: Long): Supplier {
        return getById(id).apply {
            this.isDeleted = true
            supplierRepository.save(this)
        }
    }
}