package vn.vietlife.paraclinicalservice.business.dto.projection

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import java.util.*

interface RegisterServiceProjection {
    val id: UUID
    val name: String
    val status: RegisterServiceStatus
    val serviceResultHeader: UUID
}