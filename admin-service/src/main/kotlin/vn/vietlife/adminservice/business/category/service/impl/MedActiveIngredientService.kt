package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchMedActiveIngredientRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.MedActiveIngredientDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.MedActiveIngredient
import vn.vietlife.adminservice.business.category.exception.CategoryValidateException
import vn.vietlife.adminservice.business.category.repository.MedActiveIngredientRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*

@Service
class MedActiveIngredientService(
    override val repository: MedActiveIngredientRepository,
    private val medicineService: PharmaService,
    private val activeIngredientService: ActiveIngredientService,
    objectMapper: ObjectMapper,
) : ACategoryService<MedActiveIngredient>(repository, objectMapper) {

    override val categoryType: CategoryType
        get() = CategoryType.MED_ACTIVE_INGREDIENT


    fun search(
        searchModel: SearchMedActiveIngredientRequestDTO,
        pageable: Pageable = Pageable.unpaged(),
    ): Page<MedActiveIngredientDTO> {
        return repository.search(searchModel, pageable)
    }

    override fun validateCreate(entity: MedActiveIngredient): Boolean {
        repository.existsByMedicineIdAndActiveIngredient(entity.medicineId!!, entity.activeIngredient!!).run {
            if (this) {
                throw CategoryValidateException("duplicateMedActiveIngredient", "Đã có thông tin hoạt chất này")
            }
        }
        return true
    }

    override fun create(entity: MedActiveIngredient): MedActiveIngredient {
        val saved = super.create(entity)
        //Luu lai thong tin active vao bang Medicine
        val newActiveIngredient = activeIngredientService.findById(saved.activeIngredient!!)
        val allMed = search(
            SearchMedActiveIngredientRequestDTO(
                medicineId = entity.medicineId!!
            )
        )
        if (saved.medicineId != null) {
            medicineService.findById(entity.medicineId!!).run {
                activePharmaIngredient =
                    allMed.joinToString(separator = " + ") { it.activeIngredientName.toString() }
                medicineService.update(entity.medicineId!!, this)
            }
        }
        return saved
    }

    override fun deleteById(id: UUID): UUID {
        val entity = findById(id)
        repository.deleteById(id)
        val allMed = search(
            SearchMedActiveIngredientRequestDTO(
                medicineId = entity.medicineId!!
            )
        )
        medicineService.findById(entity.medicineId!!).run {
            activePharmaIngredient =
                allMed.joinToString(separator = " + ") { it.activeIngredientName.toString() }
            medicineService.update(entity.medicineId!!, this)
        }
        return id
    }
}