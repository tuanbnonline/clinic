package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaProtocol

interface PharmaProtocolRepository : JpaRepository<PharmaProtocol, Long> {
}