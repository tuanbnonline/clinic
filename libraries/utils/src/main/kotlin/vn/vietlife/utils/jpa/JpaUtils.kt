package vn.vietlife.utils.jpa

import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import vn.vietlife.utils.jpa.dto.EmpJpaResponse
import vn.vietlife.utils.jpa.dto.SiteJpaResponse
import vn.vietlife.utils.jpa.dto.StorageJpaResponse
import java.util.*

@Component
class JpaUtils(
    private val entityManager: EntityManager,
) {

    fun getSiteById(siteId: UUID): SiteJpaResponse? {
        val sql =
            """
                select s.id,s.name,s.code
                from system.sys_site s 
                where s.id = :siteId and s.is_deleted = false and s.is_active = true
            """
                .trimIndent()
        val query = entityManager.createNativeQuery(sql)
        query.setParameter("siteId", siteId)
        val result = query.resultList.firstOrNull() ?: return null
        val row = result as Array<*>
        return SiteJpaResponse(id = row[0] as UUID, name = row[1] as String, code = row[2] as String)
    }

    fun getEmployeeByUserId(userId: UUID): EmpJpaResponse? {
        val sql =
            """
                select e.id,e.full_name,e.code,e.department_id
                from system.sys_employee e 
                    join system.sys_user u on e.id = u.employee_id
                where u.id = :userId and e.is_deleted = false and e.is_active = true
            """
                .trimIndent()
        val query = entityManager.createNativeQuery(sql)
        query.setParameter("userId", userId)
        val result = query.resultList.firstOrNull() ?: return null
        val row = result as Array<*>
        return EmpJpaResponse(
            id = row[0] as UUID?,
            name = row[1] as String?,
            code = row[2] as String?,
            departmentId = row[3] as UUID?
        )
    }


    fun getStorageById(storageId: UUID): StorageJpaResponse? {
        val sql =
            """
                select s.id,s.name,s.code
                from system.sys_storage s 
                where s.id = :storageId and s.is_deleted = false and s.is_active = true
            """
                .trimIndent()
        val query = entityManager.createNativeQuery(sql)
        query.setParameter("storageId", storageId)
        val result = query.resultList.firstOrNull() ?: return null
        val row = result as Array<*>
        return StorageJpaResponse(id = row[0] as UUID, name = row[1] as String, code = row[2] as String)
    }

    fun getCurrentSeqByTableName(tableName: String): Long? {
        val sql =
            """
                select seq.current_seq
                from hms.seq_generate_table seq 
                where seq.table_name = :tableName
            """
                .trimIndent()
        val query = entityManager.createNativeQuery(sql)
        query.setParameter("tableName", tableName)
        val result = query.resultList.firstOrNull()
        return if (result == null) {
            // Nếu chưa có bản ghi thì insert mới với seq = 1
            val uuid = UUID.randomUUID()
            entityManager.createNativeQuery(
                """
            insert into hms.seq_generate_table (id, table_name, current_seq)
            values (:uuid,:tableName, 1)
            """
            ).apply {
                setParameter("tableName", tableName)
                setParameter("uuid", uuid)
            }.executeUpdate()

            1L
        } else {
            (result as Number).toLong()
        }
    }

    fun increaseSeqByTableName(tableName: String, increment: Long = 1L): Int {
        val sql = """
        update hms.seq_generate_table
        set current_seq = current_seq + :increment
        where table_name = :tableName
    """.trimIndent()

        val query = entityManager.createNativeQuery(sql)
        query.setParameter("increment", increment)
        query.setParameter("tableName", tableName)

        return query.executeUpdate()
    }

}