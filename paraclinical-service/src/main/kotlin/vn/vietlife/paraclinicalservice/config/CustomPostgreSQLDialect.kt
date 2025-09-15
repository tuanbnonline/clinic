package vn.vietlife.paraclinicalservice.config

import org.hibernate.boot.model.FunctionContributions
import org.hibernate.dialect.PostgreSQLDialect
import org.hibernate.query.sqm.function.SqmFunctionRegistry
import org.hibernate.type.StandardBasicTypes
import org.hibernate.type.spi.TypeConfiguration

class CustomPostgreSQLDialect : PostgreSQLDialect() {
    override fun initializeFunctionRegistry(functionContributions: FunctionContributions) {
        super.initializeFunctionRegistry(functionContributions)
        val functionRegistry: SqmFunctionRegistry = functionContributions.functionRegistry
        val typeConfiguration: TypeConfiguration = functionContributions.typeConfiguration

        functionRegistry.registerPattern(
            "unaccent",
            "lower(public.unaccent(coalesce(?1::text, '')))",
            typeConfiguration.basicTypeRegistry.resolve(StandardBasicTypes.STRING)
        )
    }
}
