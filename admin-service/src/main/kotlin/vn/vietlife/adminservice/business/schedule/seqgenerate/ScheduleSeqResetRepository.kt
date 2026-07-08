package vn.vietlife.adminservice.business.schedule.seqgenerate

import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface ScheduleSeqResetRepository : JpaRepository<SeqGenerateTable, UUID> {
    fun findAllByTableNameIn(tableNames: Collection<String>): List<SeqGenerateTable>
}
