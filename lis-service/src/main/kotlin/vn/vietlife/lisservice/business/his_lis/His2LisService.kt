package vn.vietlife.lisservice.business.his_lis

import org.springframework.stereotype.Service
import vn.vietlife.lisservice.business.lis.order.*
import vn.vietlife.lisservice.business.lis.specimen.*
import vn.vietlife.lisservice.business.lis.test_result.dto.HisModel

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