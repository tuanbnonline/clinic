package vn.vietlife.utils.autoconfigure.condition

import org.springframework.context.annotation.Condition
import org.springframework.context.annotation.ConditionContext
import org.springframework.context.annotation.Conditional
import org.springframework.core.env.ConfigurableEnvironment
import org.springframework.core.type.AnnotatedTypeMetadata

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@Conditional(ExistsPropertyCondition::class)
annotation class ConditionalExistsProperty(
    val prefix: String = "",
    val name: String
)

class ExistsPropertyCondition : Condition {
    override fun matches(context: ConditionContext, metadata: AnnotatedTypeMetadata): Boolean {
        val env = context.environment as? ConfigurableEnvironment ?: return false
        val attributes = metadata.getAnnotationAttributes(ConditionalExistsProperty::class.java.name)
        val prefix = attributes?.get("prefix") as String
        val name = attributes["name"] as String
        val key = if (prefix.isNotEmpty()) "$prefix.$name" else name
        return env.containsProperty(key)
    }
}
