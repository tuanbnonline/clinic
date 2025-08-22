package vn.vietlife.business

import org.jooq.*
import org.jooq.impl.DSL
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.collections.get

@Service
class JooqService {
    fun toJooqTable(tq: TableQuery): Table<Record> {
        return DSL.table(DSL.name(tq.schema, tq.table)).`as`(tq.alias)
    }


    fun joinTables(
        base: Table<Record>,
        joins: List<TableQuery>
    ): Table<Record> {
        var current = base


        joins.forEach { jq ->
            val table = toJooqTable(jq)
            val condition = jq.onConditions
                .map { cond ->
                    val left = DSL.field(DSL.name(cond.left!!.tableAlias, cond.left!!.column))
                    val right = when (val r = cond.right) {
                        is Map<*, *> -> DSL.field(DSL.name(r["tableAlias"] as String, r["column"] as String))
                        else -> DSL.`val`(r)
                    }
                    when (cond.operator) {
                        "=" -> left.eq(right)
                        ">" -> left.gt(right)
                        "<" -> left.lt(right)
                        "!=" -> left.ne(right)
                        else -> left.eq(right)
                    }
                }
                .reduce { acc, c -> acc.and(c) }

            current = when (jq.joinType) {
                JoinType.LEFT -> current.leftJoin(table).on(condition)
                JoinType.RIGHT -> current.rightJoin(table).on(condition)
                else -> current.join(table).on(condition)
            }
        }

        return current
    }

    fun buildDimSelectFields(dim: Dim?): List<SelectField<*>> {
        if (dim == null) return emptyList()
        return dim.selectFields
            .filter { it.isSelected == true }
            .map {
                DSL.field(DSL.name(it.tableAlias, it.column))
                    .`as`("${it.tableAlias}.${it.column}")
            }
    }

    fun buildFactSelectFields(fact: Fact?): List<SelectField<*>> {
        if (fact == null) return emptyList()
        return fact.funcFields
            .filter { it.isSelected == true }
            .map {
                val isNumericAgg = it.func?.uppercase() in listOf("SUM", "AVG")
                val baseType = if (isNumericAgg) BigDecimal::class.java else Any::class.java
                val rawField = if (it.case == null)
                    DSL.field(DSL.name(it.tableAlias, it.column), baseType)
                else
                    buildCase(it.case!!)

                val agg = when (it.func?.uppercase()) {
                    "SUM" -> DSL.sum(rawField as Field<out Number>)
                    "COUNT" -> DSL.count(rawField)
                    "MAX" -> DSL.max(rawField)
                    "MIN" -> DSL.min(rawField)
                    "AVG" -> DSL.avg(rawField as Field<out Number>)
                    else -> rawField
                }

                agg.`as`("${it.tableAlias}.${it.column}")
            }
    }

    fun buildCase(caseSpec: SelectFieldSpec.Case): Field<Any> {
        var caseCondition: CaseConditionStep<Any>? = null

        caseSpec.when_?.forEach { w ->
            val leftField = when (val l = w.left) {
                is Map<*, *> -> DSL.field(DSL.name(l["tableAlias"] as String, l["column"] as String))
                else -> DSL.`val`(l)
            }
            val rightField = when (val l = w.right) {
                is Map<*, *> -> DSL.field(DSL.name(l["tableAlias"] as String, l["column"] as String))
                else -> DSL.`val`(l)
            }
            val rightVal = w.right
            val condition = when (w.operator) {
                "=" -> leftField.eq(rightField)
                "!=" -> leftField.ne(rightField)
                ">" -> leftField.gt(rightField)
                "<" -> leftField.lt(rightField)
                ">=" -> leftField.ge(rightField)
                "<=" -> leftField.le(rightField)
                else -> throw IllegalArgumentException("Unsupported operator ${w.operator}")
            }

            val thenVal = w.then
            caseCondition = caseCondition?.`when`(condition, thenVal) ?: DSL.`when`(condition, thenVal)
        }

        val otherwiseVal = caseSpec.otherwise
        return caseCondition!!.otherwise(otherwiseVal)
    }


    fun buildQuery(dsl: DSLContext, dq: DynamicQuery):
            SelectLimitStep<Record> {
        val baseTable = dq.base?.let { toJooqTable(it) }
            ?: throw IllegalArgumentException("Base table required")

        val dimFields = dq.dim?.selectFields ?: emptyList()
        val factFields = dq.fact?.funcFields ?: emptyList()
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

        val dimTables = dq.dim?.tables ?: emptyList()
        val factTables = dq.fact?.tables ?: emptyList()
        // Chỉ giữ join có alias nằm trong selectedAliases
        val joinTables = (dimTables + factTables).filter { it.alias in selectedAliases }

        val fromStep = joinTables(baseTable, joinTables)

        val dimSelectFields = buildDimSelectFields(dq.dim)
        val factSelectFields = buildFactSelectFields(dq.fact)


        val baseQuery = dsl.select(dimSelectFields + factSelectFields)
            .from(fromStep)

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


        if (factSelectFields.isEmpty())
            return baseQuery

        baseQuery
            .groupBy(dimSelectFields.map { it as GroupField })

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
                    "date" -> LocalDate.parse(cond.value as CharSequence) // yyyy-MM-dd
                    "datetime", "timestamp" -> LocalDateTime.parse(cond.value as String) // yyyy-MM-ddTHH:mm:ss
                    "boolean" -> cond.value as Boolean
                    else -> cond.value // mặc định string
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
                    else -> throw IllegalArgumentException("Unsupported operator: ${cond.operator}")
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
                    else -> throw IllegalArgumentException("Unsupported operator: ${cond.operator}")
                }
            }
            .reduce { acc, c -> acc.and(c) }
    }
}
