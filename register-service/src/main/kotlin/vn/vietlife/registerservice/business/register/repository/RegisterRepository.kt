package vn.vietlife.registerservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.registerservice.business.register.entity.Register

interface RegisterRepository : JpaRepository<Register, Long> {
}