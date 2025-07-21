package vn.vld.business.system

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.entity.system.ServiceParameter

@Repository
interface ServiceParameterRepository : JpaRepository<ServiceParameter, Long>