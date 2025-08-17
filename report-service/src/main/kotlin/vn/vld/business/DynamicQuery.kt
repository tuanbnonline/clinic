package vn.vld.business


enum class JoinType {
    INNER, LEFT, RIGHT
}

class Dim {
    var tables: List<TableQuery> = listOf()
    var selectFields: List<DimSelectField> = listOf()
}

class Fact {
    var tables: List<TableQuery> = listOf()
    var funcFields: List<FactSelectField> = listOf()
}

class DynamicQuery {
    var base: TableQuery? = null
    var dim: Dim? = null
    var fact: Fact? = null
}

class TableQuery {
    var schema: String? = null
    var table: String? = null
    var alias: String? = null
    var joinType: JoinType? = null
    var onConditions: List<JoinCondition> = listOf()
}

class FieldRefQuery {
    var tableAlias: String? = null
    var column: String? = null
}

class JoinCondition {
    var left: FieldRefQuery? = null
    var operator: String? = null
    var right: Any? = null
}

class DimSelectField {
    var isSelected: Boolean? = false
    var alias: String? = null
    var field: String? = null
}

class FactSelectField {
    var isSelected: Boolean? = false
    var func: String? = null
    var alias: String? = null
    var field: String? = null
}
//        val d = DynamicQuery().apply {
//            baseTable = TableQuery().apply {
//                schema = "hms"
//                table = "his_patient"
//                alias = "hp"
//            }
//
//            joinTables = listOf(
//                TableQuery().apply {
//                    schema = "system"
//                    table = "sys_category"
//                    alias = "scge"
//                    joinType = JoinType.LEFT
//                    onConditions = listOf(
//                        JoinConditionQuery().apply {
//                            left = FieldRefQuery().apply {
//                                tableAlias = "hp"
//                                column = "gender"
//                            }
//                            operator = "="
//                            right = FieldRefQuery().apply {
//                                tableAlias = "scge"
//                                column = "id"
//                            }
//
//                        },
//                        JoinConditionQuery().apply {
//                            left = FieldRefQuery().apply {
//                                tableAlias = "scge"
//                                column = "is_deleted"
//                            }
//                            operator = "="
//                            right = false
//
//                        }
//                    )
//                }
//            )
//
//            selectColumns = listOf(
//                SelectFieldQuery().apply {
//                    tableAlias = "scge"
//                    column = "name"
//                }
//            )
//        }


//    fun findAllFields(dq: DynamicQuery) {
//        val base = dq.baseTable?.let {
//            DSL.table(DSL.name(it.schema, it.table)).`as`(it.alias)
//        }
//        val selectFields = dq.selectColumns.map {
//            DSL.field(DSL.name(it.tableAlias, it.column))
//        }
//        var query: SelectJoinStep<Record?> = dslContext.select(selectFields)
//            .from(base)
//
//        dq.joinTables.forEach { jt ->
//            val joinTable = DSL.table(DSL.name(jt.schema, jt.table)).`as`(jt.alias)
//
//            // Convert JoinType
//            val step = when (jt.joinType!!) {
//                JoinType.LEFT -> query.leftJoin(joinTable)
//                JoinType.RIGHT -> query.rightJoin(joinTable)
//                JoinType.INNER -> query.join(joinTable)
//            }
//
//            // Build ON conditions
//            val onConditions = jt.onConditions
//                .map { cond ->
//                    val leftField = DSL.field(DSL.name(cond.left?.tableAlias, cond.left?.column))
//                    var rightField: Any? = null
//                    val right = cond.right
//                    rightField = if (right is FieldRefQuery) {
//                        DSL.field(DSL.name(right.tableAlias, right.column))
//                    } else
//                        right
//
//
//                    when (cond.operator) {
//                        "=" -> leftField.eq(rightField)
//                        "!=" -> leftField.ne(rightField)
//                        ">" -> leftField.gt(rightField)
//                        "<" -> leftField.lt(rightField)
//                        ">=" -> leftField.ge(rightField)
//                        "<=" -> leftField.le(rightField)
//                        else -> throw IllegalArgumentException("Unsupported operator: ${cond.operator}")
//                    }
//                }
//                .reduce { acc, c -> acc.and(c) }
//
//            // Apply join with conditions
//            query = step.on(onConditions)
//        }
//        query.select
//        val a = query.fetch()
//    }