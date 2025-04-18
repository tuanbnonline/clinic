package vn.vietlife.registerservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.registerservice.business.register.entity.SeqGenerateTableEntity

interface SeqGenerateTableRepository : JpaRepository<SeqGenerateTableEntity, Long> {
    fun findFirstByTableName(tableName: String): SeqGenerateTableEntity?
}