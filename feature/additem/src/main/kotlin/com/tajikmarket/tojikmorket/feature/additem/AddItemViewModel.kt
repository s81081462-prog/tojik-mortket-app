package com.tajikmarket.tojikmorket.feature.additem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajikmarket.tojikmorket.core.common.idempotency.IdempotencyKeyGenerator
import com.tajikmarket.tojikmorket.core.common.validation.TajikistanPhoneValidator
import com.tajikmarket.tojikmorket.core.data.repository.ParcelRepository
import com.tajikmarket.tojikmorket.core.media.ImageCompressor
import com.tajikmarket.tojikmorket.core.model.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

private const val STOP_TIMEOUT_MS = 5_000L
private const val MAX_TITLE_LENGTH = 200

@Suppress("TooManyFunctions")
@HiltViewModel
class AddItemViewModel
    @Inject
    constructor(
        private val parcelRepository: ParcelRepository,
        private val imageCompressor: ImageCompressor,
        private val idempotencyKeyGenerator: IdempotencyKeyGenerator,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(AddItemUiState())

        val uiState: StateFlow<AddItemUiState> =
            _uiState.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = AddItemUiState(),
            )

        fun createCameraTempFile(): File = imageCompressor.createCameraTempFile()

        fun onPhotoSelected(uriString: String?) {
            _uiState.update {
                it.copy(
                    photoUri = uriString,
                    photoError = false,
                    submitErrorMessage = null,
                    activeIdempotencyKey = null,
                )
            }
        }

        fun onTitleChanged(value: String) {
            _uiState.update {
                it.copy(
                    title = value.take(MAX_TITLE_LENGTH),
                    submitErrorMessage = null,
                    activeIdempotencyKey = null,
                )
            }
        }

        fun onSenderNameChanged(value: String) {
            _uiState.update {
                it.copy(
                    senderName = value,
                    senderNameError = null,
                    submitErrorMessage = null,
                    activeIdempotencyKey = null,
                )
            }
        }

        fun onSenderPhoneChanged(value: String) {
            _uiState.update {
                it.copy(
                    senderPhone = value,
                    senderPhoneError = null,
                    submitErrorMessage = null,
                    activeIdempotencyKey = null,
                )
            }
        }

        fun onReceiverNameChanged(value: String) {
            _uiState.update {
                it.copy(
                    receiverName = value,
                    receiverNameError = null,
                    submitErrorMessage = null,
                    activeIdempotencyKey = null,
                )
            }
        }

        fun onReceiverPhoneChanged(value: String) {
            _uiState.update {
                it.copy(
                    receiverPhone = value,
                    receiverPhoneError = null,
                    submitErrorMessage = null,
                    activeIdempotencyKey = null,
                )
            }
        }

        fun onNotesChanged(value: String) {
            _uiState.update {
                it.copy(
                    notes = value,
                    submitErrorMessage = null,
                    activeIdempotencyKey = null,
                )
            }
        }

        fun onSubmit() {
            val current = _uiState.value
            if (current.isSubmitting) {
                return
            }
            val validated = validate(current)
            if (validated == null) {
                return
            }
            val idempotencyKey = current.activeIdempotencyKey ?: idempotencyKeyGenerator.generate()
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    submitErrorMessage = null,
                    activeIdempotencyKey = idempotencyKey,
                )
            }
            submitValidatedParcel(validated, idempotencyKey)
        }

        fun onItemAddedConsumed() {
            _uiState.update { it.copy(addedTrackingCodeEvent = null) }
        }

        fun onShowPermissionError(message: String) {
            _uiState.update { it.copy(submitErrorMessage = message) }
        }

        private fun validate(state: AddItemUiState): ValidatedParcelInput? {
            val photoMissing = state.photoUri.isNullOrBlank()
            val senderNameErr = if (state.senderName.isBlank()) AddItemFieldError.REQUIRED else null
            val receiverNameErr = if (state.receiverName.isBlank()) AddItemFieldError.REQUIRED else null
            val senderPhoneNorm = TajikistanPhoneValidator.normalizeE164(state.senderPhone)
            val receiverPhoneNorm = TajikistanPhoneValidator.normalizeE164(state.receiverPhone)
            val senderPhoneErr = validatePhone(state.senderPhone, senderPhoneNorm)
            val receiverPhoneErr = validatePhone(state.receiverPhone, receiverPhoneNorm)

            val hasErrors =
                photoMissing ||
                    senderNameErr != null ||
                    receiverNameErr != null ||
                    senderPhoneErr != null ||
                    receiverPhoneErr != null

            return if (hasErrors) {
                _uiState.update {
                    it.copy(
                        photoError = photoMissing,
                        senderNameError = senderNameErr,
                        senderPhoneError = senderPhoneErr,
                        receiverNameError = receiverNameErr,
                        receiverPhoneError = receiverPhoneErr,
                    )
                }
                null
            } else {
                ValidatedParcelInput(
                    photoUri = state.photoUri.orEmpty(),
                    title = state.title.trim().ifBlank { null },
                    senderName = state.senderName.trim(),
                    senderPhone = senderPhoneNorm.orEmpty(),
                    receiverName = state.receiverName.trim(),
                    receiverPhone = receiverPhoneNorm.orEmpty(),
                    notes = state.notes.trim().ifBlank { null },
                )
            }
        }

        private fun validatePhone(
            raw: String,
            normalized: String?,
        ): AddItemFieldError? =
            when {
                raw.isBlank() -> AddItemFieldError.REQUIRED
                normalized == null -> AddItemFieldError.INVALID_PHONE
                else -> null
            }

        private fun submitValidatedParcel(
            input: ValidatedParcelInput,
            idempotencyKey: String,
        ) {
            viewModelScope.launch {
                val compressedResult = imageCompressor.compressToTempJpeg(input.photoUri)
                val tempFile = compressedResult.getOrNull()
                if (tempFile == null) {
                    val errorMsg = compressedResult.exceptionOrNull()?.message ?: "Failed to process image."
                    _uiState.update { it.copy(isSubmitting = false, submitErrorMessage = errorMsg) }
                    return@launch
                }
                try {
                    val result =
                        parcelRepository.createParcel(
                            idempotencyKey = idempotencyKey,
                            title = input.title,
                            senderName = input.senderName,
                            senderPhone = input.senderPhone,
                            receiverName = input.receiverName,
                            receiverPhone = input.receiverPhone,
                            notes = input.notes,
                            imageFile = tempFile,
                        )
                    when (result) {
                        is AppResult.Success -> {
                            _uiState.update {
                                it.copy(
                                    isSubmitting = false,
                                    activeIdempotencyKey = null,
                                    addedTrackingCodeEvent = result.data.trackingCode,
                                )
                            }
                        }

                        is AppResult.Error -> {
                            _uiState.update {
                                it.copy(
                                    isSubmitting = false,
                                    submitErrorMessage = result.error.message,
                                )
                            }
                        }
                    }
                } finally {
                    imageCompressor.cleanupTempFile(tempFile)
                }
            }
        }

        private data class ValidatedParcelInput(
            val photoUri: String,
            val title: String?,
            val senderName: String,
            val senderPhone: String,
            val receiverName: String,
            val receiverPhone: String,
            val notes: String?,
        )
    }
