package vn.vietlife.reportservice.config

import com.zaxxer.hikari.HikariDataSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource
import org.springframework.transaction.support.TransactionSynchronizationManager
import javax.sql.DataSource

/**
 * P4 (kế hoạch hợp nhất): tách đọc/ghi cho report-service.
 *
 * - Transaction readOnly=true  -> replica  (REPORT_REPLICA_DB_URL)
 * - Transaction ghi / không có transaction / DDL lúc boot -> primary (DATABASE_URL)
 * - Không cấu hình replica (mặc định) -> chạy 100% primary như trước, không đổi hành vi.
 *
 * Bắt buộc bọc LazyConnectionDataSourceProxy: JpaTransactionManager lấy connection
 * NGAY khi mở transaction, trước khi cờ readOnly được ghi vào
 * TransactionSynchronizationManager — không lazy thì mọi transaction đều rơi vào primary.
 */
@Configuration
class ReadReplicaDataSourceConfig(
    @Value("\${spring.datasource.url}") private val primaryUrl: String,
    @Value("\${report.datasource.replica.url:}") private val replicaUrl: String,
    @Value("\${spring.datasource.username}") private val dbUsername: String,
    @Value("\${spring.datasource.password}") private val dbPassword: String,
) {

    @Bean
    @Primary
    fun dataSource(): DataSource {
        val primary = pool("report-primary", primaryUrl, readOnly = false)
        if (replicaUrl.isBlank() || replicaUrl == primaryUrl) {
            return primary
        }
        val replica = pool("report-replica", replicaUrl, readOnly = true)
        val routing = object : AbstractRoutingDataSource() {
            override fun determineCurrentLookupKey(): Any =
                if (TransactionSynchronizationManager.isCurrentTransactionReadOnly()) KEY_REPLICA
                else KEY_PRIMARY
        }
        routing.setTargetDataSources(mutableMapOf<Any, Any>(KEY_PRIMARY to primary, KEY_REPLICA to replica))
        routing.setDefaultTargetDataSource(primary)
        routing.afterPropertiesSet()
        return LazyConnectionDataSourceProxy(routing)
    }

    // Thông số pool giữ nguyên giá trị spring.datasource.hikari.* cũ trong application.yml
    // (bean tự tạo nên auto-config Hikari không còn áp các property đó).
    private fun pool(name: String, url: String, readOnly: Boolean): HikariDataSource =
        HikariDataSource().apply {
            poolName = name
            jdbcUrl = url
            username = dbUsername
            password = dbPassword
            driverClassName = "org.postgresql.Driver"
            maximumPoolSize = 10
            minimumIdle = 5
            idleTimeout = 30_000
            maxLifetime = 1_800_000
            connectionTimeout = 30_000
            isReadOnly = readOnly
        }

    companion object {
        const val KEY_PRIMARY = "primary"
        const val KEY_REPLICA = "replica"
    }
}
