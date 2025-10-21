package vn.vietlife.saga

class SagaOrchestrator<C>(
    private val steps: List<SagaStep<C>>,
) {
    suspend fun execute(context: C) {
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

    private suspend fun rollback(completedSteps: List<SagaStep<C>>, context: C) {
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

    fun build(): SagaOrchestrator<C> = SagaOrchestrator(steps)
}