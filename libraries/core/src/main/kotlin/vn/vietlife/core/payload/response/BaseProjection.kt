package vn.vietlife.core.payload.response

import java.util.*

interface BaseProjection {
    val id: UUID?
    val code: String?
    val name: String?
}