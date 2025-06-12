package vn.vietlife.utils.validator.commons.telecomCode

import org.springframework.data.jpa.repository.JpaRepository

interface TelecomCodeRepository : JpaRepository<TelecomCode, Long> {
    fun findAllByIsActive(isActive: Boolean = true): MutableList<TelecomCode>
}