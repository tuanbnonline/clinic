package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.paraclinicalservice.business.entity.PacsResultEntity
import java.util.*

interface PacsResultRepository : JpaRepository<PacsResultEntity, UUID> {

    fun findByPacsCode(pacsCode: String): PacsResultEntity?
}