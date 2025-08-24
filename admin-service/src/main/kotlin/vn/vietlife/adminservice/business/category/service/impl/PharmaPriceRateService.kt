package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.PharmaPriceRate
import vn.vietlife.adminservice.business.category.exception.PharmaPriceRateExceptionNotFoundException
import vn.vietlife.adminservice.business.category.repository.PharmaPriceRateRepository
import java.math.BigDecimal
import java.util.*

@Service
class PharmaPriceRateService(
    private var pharmaPriceRateRepository: PharmaPriceRateRepository,
) {
    fun getPharmaPriceRateByTypeIdAndGroupId(typeId: UUID, groupId: UUID?): PharmaPriceRate {
        return pharmaPriceRateRepository.findByPharmaTypeAndPharmaGroup(typeId, groupId).firstOrNull()
            ?: throw PharmaPriceRateExceptionNotFoundException("notFound", "Pharma price rate not found")
    }

    fun getByPharmaId(pharmaId: UUID, price: BigDecimal): PharmaPriceRate? {
        return pharmaPriceRateRepository.findByPharmaId(pharmaId, price)
    }

}