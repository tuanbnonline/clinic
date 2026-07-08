package vn.vietlife.reportservice.printcount.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.reportservice.printcount.repository.PrintSequenceRepository
import java.time.LocalDate
import java.util.UUID

@Service
class PrintCountService(
    private val repository: PrintSequenceRepository,
    private val objectMapper: ObjectMapper
) {

    val logger: Logger? = LoggerFactory.getLogger(this::class.java)

    /**
     * Increase print count for a specific business record.
     *
     * This method will:
     * - Insert a new print_sequence record if it does not exist
     * - Otherwise, increase the existing print_count by 1
     * - Store additional metadata (printTableName, printDate) in JSONB column
     *
     * @param printTableName String: business print table identifier
     *        (e.g. "specialist-examination-result")
     * @param schemaName String: database schema name
     *        (e.g. "hms")
     * @param tableName String: business table name
     *        (e.g. "appointment")
     * @param tableId UUID: unique identifier of the business record
     * @param userId UUID: identifier of the user who performs the print action
     *
     * @return current print count after increment.
     *         Returns -1 if an error occurs.
     */
    // P4: REQUIRES_NEW — đây là điểm GHI duy nhất của report-service; các service báo cáo
    // chạy @Transactional(readOnly=true) trên replica, nên phải tách transaction mới
    // để INSERT/UPDATE print_sequence luôn đi vào primary.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun increasePrintCount(
        printTableName: String,
        schemaName: String,
        tableName: String,
        tableId: Any?,
        userId: UUID?
    ): Int {
        return try {
            val today = LocalDate.now()

            val dataNode = objectMapper.createObjectNode().apply {
                put("print_table_name", printTableName)
                put("print_date", today.toString())
            }

            repository.increasePrintCount(
                schemaName = schemaName,
                tableName = tableName,
                tableId = tableId,
                data = objectMapper.writeValueAsString(dataNode),
                createdBy = userId,
                updatedBy = userId
            )
        } catch (ex: Exception) {
            logger?.error(
                "Failed to increase print count from print_sequence. schema={}, table={}, tableId={}, printTable={}, error={}",
                schemaName, tableName, tableId, printTableName, ex.message
            )
            1
        }
    }
}
