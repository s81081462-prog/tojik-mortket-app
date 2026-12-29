package com.tajikmarket.tojikmorket.feature.additem

enum class AddItemFieldError {
    REQUIRED,
    INVALID_PHONE,
}

data class AddItemUiState(
    val photoUri: String? = null,
    val title: String = "",
    val senderName: String = "",
    val senderPhone: String = "",
    val receiverName: String = "",
    val receiverPhone: String = "",
    val notes: String = "",
    val photoError: Boolean = false,
    val senderNameError: AddItemFieldError? = null,
    val senderPhoneError: AddItemFieldError? = null,
    val receiverNameError: AddItemFieldError? = null,
    val receiverPhoneError: AddItemFieldError? = null,
    val isSubmitting: Boolean = false,
    val submitErrorMessage: String? = null,
    val activeIdempotencyKey: String? = null,
    val addedTrackingCodeEvent: String? = null,
)
