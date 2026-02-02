package vn.vietlife.adminservice.business.category.service.impl

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchSupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SupplierContactRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SupplierContactDTO
import vn.vietlife.adminservice.business.category.entity.SupplierContact
import vn.vietlife.adminservice.business.category.exception.SupplierNotFoundException
import vn.vietlife.adminservice.business.category.repository.SupplierContactRepository
import java.util.*

@Service
class SupplierContactService(
    private val supplierContactRepository: SupplierContactRepository,
    private val modelMapper: ModelMapper,
) {
    fun getById(id: UUID): SupplierContact {
        return supplierContactRepository.findById(id)
            .orElseThrow { SupplierNotFoundException("notFound", "Không tìm thấy nhà cung cấp với mã $id") }
    }

    fun search(
        searchModel: SearchSupplierRequestDTO,
        pageable: Pageable = Pageable.unpaged()
    ): Page<SupplierContactDTO> {
        return supplierContactRepository.search(searchModel, pageable)
    }

    fun save(supplierContact: SupplierContactRequestDTO): SupplierContact {
        return supplierContactRepository.save(
            modelMapper.map(supplierContact, SupplierContact::class.java)
        )
    }

    fun saveAll(supplierContacts: List<SupplierContactRequestDTO>, supplierId: UUID): List<SupplierContact> {
        val contacts = supplierContacts.map {
            it.supplierId = supplierId
            save(it)
        }
        supplierContactRepository.deleteAllByIdNotIn(contacts.map { it.id!! })

        return contacts

    }

    fun update(id: UUID, supplierContact: SupplierContactRequestDTO): SupplierContact {
        getById(id)
        return supplierContactRepository.save(
            modelMapper.map(supplierContact, SupplierContact::class.java).apply { this.id = id })
    }

    fun delete(id: UUID): SupplierContact {
        return getById(id).apply {
            this.isDeleted = true
            supplierContactRepository.save(this)
        }
    }
}