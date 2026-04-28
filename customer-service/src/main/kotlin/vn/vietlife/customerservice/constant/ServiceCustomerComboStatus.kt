package vn.vietlife.customerservice.constant

import vn.vietlife.utils.mapper.HasLabel

enum class ServiceCustomerComboStatus : HasLabel {

    NEW {
        override fun label() = "Chưa sử dụng"
    },

    USED {
        override fun label() = "Đã sử dụng"
    },

    CANCELED {
        override fun label() = "Đã hủy"
    }
}