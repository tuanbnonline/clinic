package vn.vietlife.adminservice.business.category.service.impl

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.SearchSupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SupplierGeneralRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.*
import vn.vietlife.adminservice.business.category.entity.Supplier
import vn.vietlife.adminservice.business.category.exception.SupplierNotFoundException
import vn.vietlife.adminservice.business.category.repository.SupplierRepository
import java.util.*

@Service
@Transactional
class SupplierService(
    private val supplierRepository: SupplierRepository,
    private val supplierContactService: SupplierContactService,
    private val modelMapper: ModelMapper,
) {
    fun getById(id: UUID): Supplier {
        return supplierRepository.findById(id)
            .orElseThrow { SupplierNotFoundException("notFound", "Không tìm thấy nhà cung cấp với mã $id") }
    }

    fun getFullInfoById(id: UUID): SupplierResponseDTO {
        val general: Supplier = getById(id)

        return SupplierResponseDTO(
            general = modelMapper.map(general, SupplierGeneralResponseDTO::class.java),
            contacts =
                supplierContactService.search(SearchSupplierRequestDTO(supplierId = general.id)).content
                    .map { modelMapper.map(it, SupplierContactResponseDTO::class.java) },
            goods = SupplierGoodResponseDTO(),
        )
    }


    fun search(searchModel: SearchSupplierRequestDTO, pageable: Pageable): Page<SupplierDTO> {
        return supplierRepository.search(searchModel, pageable)
    }

    fun create(dto: SupplierGeneralRequestDTO): Supplier {
        return supplierRepository.save(modelMapper.map(dto, Supplier::class.java))
    }

    fun update(id: UUID, supplier: SupplierGeneralRequestDTO): Supplier {
        getById(id)
        return supplierRepository.save(modelMapper.map(supplier, Supplier::class.java).apply { this.id = id })
    }

    fun delete(id: UUID): Supplier {
        return getById(id).apply {
            this.isDeleted = true
            supplierRepository.save(this)
        }
    }
}