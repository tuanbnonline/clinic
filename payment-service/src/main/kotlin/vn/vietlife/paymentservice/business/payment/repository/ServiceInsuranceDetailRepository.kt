package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.entity.ServiceInsuranceDetail
import java.util.*

@Repository
interface ServiceInsuranceDetailRepository : JpaRepository<ServiceInsuranceDetail, UUID> {

    fun deleteAllByServiceInsuranceId(serviceInsuranceId: UUID)
}
