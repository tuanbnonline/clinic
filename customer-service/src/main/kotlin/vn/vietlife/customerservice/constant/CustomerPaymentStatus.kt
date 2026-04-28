package vn.vietlife.customerservice.constant

import vn.vietlife.utils.mapper.HasLabel

enum class CustomerPaymentStatus : HasLabel {

    // Chưa thanh toán
    UNPAID {
        override fun label() = "Chưa thanh toán"
    },

    // Đã thanh toán
    PAID {
        override fun label() = "Đã thanh toán"
    },

    // Thanh toán 1 phần
    PARTIALLY_PAID {
        override fun label() = "Thanh toán 1 phần"
    }
}