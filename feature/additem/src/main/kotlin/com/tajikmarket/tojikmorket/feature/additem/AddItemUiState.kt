package com.tajikmarket.tojikmorket.feature.additem

enum class AddItemFieldError {
    REQUIRED,
    INVALID_PHONE,
}

data class AddItemUiState(
    val photoUri: String? = null,
    val sellerName: String = "",
    val sellerPhone: String = "",
    val receiverName: String = "",
    val receiverPhone: String = "",
    val notes: String = "",
    val photoError: Boolean = false,
    val sellerNameError: AddItemFieldError? = null,
    val sellerPhoneError: AddItemFieldError? = null,
    val receiverNameError: AddItemFieldError? = null,
    val receiverPhoneError: AddItemFieldError? = null,
    val isSubmitting: Boolean = false,
    val submitErrorMessage: String? = null,
    val activeIdempotencyKey: String? = null,
    val addedTrackingCodeEvent: String? = null,
)
