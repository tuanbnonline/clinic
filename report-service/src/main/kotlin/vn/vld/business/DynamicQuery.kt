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
    var whereConditions: Map<String, ConditionQuery>? = mapOf()
    var havingConditions: Map<String, ConditionQuery>? = mapOf()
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
    var name: String? = null
    var isSelected: Boolean? = false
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
    var type: String? = null
}