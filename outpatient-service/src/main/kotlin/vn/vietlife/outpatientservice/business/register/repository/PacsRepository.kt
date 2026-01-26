package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.register.entity.PacsGenerateSeq
import java.time.LocalDate
import java.util.*

@Repository
interface PacsRepository : JpaRepository<PacsGenerateSeq, UUID> {

    fun findFirstByTableName(tableName: String): PacsGenerateSeq?
    fun findFirstByTableNameAndDate(tableName: String, date: LocalDate): PacsGenerateSeq?
}