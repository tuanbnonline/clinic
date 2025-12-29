package vn.vietlife.saga

class SagaOrchestrator<C>(
    private val steps: List<SagaStep<C>>,
) {
    fun execute(context: C) {
        val completedSteps = mutableListOf<SagaStep<C>>()
        try {
            for (step in steps) {
                step.action(context)
                completedSteps.add(step)
            }
        } catch (ex: Exception) {
            rollback(completedSteps, context)
        }
    }

    private fun rollback(completedSteps: List<SagaStep<C>>, context: C) {
        completedSteps.reversed().forEach { step ->
            try {
                step.compensate(context)
            } catch (ce: Exception) {
                println("⚠️ Compensation failed for step ${step.name}: ${ce.message}")
            }
        }
    }
}

class SagaOrchestratorBuilder<C>(
) {
    private val steps = mutableListOf<SagaStep<C>>()

    fun step(step: SagaStep<C>): SagaOrchestratorBuilder<C> {
        steps.add(step)
        return this
    }

    fun step(
        name: String,
        action: (C) -> Unit,
        compensate: (C) -> Unit = {},
    ): SagaOrchestratorBuilder<C> {
        steps.add(FunctionalSagaStep(name, action, compensate))
        return this
    }

    fun step(
        functional: FunctionalSagaStep<C>,
    ): SagaOrchestratorBuilder<C> {
        steps.add(functional)
        return this
    }

    fun build(): SagaOrchestrator<C> = SagaOrchestrator(steps)
}