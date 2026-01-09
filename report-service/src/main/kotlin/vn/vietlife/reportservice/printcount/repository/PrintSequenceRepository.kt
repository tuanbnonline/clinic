package vn.vietlife.reportservice.printcount.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.reportservice.printcount.entity.PrintSequenceEntity
import java.util.UUID

@Repository
interface PrintSequenceRepository: JpaRepository<PrintSequenceEntity, UUID> {

    @Query(
        value = """
            INSERT INTO hms.print_sequence (
                id,
                schema_name,
                table_name,
                table_id,
                print_count,
                data,
                created_at,
                created_by,
                last_updated_at,
                last_updated_by
            )
            VALUES (
                gen_random_uuid(),
                :schemaName,
                :tableName,
                :tableId,
                1,
                CAST(:data AS jsonb),
                now(),
                :createdBy,
                now(),
                :updatedBy
            )
            ON CONFLICT (table_id, table_name, schema_name)
            DO UPDATE
            SET
                print_count = hms.print_sequence.print_count + 1,
                data        = CAST(:data AS jsonb),
                last_updated_at  = now(),
                last_updated_by  = :updatedBy
            RETURNING print_count
        """,
        nativeQuery = true
    )
    fun increasePrintCount(
        schemaName: String,
        tableName: String,
        tableId: Any?,
        data: String,
        createdBy: UUID?,
        updatedBy: UUID?
    ): Int

}
