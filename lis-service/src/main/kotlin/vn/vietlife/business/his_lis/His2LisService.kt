package vn.vietlife.business.his_lis

import org.springframework.stereotype.Service
import vn.vietlife.business.lis.order.LisOrderDetailRepository
import vn.vietlife.business.lis.order.LisOrderRepository
import vn.vietlife.business.lis.specimen.SpecimenRepository
import vn.vietlife.business.lis.specimen.SpecimenTestRepository
import vn.vietlife.business.lis.test_result.dto.HisModel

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
        val specimen = hisModel.specimen
        val specimenTests = hisModel.specimenTests
        order?.let {
            lisOrderRepository.save(it)
        }
        orderDetails?.let {
            lisOrderDetailRepository.saveAll(it)
        }
        specimen?.let {
            specimenRepository.save(it)
        }
        specimenTests?.let {
            lisSpecimenTestRepository.saveAll(it)
        }
    }

}