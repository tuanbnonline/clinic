package vn.vietlife.adminservice.business.category.entity

import kotlin.reflect.KClass

interface ICategory {
    var id: Long?

}

enum class CategoryType(val categoryClass: KClass<out ICategory>) {
    SERVICE_GROUP(ServiceGroup::class),
    SERVICE(Service::class),
    SERVICE_PRICE(ServicePrice::class),
    GROUP_CATEGORY(GroupCategory::class),
    CATEGORY(Category::class),
}