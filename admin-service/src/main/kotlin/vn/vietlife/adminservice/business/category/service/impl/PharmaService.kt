package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaDTO
import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Pharma
import vn.vietlife.adminservice.business.category.entity.PharmaUnitConversion
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.exception.PharmaValidationException
import vn.vietlife.adminservice.business.category.repository.PharmaRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.service.PharmaUnitConversionService
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.string.normalizeAndRemoveDiacritics
import java.util.*

@Service
@Transactional
class PharmaService(
    override val repository: PharmaRepository,
    objectMapper: ObjectMapper,
    private val jpaUtils: JpaUtils,
    private val pharmaGroupService: PharmaGroupService,
    private val pharmaUnitConversionService: PharmaUnitConversionService,
) : ACategoryService<Pharma>(repository, objectMapper) {

    @Value(value = "\${pharma.name.min-length}")
    val nameMinLength: Int? = null
    override fun validateCreate(entity: Pharma): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    @Override
    override fun create(entity: Pharma): Pharma {
        entity.apply {
            code = generateCodeThenIncrease(entity)
        }

        return super.create(entity).also {
            pharmaUnitConversionService.addPharmaUnitConversion(
                PharmaUnitConversion(
                    pharmaId = it.id,
                    level = 1,
                    sourceUnit = entity.unitStorageId
                )
            )
        }
    }

    override fun update(id: UUID, entity: Pharma): Pharma {
        return super.update(id, entity).also {
            val maxLevelUnit = pharmaUnitConversionService.getMaxLevelUnit(id)
            if (maxLevelUnit?.sourceUnit != entity.unitStorageId && maxLevelUnit != null && maxLevelUnit.level > 1) {
                throw PharmaValidationException("notValidate", "Đã khởi tạo quy đổi đơn vị lớn hơn cấp 1")
            }
            if (maxLevelUnit?.sourceUnit != entity.unitStorageId) {
                pharmaUnitConversionService.getByPharmaIdAndLevel(id, 1)?.apply {
                    sourceUnit = entity.unitStorageId
                    pharmaUnitConversionService.save(this)
                }
            }
        }
    }

    fun search(searchModel: SearchPharmaRequestDTO, pageable: Pageable): Page<PharmaDTO> {
        return repository.search(searchModel, pageable)
    }

    fun getPharmaCode(name: String): String {
        var newCode = ""
        var suffix: Int? = null
        if (name.length < nameMinLength!!) {
            throw PharmaValidationException("nameTooShort", "Name must be greater than or equal to $nameMinLength")
        }
        var nameIdx = 0
        while (newCode.length < nameMinLength!!) {
            if (name[nameIdx] != ' ') {
                newCode += name[nameIdx]
            }
            nameIdx++
        }
        newCode = newCode.normalizeAndRemoveDiacritics()

        val existsCodes = repository.getListCodeExistsByCode(newCode)
        while (existsCodes.contains((newCode + (suffix ?: "")).uppercase())) {
            suffix = (suffix ?: 0) + 1
        }
        return (newCode + (suffix ?: "")).uppercase()
    }

    fun generateCodeThenIncrease(entity: Pharma): String {
        return generateCode(entity).also {
            jpaUtils.increaseSeqByTableName("pharma")
        }
    }

    fun generateCode(entity: Pharma): String {
        val groupCode =
            pharmaGroupService.findById(entity.pharmaGroup!!).run {
                this.code
            }
        val pharmaCode = getPharmaCode(entity.name!!)

        val seq: String = "${jpaUtils.getCurrentSeqByTableName("pharma")}".padStart(4, '0')
        return "${groupCode}${pharmaCode}${seq}"
    }

    override val categoryType: CategoryType
        get() = CategoryType.PHARMA

    fun getPharmaPrice(pharmaId: UUID, priceType: UUID) = repository.getPharmaPrice(pharmaId, priceType)
    fun searchSimple(searchModel: SearchPharmaRequestDTO, pageable: Pageable): Page<PharmaDTO> {
        return repository.searchSimple(searchModel, pageable)
    }

    fun getAllPharma(): List<Pharma> {
        return repository.findByIsActiveTrueAndIsDeletedFalse()
    }

    fun getPharmaByCodesAndTypeId(codes: List<String>, pharmaTypeId: UUID): List<Pharma> {
        return repository.findAllByCodeInAndIsDeletedFalseAndIsActiveTrue(codes)
    }

    fun getAllPharmaUnits(id: UUID): List<Category> {
        return pharmaUnitConversionService.getAllPharmaSourceUnits(id)
    }


}