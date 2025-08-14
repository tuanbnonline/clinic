package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaProtocol
import java.util.*

interface PharmaProtocolRepository : JpaRepository<PharmaProtocol, UUID> {
}