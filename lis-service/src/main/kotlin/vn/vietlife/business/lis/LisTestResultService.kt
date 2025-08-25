package vn.vietlife.business.lis

import org.springframework.stereotype.Service
import vn.vietlife.business.lis.test_result.dto.HisModel

@Service
class LisTestResultService(
    val lisOrderRepository: LisOrderRepository,
    val lisOrderDetailRepository: LisOrderDetailRepository,
    val specimenRepository: SpecimenRepository,
    val lisSpecimenTestRepository: SpecimenTestRepository
) {
    fun saveHis(hisModel: HisModel) {
        val orders = hisModel.orders
        val orderDetails = hisModel.orderDetails
        val specimens = hisModel.specimens
        val specimenTests = hisModel.specimenTests
        orders?.let {
            lisOrderRepository.saveAll(it)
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