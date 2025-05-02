package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.register.entity.SeqGenerateTableEntity

interface SeqGenerateTableRepository : JpaRepository<SeqGenerateTableEntity, Long> {
    fun findFirstByTableName(tableName: String): SeqGenerateTableEntity?
}