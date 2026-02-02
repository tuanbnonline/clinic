package vn.vietlife.lisservice.business.service

import org.springframework.stereotype.Service
import vn.vietlife.lisservice.business.dto.HisModel
import vn.vietlife.lisservice.business.repository.LisOrderDetailRepository
import vn.vietlife.lisservice.business.repository.LisOrderRepository
import vn.vietlife.lisservice.business.repository.SpecimenRepository
import vn.vietlife.lisservice.business.repository.SpecimenTestRepository

@Service
class His2LisService(
    val lisOrderRepository: LisOrderRepository,
    val lisOrderDetailRepository: LisOrderDetailRepository,
    val specimenRepository: SpecimenRepository,
    val lisSpecimenTestRepository: SpecimenTestRepository
) {

    fun saveHis(hisModel: HisModel) {
        val order = hisModel.order
        val orderDetails = hisModel.orderDetails
        val specimens = hisModel.specimens
        val specimenTests = hisModel.specimenTests
        order?.let {
            lisOrderRepository.save(it)
        }
        orderDetails?.let {
            lisOrderDetailRepository.saveAll(it)
        }
        specimens?.let {
            specimenRepository.saveAll(it)
        }
        specimenTests?.let {
            lisSpecimenTestRepository.saveAll(it)
        }
    }

}