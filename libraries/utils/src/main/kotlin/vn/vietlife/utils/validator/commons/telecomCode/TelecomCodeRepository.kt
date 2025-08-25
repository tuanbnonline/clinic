package vn.vietlife.utils.validator.commons.telecomCode

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface TelecomCodeRepository : JpaRepository<TelecomCode, UUID> {
    fun findAllByIsActive(isActive: Boolean = true): MutableList<TelecomCode>
}