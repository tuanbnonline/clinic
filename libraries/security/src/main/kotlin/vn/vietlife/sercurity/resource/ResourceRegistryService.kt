package vn.vietlife.sercurity.resource

import jakarta.persistence.Column
import jakarta.persistence.EntityManager
import jakarta.persistence.ManyToMany
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.persistence.Version
import jakarta.persistence.metamodel.EntityType
import org.springframework.beans.factory.annotation.Value
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.utils.abac.ResourceDef
import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.util.*
import kotlin.jvm.Transient

@Service
class ResourceRegistryService(
    private val entityManager: EntityManager,
    private val jdbcTemplate: JdbcTemplate,
    @Value("\${spring.application.name}") private val serviceName: String
) {

    @Transactional
    fun registerResources() {
        val metamodel = entityManager.metamodel

        metamodel.entities.forEach { entityType ->
            val clazz = entityType.javaType
            val resourceDef = clazz.getAnnotation(ResourceDef::class.java)
                ?: return@forEach
            val table = clazz.getAnnotation(Table::class.java)

            val resourceId = saveResource(entityType, resourceDef, table)
            saveResourceAttributes(entityType, resourceDef, resourceId)
        }
    }

    private fun saveResource(entityType: EntityType<*>, resourceDef: ResourceDef, table: Table?): UUID {
        val tableName = table?.name ?: entityType.name
        val schemaName = table?.schema ?: ""

        jdbcTemplate.update(
            """
                INSERT INTO system.sys_resource (
                                    code,
                                    name,
                                    owner_service,
                                    schema_name,
                                    table_name,
                                    description,
                                    is_active
                                )
                                VALUES (?, ?, ?, ?, ?, ?, ?)
                                ON CONFLICT (code, schema_name, owner_service)
                DO UPDATE SET
                    name = EXCLUDED.name,
                    table_name = EXCLUDED.table_name,
                    description = EXCLUDED.description,
                    is_active = EXCLUDED.is_active
                WHERE system.sys_resource.name IS DISTINCT FROM EXCLUDED.name
                   OR system.sys_resource.table_name IS DISTINCT FROM EXCLUDED.table_name
                   OR system.sys_resource.description IS DISTINCT FROM EXCLUDED.description
                   OR system.sys_resource.is_active IS DISTINCT FROM EXCLUDED.is_active
                """.trimIndent(),
            resourceDef.code,
            resourceDef.name,
            serviceName,
            schemaName,
            tableName,
            "",
            true
        )

        return getResourceId(resourceDef.code, schemaName, serviceName)
    }

    private fun saveResourceAttributes(
        entityType: EntityType<*>,
        resourceDef: ResourceDef,
        resourceId: UUID
    ) {
        val clazz = entityType.javaType
        val resourceCode = resourceDef.code

        getAllPersistentFields(clazz)
            .filter(::isAttributeField)
            .forEach { field ->
                val attrName = resolveAttributeName(field)
                val attrCode = "${resourceCode}.${toUpperSnakeCase(attrName)}"

                upsertResourceAttribute(
                    resourceId,
                    code = attrCode,
                    name = field.name
                )
            }
    }

    private fun getResourceId(
        code: String,
        schemaName: String,
        ownerService: String
    ): UUID =
        jdbcTemplate.queryForObject(
            """
            SELECT id
            FROM system.sys_resource
            WHERE code = ? AND schema_name = ? AND owner_service = ?
        """.trimIndent(),
            UUID::class.java,
            code,
            schemaName,
            ownerService
        )!!


    private fun getAllPersistentFields(clazz: Class<*>): List<Field> {
        val fields = mutableListOf<Field>()
        var current: Class<*>? = clazz

        while (current != null && current != Any::class.java) {
            fields += current.declaredFields
            current = current.superclass
        }

        return fields
    }

    private fun isAttributeField(field: Field): Boolean =
        !Modifier.isStatic(field.modifiers) &&
                !field.isAnnotationPresent(Transient::class.java) &&
                !field.isAnnotationPresent(OneToMany::class.java) &&
                !field.isAnnotationPresent(ManyToMany::class.java) &&
                !field.isAnnotationPresent(ManyToOne::class.java) &&
                !field.isAnnotationPresent(Version::class.java)

    private fun resolveAttributeName(field: Field): String =
        field.getAnnotation(Column::class.java)?.name
            ?.takeIf { it.isNotBlank() }
            ?: field.name

    private fun upsertResourceAttribute(
        resourceId: UUID,
        code: String,
        name: String
    ) {
        jdbcTemplate.update(
            """
        INSERT INTO system.sys_resource_attribute (
            resource_id,
            code,
            name,
            description,
            is_active
        )
        VALUES (?, ?, ?, ?, ?)
        ON CONFLICT (resource_id, code)
        DO UPDATE SET
            name = EXCLUDED.name,
            description = EXCLUDED.description,
            is_active = EXCLUDED.is_active
        """.trimIndent(),
            resourceId,
            code,
            name,
            "",
            true
        )
    }

    private fun toUpperSnakeCase(input: String): String =
        input
            .replace(Regex("([a-z0-9])([A-Z])"), "$1_$2")
            .uppercase()
}
