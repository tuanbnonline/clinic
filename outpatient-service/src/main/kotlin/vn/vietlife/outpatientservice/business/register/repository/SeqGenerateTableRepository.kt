package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.register.entity.SeqGenerateTableEntity
import java.util.*

interface SeqGenerateTableRepository : JpaRepository<SeqGenerateTableEntity, UUID> {
    fun findFirstByTableName(tableName: String): SeqGenerateTableEntity?
}