package vn.vietlife.utils.query

class NativeQueryBuilder {

    private val cte = StringBuilder()
    private val select = StringBuilder()
    private val from = StringBuilder()
    private val joins = StringBuilder()
    private val where = StringBuilder()
    private val orderBy = StringBuilder()

    private val params = mutableListOf<Any>()

    fun select(sql: String) = apply {
        select.append(" SELECT ").append(sql)
    }

    fun from(sql: String) = apply {
        from.append(" FROM ").append(sql)
    }

    fun join(sql: String) = apply {
        joins.append(" ").append(sql).append(" ")
    }

    fun where(sql: String) = apply {
        if (where.isBlank()) {
            where.append(" WHERE ").append(sql)
        } else {
            where.append(" AND ").append(sql)
        }
    }

    fun orderBy(sql: String) = apply {
        orderBy.clear()
        orderBy.append(" ORDER BY ").append(sql)
    }

    fun eq(column: String, value: Any?) = apply {
        if (value != null && value != "") {
            where("$column = ?")
            params.add(value)
        }
    }

    fun eqCast(column: String, value: Any?, dbType: String) = apply {
        if (value != null && value != "") {
            where("$column = CAST(? AS $dbType)")
            params.add(value)
        }
    }

    fun ne(column: String, value: Any?) = apply {
        if (value != null && value != "") {
            where("$column <> ?")
            params.add(value)
        }
    }

    fun neCast(column: String, value: Any?, dbType: String) = apply {
        if (value != null && value != "") {
            where("$column <> CAST(? AS $dbType)")
            params.add(value)
        }
    }

    fun like(column: String, value: String?) = apply {
        if (!value.isNullOrBlank()) {
            where("$column ILIKE ?")
            params.add("%$value%")
        }
    }

    fun likeUnaccent(column: String, value: String?) = apply {
        if (!value.isNullOrBlank()) {
            where("unaccent($column) ILIKE unaccent(?)")
            params.add("%$value%")
        }
    }

    fun between(column: String, from: Any?, to: Any?) = apply {
        if (from != null) {
            where("$column >= ?")
            params.add(from)
        }
        if (to != null) {
            where("$column < ?")
            params.add(to)
        }
    }

    fun between(column: String, range: Pair<Any?, Any?>?) = apply {
        if (range?.first != null) {
            where("$column >= ?")
            params.add(range.first!!)
        }
        if (range?.second != null) {
            where("$column < ?")
            params.add(range.second!!)
        }
    }

    fun with(name: String, query: String) = apply {
        if (cte.isBlank()) {
            cte.append(" WITH ")
        } else {
            cte.append(", ")
        }
        cte.append("$name AS ( $query )")
    }

    fun falseOrIn(column: String, values: Collection<*>?, flag: Boolean?) = apply {
        val safeFlag = flag ?: false

        if (values.isNullOrEmpty()) {
            where("(? = FALSE OR 1 = 0)")
            params.add(safeFlag)
        } else {
            val placeholders = values.joinToString(",") { "?" }
            where("(? = FALSE OR $column IN ($placeholders))")
            params.add(safeFlag)
            params.addAll(values.filterNotNull().map { it })
        }
    }

    fun `in`(column: String, values: Collection<*>?) = apply {
        if (!values.isNullOrEmpty()) {
            val placeholders = values.joinToString(",") { "?" }
            where("$column IN ($placeholders)")
            params.addAll(values.filterNotNull())
        }
    }

    fun inUnaccent(column: String, values: Collection<String>?) = apply {
        if (!values.isNullOrEmpty()) {
            val placeholders = values.joinToString(",") { "unaccent(?)" }
            where("unaccent($column) IN ($placeholders)")
            params.addAll(values)
        }
    }

    fun keywordUnaccent(value: String?, vararg columns: String) = apply {
        if (!value.isNullOrBlank() && columns.isNotEmpty()) {
            val conditions = columns.map { "unaccent($it) ILIKE unaccent(?)" }
            where("(" + conditions.joinToString(" OR ") + ")")
            repeat(columns.size) {
                params.add("%$value%")
            }
        }
    }

    fun orLike(value: String?, vararg columns: String) = apply {
        if (!value.isNullOrBlank()) {
            val conditions = columns.map { "$it ILIKE ?" }
            where("(" + conditions.joinToString(" OR ") + ")")
            repeat(columns.size) {
                params.add("%$value%")
            }
        }
    }

    fun buildDataQuery(): Pair<String, List<Any>> {
        return "$cte $select $from $joins $where $orderBy" to params
    }

    fun buildCountQuery(): Pair<String, List<Any>> {
        return "$cte SELECT COUNT(*) $from $joins $where" to params
    }

    fun addParams(vararg values: Any?) = apply {
        values.forEach {
            params.add(it ?: "")
        }
    }

}