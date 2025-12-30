package vn.vietlife.saga

interface SagaStep<C> {
    val name: String
    fun action(context: C)
    fun compensate(context: C)
}

class FunctionalSagaStep<C>(
    override val name: String,
    val actionFn: (C) -> Unit,
    val compensateFn: (C) -> Unit,
) : SagaStep<C> {

    override fun action(context: C) = actionFn(context)
    override fun compensate(context: C) = compensateFn(context)
}
