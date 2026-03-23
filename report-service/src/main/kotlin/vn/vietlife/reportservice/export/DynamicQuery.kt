package vn.vietlife.reportservice.export

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import vn.vietlife.utils.DateRangeUtils.toDateRangeString


enum class JoinType {
    INNER, LEFT, RIGHT, SUB_QUERY
}

class Dim(
    val tables: List<JoinTableQuery>,
    val selectFields: List<DimSelectField>
)

class Fact(
    val tables: List<JoinTableQuery>,
    val funcFields: List<FactSelectField>
)

class DynamicQuery(
    val base: TableQuery,
    val distinctOn: List<DistinctOn>? = emptyList(),
    val dim: Dim,
    val fact: Fact,
    val whereConditions: MutableMap<String, ConditionQuery>? = mutableMapOf(),
    val groupBy: List<GroupBy>? = emptyList(),
    val havingConditions: MutableMap<String, ConditionQuery>? = mutableMapOf(),
    val page: Int = 0,
    val size: Int = 10,
    val orderBy: List<OrderRef>? = emptyList(),
)

open class TableQuery(
    val schema: String? = null,
    val table: String,
    val alias: String,
)

class JoinTableQuery(
    schema: String? = null,
    table: String,
    alias: String,
    val joinType: JoinType,
    val onConditions: List<JoinCondition> = listOf()
) : TableQuery(schema, table, alias)

class FieldDeserializer : JsonDeserializer<Any>() {
    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): Any {
        val node: JsonNode = p.codec.readTree(p)
        val mapper = p.codec as ObjectMapper
        return when {
            node.has("tableAlias") && node.has("column") ->
                p.codec.treeToValue(node, FieldRefQuery::class.java)

            else -> mapper.convertValue(node, Any::class.java)
        }
    }
}

class FieldRefQuery(
    var tableAlias: String,
    var column: String,
    var enumType: String? = null,
    var schema: String? = null
)

class JoinCondition(
    var left: FieldRefQuery,
    var operator: String,
    @JsonDeserialize(using = FieldDeserializer::class)
    var right: Any? = null,
    var castType: String? = null
)

open class SelectFieldSpec {
    var xslHeader: String? = null
    var isSelected: Boolean? = false
    var fieldAlias: String? = null
    var tableAlias: String? = null
    var column: String? = null
    var case: Case? = null
    var expression: String? = null
    var isDistinct: Boolean? = false

    class Case {

        class When(
            @JsonDeserialize(using = WhenConditionDeserializer::class)
            val condition: WhenCondition,
            @JsonDeserialize(using = FieldDeserializer::class)
            val then: Any
        )

        //        {
//            "condition": {
//            "type": "LOGICAL",
//            "operator": "AND",
//            "conditions": [
//            { "type": "CONDITION", "left": "status", "operator": "=", "right": "ACTIVE" },
//            { "type": "LOGICAL", "operator": "OR", "conditions": [
//                { "type": "CONDITION", "left": "role", "operator": "=", "right": "ADMIN" },
//                { "type": "CONDITION", "left": "role", "operator": "=", "right": "MANAGER" }
//                ]}
//            ]
//        }
        sealed interface WhenCondition {
            class Condition : WhenCondition {
                @JsonDeserialize(using = FieldDeserializer::class)
                var left: Any? = null
                var operator: String? = null

                @JsonDeserialize(using = FieldDeserializer::class)
                var right: Any? = null
            }

            class LogicalCondition : WhenCondition {
                var operator: String? = null // "AND" | "OR"

                @JsonDeserialize(contentUsing = WhenConditionDeserializer::class)
                val conditions: List<WhenCondition> = listOf()
            }

        }

        var whenClauses: List<When> = listOf()
        var otherwise: Any? = null
    }

    class WhenConditionDeserializer : JsonDeserializer<Case.WhenCondition>() {
        override fun deserialize(p: JsonParser, ctxt: DeserializationContext): Case.WhenCondition {
            val node = p.codec.readTree<JsonNode>(p)
            val mapper = p.codec as ObjectMapper

            return when {
                // Nếu có "conditions" -> chắc chắn là LogicalCondition
                node.has("conditions") ->
                    mapper.treeToValue(node, Case.WhenCondition.LogicalCondition::class.java)

                // Nếu có "left" và "right" -> Condition
                node.has("left") && node.has("right") ->
                    mapper.treeToValue(node, Case.WhenCondition.Condition::class.java)

                else ->
                    throw IllegalArgumentException("Cấu trúc WhenCondition không xác định: $node")
            }
        }
    }


}

class DimSelectField : SelectFieldSpec()

class FactSelectField : SelectFieldSpec() {
    var func: String? = null
}

class ConditionQuery {
    var tableAlias: String? = null
    var column: String? = null
    var operator: String? = null

    @JsonDeserialize(using = FieldDeserializer::class)
    var value: Any? = null
    var type: String? =
        null//   "number" -> 0.333   "date" ->  yyyy-MM-dd   "datetime", "timestamp" ->  yyyy-MM-ddTHH:mm:ss || "boolean" || null-> String
    var castType: String? = null

    fun normalizeDate() {
        if (type != "date") return

        val raw = (value as? String)
            ?.takeIf { it.isNotBlank() }
            ?.substringBefore(" ")
            ?: return

        val (from, to) = toDateRangeString(raw, raw)

        value = when (operator) {
            ">=", ">" -> from
            "<=", "<" -> to
            else -> from
        }
    }
}

class GroupBy {
    var tableAlias: String? = null
    var column: String? = null
}

class DistinctOn {
    var tableAlias: String? = null
    var column: String? = null
}

data class OrderRef(
    var tableAlias: String,
    var column: String,
    var direction: String
)