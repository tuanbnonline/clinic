package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Facility
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.FacilityRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.utils.string.StringFormat
import java.util.*

@Service
class FacilityService(
    override val repository: FacilityRepository,
    objectMapper: ObjectMapper
) : ACategoryService<Facility>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.FACILITY

    override fun validateCreate(entity: Facility): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    fun getByDoctor(doctorId: UUID) = repository.findByDoctorId(doctorId)

    fun getCooperate() = repository.findCooperate()

    fun search(keyword: String) = repository.search(StringFormat.addWildcards(keyword))
}
