package com.tajikmarket.tojikmorket.feature.additem

import app.cash.turbine.test
import com.tajikmarket.tojikmorket.core.model.AppError
import com.tajikmarket.tojikmorket.core.testing.FakeIdempotencyKeyGenerator
import com.tajikmarket.tojikmorket.core.testing.FakeImageCompressor
import com.tajikmarket.tojikmorket.core.testing.FakeParcelRepository
import com.tajikmarket.tojikmorket.core.testing.TestDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AddItemViewModelTest {
    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    @Test
    fun missingPhotoAndInvalidFieldsShowInlineErrorsWithoutSubmitting() =
        runTest {
            val parcelRepo = FakeParcelRepository()
            val viewModel = AddItemViewModel(parcelRepo, FakeImageCompressor(), FakeIdempotencyKeyGenerator())

            viewModel.uiState.test {
                expectMostRecentItem()
                viewModel.onSenderPhoneChanged("123")
                viewModel.onSubmit()
                val state = expectMostRecentItem()

                assertTrue(state.photoError)
                assertEquals(AddItemFieldError.REQUIRED, state.senderNameError)
                assertEquals(AddItemFieldError.INVALID_PHONE, state.senderPhoneError)
                assertEquals(AddItemFieldError.REQUIRED, state.receiverNameError)
                assertEquals(AddItemFieldError.REQUIRED, state.receiverPhoneError)
                assertTrue(parcelRepo.recordedIdempotencyKeys.isEmpty())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun validSubmissionCompressesUploadsCleansUpAndEmitsTrackingCode() =
        runTest {
            val parcelRepo = FakeParcelRepository().apply { nextCreatedTrackingCode = "PK-55551111" }
            val compressor = FakeImageCompressor()
            val viewModel = AddItemViewModel(parcelRepo, compressor, FakeIdempotencyKeyGenerator())

            viewModel.uiState.test {
                expectMostRecentItem()
                fillValidForm(viewModel)
                viewModel.onSubmit()

                val state = expectMostRecentItem()
                assertEquals("PK-55551111", state.addedTrackingCodeEvent)
                assertFalse(state.isSubmitting)
                assertEquals(1, compressor.cleanedFiles.size)
                assertEquals(listOf("key-1"), parcelRepo.recordedIdempotencyKeys)

                viewModel.onItemAddedConsumed()
                assertNull(expectMostRecentItem().addedTrackingCodeEvent)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun retryAfterNetworkErrorReusesSameIdempotencyKey() =
        runTest {
            val parcelRepo =
                FakeParcelRepository().apply {
                    createParcelError = AppError.NetworkError("Timeout")
                }
            val viewModel = AddItemViewModel(parcelRepo, FakeImageCompressor(), FakeIdempotencyKeyGenerator())

            viewModel.uiState.test {
                expectMostRecentItem()
                fillValidForm(viewModel)
                viewModel.onSubmit()
                val failed = expectMostRecentItem()
                assertEquals("Timeout", failed.submitErrorMessage)
                assertEquals("key-1", failed.activeIdempotencyKey)

                parcelRepo.createParcelError = null
                viewModel.onSubmit()
                val succeeded = expectMostRecentItem()
                assertEquals(listOf("key-1", "key-1"), parcelRepo.recordedIdempotencyKeys)
                assertNull(succeeded.activeIdempotencyKey)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun editingFieldAfterErrorGeneratesFreshIdempotencyKeyOnNextSubmit() =
        runTest {
            val parcelRepo =
                FakeParcelRepository().apply {
                    createParcelError = AppError.NetworkError("Offline")
                }
            val viewModel = AddItemViewModel(parcelRepo, FakeImageCompressor(), FakeIdempotencyKeyGenerator())

            viewModel.uiState.test {
                expectMostRecentItem()
                fillValidForm(viewModel)
                viewModel.onSubmit()
                assertEquals("key-1", expectMostRecentItem().activeIdempotencyKey)

                viewModel.onNotesChanged("Updated note")
                assertNull(expectMostRecentItem().activeIdempotencyKey)

                parcelRepo.createParcelError = null
                viewModel.onSubmit()
                assertEquals(2, parcelRepo.recordedIdempotencyKeys.size)
                assertNotEquals(
                    parcelRepo.recordedIdempotencyKeys[0],
                    parcelRepo.recordedIdempotencyKeys[1],
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

    private fun fillValidForm(viewModel: AddItemViewModel) {
        viewModel.onPhotoSelected("file:///tmp/photo.jpg")
        viewModel.onTitleChanged("MacBook Air")
        viewModel.onSenderNameChanged("Farrukh Rahimov")
        viewModel.onSenderPhoneChanged("+992901234567")
        viewModel.onReceiverNameChanged("Madina Saidova")
        viewModel.onReceiverPhoneChanged("935551122")
    }
}
