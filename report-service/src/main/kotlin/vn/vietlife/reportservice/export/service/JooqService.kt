package vn.vietlife.reportservice.export.service

import org.jooq.*
import org.jooq.impl.DSL
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.export.*
import vn.vietlife.reportservice.export.JoinType
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class JooqService {
    fun toJooqTable(tq: TableQuery): Table<Record> {
        return DSL.table(DSL.name(tq.schema, tq.table)).`as`(tq.alias)
    }


    fun joinTables(
        base: Table<Record>,
        joins: List<JoinTableQuery>
    ): Table<Record> {
        var current = base


        joins.forEach { jq ->
            val table = toJooqTable(jq)
            val condition = jq.onConditions.map { cond ->
                val left = DSL.field(DSL.name(cond.left.tableAlias, cond.left.column))
                var right = when (val r = cond.right) {
                    is FieldRefQuery -> DSL.field(DSL.name(r.tableAlias, r.column))
                    else -> DSL.`val`(r)
                }
                when (cond.operator) {
                    "=" -> buildEnumCastCondition(left, cond.left, cond.right, right, null)
                    ">" -> left.gt(right)
                    "<" -> left.lt(right)
                    "!=" -> left.ne(right)
                    else -> left.eq(right)
                }
            }.reduce { acc, c -> acc.and(c) }

            current = when (jq.joinType) {
                JoinType.LEFT -> current.leftJoin(table).on(condition)
                JoinType.RIGHT -> current.rightJoin(table).on(condition)
                JoinType.INNER -> current.join(table).on(condition)
                JoinType.SUB_QUERY -> current.leftJoin(jq.table).on(condition)
            }
        }

        return current
    }

    fun buildDimSelectFields(dim: Dim?): List<SelectField<*>> {
        if (dim == null) return emptyList()

        return dim.selectFields
            .filter { it.isSelected == true }
            .mapNotNull { field ->
                when {
                    field.expression
                        ?.trim()
                        ?.startsWith("distinct", ignoreCase = true) == true -> {
                        DSL.field(DSL.sql(field.expression))
                    }

                    !field.expression.isNullOrBlank() ->
                        DSL.field(field.expression)
                            .`as`(field.fieldAlias)

                    !field.tableAlias.isNullOrBlank() && !field.column.isNullOrBlank() ->
                        DSL.field(DSL.name(field.tableAlias, field.column))
                            .`as`(field.fieldAlias)

                    else -> null
                }
            }
    }


    fun buildFactSelectFields(fact: Fact?): List<SelectField<*>> {
        if (fact == null) return emptyList()
        return fact.funcFields
            .filter { it.isSelected == true }
            .map {
                val isNumericAgg = it.func?.uppercase() in listOf("SUM", "AVG")
                val baseType = if (isNumericAgg) BigDecimal::class.java else Any::class.java
                val rawField = if (it.case == null) {
                    val field = DSL.field(DSL.name(it.tableAlias, it.column), baseType)
                    if (baseType == BigDecimal::class.java)
                        DSL.coalesce(field, BigDecimal.ZERO) else field
                } else
                    buildCase(it.case!!)

                val agg = when (it.func?.uppercase()) {
                    "SUM" -> DSL.sum(rawField as Field<out Number>)
                    "COUNT" -> {
                        if (it.isDistinct == true) {
                            DSL.countDistinct(rawField)
                        } else {
                            DSL.count(rawField)
                        }
                    }
                    "MAX" -> DSL.max(rawField)
                    "MIN" -> DSL.min(rawField)
                    "AVG" -> DSL.avg(rawField as Field<out Number>)
                    else -> rawField
                }

                agg.`as`(it.fieldAlias)
            }
    }

    fun buildWhenCondition(cond: SelectFieldSpec.Case.WhenCondition): Condition {
        return when (cond) {
            is SelectFieldSpec.Case.WhenCondition.Condition -> {
                val leftField = when (val l = cond.left) {
                    is FieldRefQuery -> DSL.field(DSL.name(l.tableAlias, l.column))
                    is Any -> DSL.`val`(l)
                    else -> throw IllegalArgumentException("Loại bên trái không hỗ trợ")
                }

                val rightValue: Any = when (val r = cond.right) {
                    is FieldRefQuery -> DSL.field(DSL.name(r.tableAlias, r.column))
                    is Any -> DSL.`val`(r)
                    else -> throw IllegalArgumentException("Loại bên phải không hỗ trợ")
                }

                when (cond.operator!!.uppercase()) {
                    "=" -> buildEnumCastCondition(leftField, cond.left, cond.right, rightValue, null)
                    ">" -> leftField.gt(rightValue)
                    "<" -> leftField.lt(rightValue)
                    ">=" -> leftField.ge(rightValue)
                    "<=" -> leftField.le(rightValue)
                    "<>", "!=" -> leftField.ne(rightValue)
                    "LIKE" -> leftField.like(rightValue.toString())
                    else -> throw IllegalArgumentException("Toán tử không hỗ trợ ${cond.operator}")
                }
            }

            is SelectFieldSpec.Case.WhenCondition.LogicalCondition -> {
                val subConditions = cond.conditions!!.map { buildWhenCondition(it) }
                when (cond.operator!!.uppercase()) {
                    "AND" -> DSL.and(subConditions)
                    "OR" -> DSL.or(subConditions)
                    else -> throw IllegalArgumentException("Toán tử logic không hỗ trợ ${cond.operator}")
                }
            }
        }
    }

    fun buildCase(caseSpec: SelectFieldSpec.Case): Field<Any> {
        var caseCondition: CaseConditionStep<Any>? = null

        caseSpec.whenClauses.forEach { wClause ->
            val condition = buildWhenCondition(wClause.condition)

            val thenVal: Any = when (val t = wClause.then) {
                is SelectFieldSpec.Case -> buildCase(t)
                is FieldRefQuery -> DSL.field(DSL.name(t.tableAlias, t.column))
                else -> t
            }
            caseCondition = caseCondition?.`when`(condition, thenVal)
                ?: DSL.`when`(condition, thenVal)
        }

        val otherwiseVal = caseSpec.otherwise
        return caseCondition!!.otherwise(otherwiseVal)
    }

//    fun extractTableAliasesFromCase(caseSpec: SelectFieldSpec.Case): Set<String> {
//        val aliases = mutableSetOf<String>()
//        caseSpec.whenClauses.forEach { clause ->
//            // left có thể là whenClauses
//            (clause.left as? FieldRefQuery)?.tableAlias?.let { aliases.add(it) }
//
//            // right có thể là whenClauses hoặc literal
//            (clause.right as? FieldRefQuery)?.tableAlias?.let { aliases.add(it) }
//
//            // then cũng có thể là whenClauses
//            (clause.then as? FieldRefQuery)?.tableAlias?.let { aliases.add(it) }
//        }
//
//        // otherwise cũng có thể là whenClauses
//        (caseSpec.otherwise as? FieldRefQuery)?.tableAlias?.let { aliases.add(it) }
//
//        return aliases
//    }

    fun extractTableAliasesFromCase(caseSpec: SelectFieldSpec.Case): Set<String> {
        val aliases = mutableSetOf<String>()

        // duyệt toàn bộ whenClauses
        caseSpec.whenClauses.forEach { clause ->
            aliases.addAll(extractFromAny(clause.condition))
            aliases.addAll(extractFromAny(clause.then))
        }

        // duyệt otherwise
        aliases.addAll(extractFromAny(caseSpec.otherwise))

        return aliases
    }

    // đệ quy để bóc ra tableAlias từ Any
    private fun extractFromAny(value: Any?): Set<String> {
        val result = mutableSetOf<String>()
        when (value) {
            is FieldRefQuery -> result.add(value.tableAlias)

            is SelectFieldSpec.Case.WhenCondition.Condition -> {
                result.addAll(extractFromAny(value.left))
                result.addAll(extractFromAny(value.right))
            }

            is SelectFieldSpec.Case.WhenCondition.LogicalCondition -> {
                value.conditions!!.forEach { cond ->
                    result.addAll(extractFromAny(cond))
                }
            }

            // nếu sau này THEN cũng có thể là Case => xử lý luôn
            is SelectFieldSpec.Case -> {
                result.addAll(extractTableAliasesFromCase(value))
            }
        }
        return result
    }


    // duy trì thứ tự khi join bảng
    fun resolveJoinTablesTopological(
        selectedAliases: Set<String>,
        tableMap: Map<String, JoinTableQuery>
    ): List<JoinTableQuery> {
        val result = mutableListOf<JoinTableQuery>()
        val visited = mutableSetOf<String>()

        fun visit(alias: String) {
            if (!visited.add(alias)) return
            val table = tableMap[alias] ?: return

            // duyệt dependencies trước
            table.onConditions.forEach { cond ->
                cond.left.tableAlias.let { depAlias ->
                    if (!visited.contains(depAlias)) visit(depAlias)
                }
                when (val r = cond.right) {
                    is FieldRefQuery -> {
                        val depAlias = r.tableAlias
                        if (!visited.contains(depAlias)) visit(depAlias)
                    }
                }
            }

            result.add(table)
        }

        selectedAliases.forEach { visit(it) }
        return result
    }

    fun resolveJoinTablesTopological(
        tableMap: Map<String, JoinTableQuery>
    ): List<JoinTableQuery> {
        val result = mutableListOf<JoinTableQuery>()
        val visited = mutableSetOf<String>()

        fun visit(alias: String) {
            if (!visited.add(alias)) return

            val table = tableMap[alias] ?: return

            table.onConditions.forEach { cond ->
                val leftAlias = cond.left.tableAlias
                if (!visited.contains(leftAlias)) {
                    visit(leftAlias)
                }

                when (val r = cond.right) {
                    is FieldRefQuery -> {
                        val rightAlias = r.tableAlias
                        if (!visited.contains(rightAlias)) {
                            visit(rightAlias)
                        }
                    }
                }
            }

            result.add(table)
        }

        tableMap.keys.forEach { visit(it) }

        return result
    }

    fun buildQuery(dsl: DSLContext, dq: DynamicQuery):
            SelectLimitStep<Record> {
        val baseTable = toJooqTable(dq.base)
        val dimFields = dq.dim.selectFields
        val factFields = dq.fact.funcFields
        // Lấy danh sách alias của các bảng có field được chọn
        val selectedAliases = mutableSetOf<String>()
        dimFields.filter { it.isSelected == true }
            .mapNotNullTo(selectedAliases) {
                it.tableAlias
            }

        factFields.filter { it.isSelected == true }
            .mapNotNullTo(selectedAliases) {
                it.tableAlias
            }

        factFields.filter { it.isSelected == true }
            .forEach { field ->
                field.tableAlias?.let { selectedAliases.add(it) }

                field.case?.let { caseExpr ->
                    selectedAliases.addAll(extractTableAliasesFromCase(caseExpr))
                }
            }

        val dimTables = dq.dim.tables
        val factTables = dq.fact.tables

        // Chỉ giữ join có alias nằm trong selectedAliases
        val tableMap = (dimTables + factTables).associateBy(TableQuery::alias)
        // val joinTables = resolveJoinTablesTopological(dq.base.alias, selectedAliases, tableMap)

        val joinTables = resolveJoinTablesTopological(tableMap)


        val fromStep = joinTables(baseTable, joinTables)

        val dimSelectFields = buildDimSelectFields(dq.dim)
        val factSelectFields = buildFactSelectFields(dq.fact)

        val distinctOnFields = buildDistinctOnFields(dq.distinctOn)

        val baseQuery =
            if (distinctOnFields.isNotEmpty()) {
                val selectFields = toSelectArray(dimSelectFields, factSelectFields)
                dsl.select(*selectFields)
                    .distinctOn(distinctOnFields)
                    .from(fromStep)
            } else {
                dsl.select(dimSelectFields + factSelectFields)
                    .from(fromStep)
            }

        val factAliases = factSelectFields.map { it.name }.toSet()
        val whereConditions = dq.whereConditions?.values?.filter {
            "${it.tableAlias}.${it.column}" !in factAliases
        }//Non aggregate

        if (whereConditions != null && whereConditions.isNotEmpty()) {
            baseQuery.where(
                buildWhereConditions(
                    whereConditions
                )
            )
        }

        val groupBy = dq.groupBy?.filter {
            "${it.tableAlias}.${it.column}" !in factAliases
        }

        if (!groupBy.isNullOrEmpty()) {
            baseQuery.groupBy(
                buildGroupByFields(groupBy)
            )
        }

        val orderByFields = buildOrderByFields(dq.orderBy)
        val finalQuery: Select<Record>

        if (orderByFields.isNotEmpty()) {
            finalQuery = baseQuery.orderBy(orderByFields)
            return finalQuery
        }

        if (factSelectFields.isEmpty())
            return baseQuery

        baseQuery
            .groupBy(
                dimSelectFields.map
                { it as GroupField })

        val havingConditions = dq.havingConditions?.values?.filter {
            "${it.tableAlias}.${it.column}" in factAliases
        }//= aggregate
        if (havingConditions == null || havingConditions.isEmpty())
            return baseQuery
        return baseQuery.having(buildHavingConditions(havingConditions))
    }


    fun buildWhereConditions(conditions: List<ConditionQuery>): Condition {
        return conditions
            .map { cond ->
                val field: Field<Any> = DSL.field(DSL.name(cond.tableAlias, cond.column))

                val typedValue: Any? = when (cond.type?.lowercase()) {
                    "number" -> cond.value as Number?
                    //input 2025-10-26T17:00:00.000Z
                    "date" -> LocalDate.parse(cond.value as CharSequence) // yyyy-MM-dd
                    "datetime", "timestamp" -> LocalDateTime.parse(cond.value as String) // yyyy-MM-ddTHH:mm:ss
                    "boolean" -> cond.value as Boolean
                    else -> cond.value // mặc định string
                }

                when (cond.operator?.uppercase()) {
                    "=" -> buildEnumCastCondition(field, null, null,  typedValue, cond.castType)
                    "<>" -> field.ne(typedValue)
                    ">" -> field.gt(typedValue)
                    ">=" -> field.ge(typedValue)
                    "<" -> field.lt(typedValue)
                    "<=" -> field.le(typedValue)
                    "LIKE" -> field.like("%${typedValue}%")
                    "IN" -> field.`in`((cond.value as String).split(","))
                    else -> throw IllegalArgumentException("Toán tử không hỗ trợ: ${cond.operator}")
                }
            }
            .reduce { acc, c -> acc.and(c) }
    }

    fun buildHavingConditions(conditions: List<ConditionQuery>): Condition {
        return conditions
            .map { cond ->
                val field = DSL.field(DSL.name(cond.tableAlias, cond.column))
                val strVal = cond.value as? String

                val typedValue: Any? = when {
                    cond.value is Number -> cond.value
                    strVal != null && strVal.matches(Regex("^-?\\d+$")) -> strVal.toLong()
                    strVal != null && strVal.matches(Regex("^-?\\d+\\.\\d+$")) -> strVal.toDouble()
                    else -> cond.value
                }

                when (cond.operator?.uppercase()) {
                    "=" -> field.eq(typedValue)
                    "<>" -> field.ne(typedValue)
                    ">" -> field.gt(typedValue)
                    ">=" -> field.ge(typedValue)
                    "<" -> field.lt(typedValue)
                    "<=" -> field.le(typedValue)
                    "LIKE" -> field.like("%${typedValue}%")
                    "IN" -> field.`in`((cond.value as String).split(","))
                    else -> throw IllegalArgumentException("Toán tử không hỗ trợ: ${cond.operator}")
                }
            }
            .reduce { acc, c -> acc.and(c) }
    }

    /** buildEnumCastCondition
     * @param leftField Field<Any>
     * @param condition Any
     * @param enumValue Any
     * @param rightValue Any
     * @param castType String
     */
    private fun buildEnumCastCondition(
        leftField: Field<Any>,
        condition: Any?,
        enumValue: Any?,
        rightValue: Any?,
        castType: String?
    ): Condition {
        val fieldRef = condition as? FieldRefQuery
        val schema = fieldRef?.schema
        val enumType = fieldRef?.enumType?.lowercase()

        return when {
            castType != null && castType == "uuid" -> {
                val castedRight = DSL.field(
                    "{0}::uuid",
                    Any::class.java,
                    DSL.`val`(rightValue)
                )
                leftField.eq(castedRight)
            }

            !schema.isNullOrBlank() && !enumType.isNullOrBlank() && enumValue != null -> {
                val castedRight = DSL.field(
                    "{0}::{1}",
                    Any::class.java,
                    DSL.`val`(enumValue),
                    DSL.sql("$schema.$enumType")
                )
                leftField.eq(castedRight)
            }
            else -> leftField.eq(rightValue)
        }
    }

    fun buildGroupByFields(groupBys: List<GroupBy>?): List<Field<*>> {
        if (groupBys.isNullOrEmpty()) return emptyList()

        return groupBys
            .filter { !it.tableAlias.isNullOrBlank() && !it.column.isNullOrBlank() }
            .map {
                DSL.field(DSL.name(it.tableAlias, it.column))
            }
    }

    fun buildDistinctOnFields(distinctOns: List<DistinctOn>?): List<Field<*>> {
        if (distinctOns.isNullOrEmpty()) return emptyList()

        return distinctOns.map {
            DSL.field(DSL.name(it.tableAlias, it.column))
        }
    }


    fun toSelectArray(
        dimFields: List<SelectField<*>>,
        factFields: List<SelectField<*>>
    ): Array<SelectFieldOrAsterisk> =
        (dimFields + factFields)
            .map { it }
            .toTypedArray()


    private fun buildOrderByFields(list: List<OrderRef>?): List<SortField<*>> {
        if (list.isNullOrEmpty()) return emptyList()

        return list.map {
            val f = DSL.field("${it.tableAlias}.${it.column}")
            if (it.direction.equals("DESC", true)) f.desc() else f.asc()
        }
    }

}
