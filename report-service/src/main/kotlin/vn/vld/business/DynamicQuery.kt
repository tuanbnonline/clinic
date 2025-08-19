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
    var whereConditions: MutableMap<String, ConditionQuery>? = mutableMapOf()
    var havingConditions: MutableMap<String, ConditionQuery>? = mutableMapOf()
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

open class SelectField {
    var xslHeader: String? = null
    var isSelected: Boolean? = false
    var code: String? = null
    var tableAlias: String? = null
    var column: String? = null
}

class DimSelectField : SelectField() {
}

class FactSelectField : SelectField() {
    var func: String? = null
}

class ConditionQuery {
    var tableAlias: String? = null
    var column: String? = null
    var operator: String? = null
    var value: Any? = null
    var type: String? =
        null//   "number" -> 0.333   "date" ->  yyyy-MM-dd   "datetime", "timestamp" ->  yyyy-MM-ddTHH:mm:ss || "boolean" || null-> String
}