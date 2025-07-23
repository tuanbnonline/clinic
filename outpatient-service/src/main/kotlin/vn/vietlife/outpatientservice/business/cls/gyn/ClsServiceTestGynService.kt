package vn.vietlife.outpatientservice.business.cls.gyn

import org.modelmapper.ModelMapper
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceTestGyn

@Service
class ClsServiceTestGynService(
    val clsServiceTestGynRepository: ClsServiceTestGynRepository,
    val modelMapper: ModelMapper
) {

}