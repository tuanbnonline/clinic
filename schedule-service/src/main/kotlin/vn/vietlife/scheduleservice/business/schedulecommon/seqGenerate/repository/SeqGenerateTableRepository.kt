package vn.vietlife.scheduleservice.business.schedulecommon.seqGenerate.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.scheduleservice.business.schedulecommon.seqGenerate.entity.SeqGenerateTable
import java.util.*

interface SeqGenerateTableRepository : JpaRepository<SeqGenerateTable, UUID> {
    fun findAllByTableNameIn(tableNames: Collection<String>): List<SeqGenerateTable>
}