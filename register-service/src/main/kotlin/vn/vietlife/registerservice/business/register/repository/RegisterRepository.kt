package vn.vietlife.registerservice.business.register.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.registerservice.business.register.dto.RegisterSearchModel
import vn.vietlife.registerservice.business.register.entity.Register

interface RegisterRepository : JpaRepository<Register, Long> {

    @Query("select r from Register r")
    fun search(searchModel: RegisterSearchModel, pageable: Pageable): Page<Register>
}