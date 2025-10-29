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

    fun changeUnit() {

    }

    fun getById(id: UUID): PharmaUnitConversion {
        return pharmaUnitConversionRepository.findById(id)
            .orElseThrow { PharmaUnitConversionNotFoundException("notFound", "Pharma unit conversion not found") }
    }


    fun addPharmaUnitConversion(request: PharmaUnitConversion): PharmaUnitConversion {
        if (pharmaUnitConversionRepository.existsByPharmaIdAndSourceUnit(request.pharmaId!!, request.sourceUnit!!)) {
            throw PharmaUnitConversionValidateException("invalidate", "Không thể thêm đơn vị nguồn đã có")
        }
        val level = pharmaUnitConversionRepository.getCurrentLevelPharmaId(request.pharmaId!!) + 1
        return pharmaUnitConversionRepository.save(request.apply { this.level = level })

    }

    fun deletePharmaUnitConversion(id: UUID) {
        getById(id).run {
            if (this.level <= 0) {
                throw PharmaUnitConversionValidateException("invalidate", "Không thể xóa đơn vị nhỏ nhất")
            }
            pharmaUnitConversionRepository.deleteById(id)
        }

    }

    fun getAllPharmaUnitConversions(pharmaId: UUID): List<PharmaUnitConversion> {
        return pharmaUnitConversionRepository.findAllByPharmaId(pharmaId)
    }


}