package vn.vietlife.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.sql.PreparedStatement
import java.sql.ResultSet
import javax.sql.DataSource
import vn.vietlife.exception.NoDataToExportException

@Service
class JdbcStreamingService(
    private val dataSource: DataSource
) {

    @Transactional(readOnly = true)
    @Suppress("SqlSourceToSinkFlow")
    fun stream(
        sql: String,
        fetchSize: Int = 500,
        binder: (PreparedStatement) -> Unit = {},
        consumer: (ResultSet) -> Unit
    ) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false

            conn.prepareStatement(
                sql,
                ResultSet.TYPE_FORWARD_ONLY,
                ResultSet.CONCUR_READ_ONLY
            ).use { ps ->

                ps.fetchSize = fetchSize
                binder(ps)

                ps.executeQuery().use { rs ->
                    while (rs.next()) {
                        consumer(rs)
                    }
                }
            }
        }
    }

    @Transactional(readOnly = true)
    fun <T> validateAndStream(
        sql: String,
        fetchSize: Int = 500,
        binder: (PreparedStatement) -> Unit = {},
        mapper: (index: Int, rs: ResultSet) -> T,
        consumer: (T) -> Unit
    ) {
        var hasData = false
        var rowIndex = 1
        val start = System.currentTimeMillis()

        stream(sql, fetchSize, binder) { rs ->
            hasData = true

            val mapped = mapper(rowIndex, rs)
            consumer(mapped)

            rowIndex++
        }

        if (!hasData) {
            throw NoDataToExportException()
        }
    }
}