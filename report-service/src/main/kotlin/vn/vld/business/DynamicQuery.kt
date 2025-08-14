package vn.vld.business

enum class JoinType {
    INNER, LEFT, RIGHT
}

class DynamicQuery {
    var baseTable: TableQuery? = null
    var joinTables: List<TableQuery> = listOf()
    var selectColumns: List<SelectFieldQuery> = listOf()
}

class TableQuery {
    var schema: String? = null
    var table: String? = null
    var alias: String? = null
    var joinType: JoinType? = null
    var onConditions: List<JoinConditionQuery> = listOf()
}

class FieldRefQuery {
    var tableAlias: String? = null
    var column: String? = null
}

class JoinConditionQuery {
    var left: FieldRefQuery? = null
    var operator: String? = null
    var right: Any? = null
}

class SelectFieldQuery {
    var field: String? = null
    var tableAlias: String? = null
    var column: String? = null
}
