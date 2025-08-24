package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeMethod
import java.util.*

interface FeeMethodRepository: JpaRepository<HmsFeeMethod, UUID>  {
}