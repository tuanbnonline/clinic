package vn.vietlife.utils.query

class NativeQueryBuilder {

    private val select = StringBuilder()
    private val from = StringBuilder()
    private val joins = StringBuilder()
    private val where = StringBuilder()
    private val orderBy = StringBuilder()

    val params = mutableMapOf<String, Any>()

    fun select(sql: String): NativeQueryBuilder {
        select.append(sql)
        return this
    }

    fun from(sql: String): NativeQueryBuilder {
        from.append(sql)
        return this
    }

    fun join(sql: String): NativeQueryBuilder {
        joins.append(" ").append(sql).append(" ")
        return this
    }

    fun where(sql: String): NativeQueryBuilder {
        if (where.isEmpty()) {
            where.append(" WHERE ").append(sql)
        } else {
            where.append(" AND ").append(sql)
        }
        return this
    }

    fun orderBy(sql: String): NativeQueryBuilder {
        orderBy.clear()
        orderBy.append(" ORDER BY ").append(sql)
        return this
    }

    fun param(key: String, value: Any): NativeQueryBuilder {
        params[key] = value
        return this
    }

    fun buildDataQuery(): String {
        return "$select $from $joins $where $orderBy"
    }

    fun buildCountQuery(): String {
        return "SELECT COUNT(*) $from $joins $where"
    }
}
