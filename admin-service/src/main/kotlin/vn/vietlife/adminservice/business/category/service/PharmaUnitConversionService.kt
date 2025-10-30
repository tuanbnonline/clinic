package vn.vietlife.adminservice.business.category.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.PharmaUnitConversion
import vn.vietlife.adminservice.business.category.exception.PharmaUnitConversionNotFoundException
import vn.vietlife.adminservice.business.category.exception.PharmaUnitConversionValidateException
import vn.vietlife.adminservice.business.category.repository.PharmaUnitConversionRepository
import java.util.*

@Service
@Transactional
class PharmaUnitConversionService(
    private val pharmaUnitConversionRepository: PharmaUnitConversionRepository,
) {

    fun editPharmaUnitConversion(id: UUID, body: PharmaUnitConversion): PharmaUnitConversion {
        val maxLevelUnit =
            pharmaUnitConversionRepository.findFirstByPharmaIdOrderByLevelDesc(body.pharmaId!!)
        return getById(id).apply {
            if (level != maxLevelUnit?.level) {
                throw PharmaUnitConversionValidateException("cannotEdit", "Không được sửa bản ghi này")
            }
            this.sourceUnit = body.sourceUnit
            this.conversionRate = body.conversionRate
            pharmaUnitConversionRepository.save(this)
        }
    }


    fun getById(id: UUID): PharmaUnitConversion {
        return pharmaUnitConversionRepository.findById(id)
            .orElseThrow { PharmaUnitConversionNotFoundException("notFound", "Pharma unit conversion not found") }
    }


    fun addPharmaUnitConversion(request: PharmaUnitConversion): PharmaUnitConversion {
        if (pharmaUnitConversionRepository.existsByPharmaIdAndSourceUnit(request.pharmaId!!, request.sourceUnit!!)) {
            throw PharmaUnitConversionValidateException("invalidate", "Không thể thêm đơn vị nguồn đã có")
        }
        val maxLevelUnit =
            pharmaUnitConversionRepository.findFirstByPharmaIdOrderByLevelDesc(request.pharmaId!!)

        return pharmaUnitConversionRepository.save(request.apply {
            level = (maxLevelUnit?.level ?: 0) + 1
            destinationUnit = maxLevelUnit?.sourceUnit
        })
    }

    fun deletePharmaUnitConversion(id: UUID) {
        getById(id).run {
            if (this.level <= 1) {
                throw PharmaUnitConversionValidateException("invalidate", "Không thể xóa đơn vị nhỏ nhất")
            }
            pharmaUnitConversionRepository.deleteById(id)
        }

    }

    fun getAllPharmaUnitConversions(pharmaId: UUID): List<PharmaUnitConversion> {
        return pharmaUnitConversionRepository.findAllByPharmaId(pharmaId)
    }


}