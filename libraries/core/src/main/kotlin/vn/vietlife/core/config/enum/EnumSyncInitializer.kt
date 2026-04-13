package vn.vietlife.core.config

import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationContextInitializer
import org.springframework.context.ConfigurableApplicationContext
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider
import org.springframework.core.env.get
import org.springframework.core.type.filter.AnnotationTypeFilter
import vn.vietlife.core.config.enum.PostgresEnum
import java.sql.Connection
import java.sql.DriverManager

/**
 * Hướng dẫn cấu hình ánh xạ Enum với kiểu dữ liệu Custom Enum trong PostgreSQL.
 * Khi thêm một service mới, nhớ thêm addInitializers(EnumSyncInitializer()) vào hàm main
 *
 * ```
 * @PostgresEnum("hms.test")
 * enum class Test {
 *     PENDING, CONFIRMED, CANCELLED
 * }
 *
 * class TestnumType :
 *     PostgreSQLEnumType<Test>(Test::class)
 *
 * @Entity
 * @Table(name = "vs_test", schema = "hms")
 * class TestEntity {
 *     @Id
 *     @GeneratedValue(strategy = GenerationType.IDENTITY)
 *     var id: Long = 0
 *
 *     @Type(TestnumType::class)
 *     @Column(columnDefinition = "hms.test")
 *     var test: Test? = null
 *
 * }
 *```
 *
 */
class EnumSyncInitializer : ApplicationContextInitializer<ConfigurableApplicationContext> {
    private val logger = LoggerFactory.getLogger(EnumSyncInitializer::class.java)

    override fun initialize(ctx: ConfigurableApplicationContext) {
        val env = ctx.environment
        val url = env["spring.datasource.url"] ?: return
        val username = env["spring.datasource.username"] ?: return
        val password = env["spring.datasource.password"] ?: return

        DriverManager.getConnection(url, username, password).use { conn ->
            conn.autoCommit = true
            scanEnumClasses().forEach { clazz ->
                val typeName = clazz.getAnnotation(PostgresEnum::class.java).typeName
                @Suppress("UNCHECKED_CAST")
                syncEnum(conn, typeName, clazz as Class<out Enum<*>>)
            }
        }
    }

    private fun scanEnumClasses(): List<Class<*>> {
        val scanner = ClassPathScanningCandidateComponentProvider(false).apply {
            addIncludeFilter(AnnotationTypeFilter(PostgresEnum::class.java))
        }
        return scanner
            .findCandidateComponents("vn.vietlife")
            .mapNotNull { beanDef ->
                runCatching {
                    Class.forName(beanDef.beanClassName).takeIf { it.isEnum }
                }.getOrNull()
            }
    }

    private fun syncEnum(conn: Connection, typeName: String, enumClass: Class<out Enum<*>>) {
        val enumValues = enumClass.enumConstants.map { it.name }

        if (!enumTypeExists(conn, typeName)) {
            val valueList = enumValues.joinToString(", ") { "'$it'" }
            conn.createStatement().use {
                it.execute("CREATE TYPE $typeName AS ENUM ($valueList)")
            }
            logger.info("[EnumSync] Created '$typeName': $enumValues")
            return
        }

        val dbValues = mutableListOf<String>()
        conn.createStatement()
            .executeQuery("SELECT unnest(enum_range(NULL::$typeName))::text")
            .use { rs -> while (rs.next()) dbValues += rs.getString(1) }

        enumValues.filterNot { it in dbValues }.forEach { value ->
            runCatching {
                conn.createStatement().use {
                    it.execute("ALTER TYPE $typeName ADD VALUE IF NOT EXISTS '$value'")
                }
                logger.info("[EnumSync] Added '$value' → '$typeName'")
            }.onFailure {
                logger.warn("[EnumSync] Skip '$value' in '$typeName': ${it.message}")
            }
        }
    }

    private fun enumTypeExists(conn: Connection, typeName: String): Boolean {
        val schema = typeName.substringBefore('.')
        val type = typeName.substringAfter('.')
        return conn.prepareStatement(
            """
            SELECT EXISTS (
                SELECT 1 FROM pg_type t
                JOIN pg_namespace n ON n.oid = t.typnamespace
                WHERE t.typname = ? AND n.nspname = ? AND t.typtype = 'e'
            )
        """
        ).use { ps ->
            ps.setString(1, type)
            ps.setString(2, schema)
            ps.executeQuery().use { rs -> rs.next(); rs.getBoolean(1) }
        }
    }
}