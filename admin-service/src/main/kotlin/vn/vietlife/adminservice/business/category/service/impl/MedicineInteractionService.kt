package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchIcdRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchMedicineInteractionRequest
import vn.vietlife.adminservice.business.category.dto.response.MedicineInteractionDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.MedicineInteraction
import vn.vietlife.adminservice.business.category.repository.MedicineInteractionRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.admin.MedicineInteractionIndex

@Service
class MedicineInteractionService(
    override val repository: MedicineInteractionRepository,
    private val icdService: IcdService,
    objectMapper: ObjectMapper,
) : ACategoryService<MedicineInteraction>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.MEDICINE_INTERACTION

    fun search(search: SearchMedicineInteractionRequest, pageable: Pageable): Page<MedicineInteractionDTO> {
        return when (search.index) {
            MedicineInteractionIndex.MEDICINE_INTERACTION -> {
                repository.searchMedicineInteraction(search, pageable)
            }

            MedicineInteractionIndex.ICD_INTERACTION -> {
                repository.searchIcdInteraction(search, pageable)
            }

            null -> Page.empty()
        }
    }

    override fun create(entity: MedicineInteraction): MedicineInteraction {
        return when (entity.index) {
            MedicineInteractionIndex.ICD_INTERACTION -> {
                if (entity.itemId == null) {
                    val allIcds =
                        icdService.search(SearchIcdRequestDTO(groupIcd = entity.groupId!!), Pageable.unpaged()).content
                    allIcds.map {
                        repository.save(
                            entity.clone().apply {
                                itemId = it.id
                            }
                        )
                    }.first()
                } else {
                    repository.save(entity)
                }
            }

            MedicineInteractionIndex.MEDICINE_INTERACTION -> repository.save(entity)
            null -> throw NotImplementedError("index not implemented for ${entity.index}")
        }
    }
}