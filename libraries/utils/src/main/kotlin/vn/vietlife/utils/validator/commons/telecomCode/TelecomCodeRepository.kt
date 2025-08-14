package vn.vietlife.utils.validator.commons.telecomCode

import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface TelecomCodeRepository : JpaRepository<TelecomCode, UUID> {
    fun findAllByIsActive(isActive: Boolean = true): MutableList<TelecomCode>
}