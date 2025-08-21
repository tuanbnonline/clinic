package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharma
import java.util.*

interface FeePharmaRepository : JpaRepository<FeePharma, UUID> {
}