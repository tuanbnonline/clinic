package vn.vld.business

import org.springframework.stereotype.Service

@Service
class JooqService {
    fun toJooqTable(): `fun`?

    init {
        return DSL.table(DSL.name(tq.schema, tq.table)).`as`
        (tq.alias)
    }

    fun joinTables(): `fun`?

    init {
        val current: Unit /* TODO: class org.jetbrains.kotlin.nj2k.types.JKJavaNullPrimitiveType */? = base
        joins.forEach
        run {
            { jq -> `val` }
            table = toJooqTable(jq)
            val condition: `val`? = jq.onConditions
                .map
            run {
                { cond -> `val` }
                left = DSL.field(DSL.name(cond.left))
                !!
                TODO(
                    """
            |Cannot convert element
            |With text:
            |tableAlias, cond.left
            """.trimMargin()
                )
                !!
                column
                val right: `val`? = `when`(`val`, TODO("Cannot convert element"), cond.right.also { r = it })
                run {
                    val FieldRefQuery: `is`?
                    DSL.field(DSL.name(r.tableAlias, r.column))
                    DSL.`val`
                    (r)
                }
                `when`(cond.operator)
                run {
                    "="
                    left.eq(right)
                    ">"
                    left.gt(right)
                    "<"
                    left.lt(right)
                    "!="
                    left.ne(right)
                    left.eq(right)
                }
            }
            reduce
            run {
                TODO(
                    """
            |Cannot convert element
            |With text:
            |acc, c -> acc.and(c)
            """.trimMargin()
                )
            }

            current = `when`(jq.joinType)
            run {
                JoinType.LEFT
                current.leftJoin(table).on(condition)
                JoinType.RIGHT
                current.rightJoin(table).on(condition)
                current.join(table).on(condition)
            }
        }
        return current
    }
}
