package vn.vietlife.saga

interface SagaStep<C> {
    val name: String
    suspend fun action(context: C)
    suspend fun compensate(context: C)
}
