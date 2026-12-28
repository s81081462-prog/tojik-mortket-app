package com.tajikmarket.tojikmorket.feature.additem

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.tajikmarket.tojikmorket.core.designsystem.component.TojikPrimaryButton
import com.tajikmarket.tojikmorket.core.designsystem.component.TojikTextField
import com.tajikmarket.tojikmorket.core.designsystem.component.TojikTopAppBar
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme

@Composable
fun AddItemRoute(
    onNavigateBack: () -> Unit,
    onItemAdded: (trackingCode: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddItemViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
            if (saved) {
                pendingCameraUri?.let { viewModel.onPhotoSelected(it.toString()) }
            }
        }
    val launchCamera = {
        val tempFile = viewModel.createCameraTempFile()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
        pendingCameraUri = uri
        cameraLauncher.launch(uri)
    }
    val permissionRationale = stringResource(R.string.additem_error_camera_permission)
    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) launchCamera() else viewModel.onShowPermissionError(permissionRationale)
        }
    val galleryLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let { viewModel.onPhotoSelected(it.toString()) }
        }

    LaunchedEffect(uiState.addedTrackingCodeEvent) {
        val code = uiState.addedTrackingCodeEvent
        if (!code.isNullOrBlank()) {
            viewModel.onItemAddedConsumed()
            onItemAdded(code)
        }
    }

    AddItemScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onTakePhotoClick = {
            val hasPermission =
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
            if (hasPermission) launchCamera() else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        },
        onGalleryClick = {
            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onRemovePhotoClick = { viewModel.onPhotoSelected(null) },
        onSellerNameChanged = viewModel::onSellerNameChanged,
        onSellerPhoneChanged = viewModel::onSellerPhoneChanged,
        onReceiverNameChanged = viewModel::onReceiverNameChanged,
        onReceiverPhoneChanged = viewModel::onReceiverPhoneChanged,
        onNotesChanged = viewModel::onNotesChanged,
        onSubmit = viewModel::onSubmit,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddItemScreen(
    uiState: AddItemUiState,
    onNavigateBack: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onRemovePhotoClick: () -> Unit,
    onSellerNameChanged: (String) -> Unit,
    onSellerPhoneChanged: (String) -> Unit,
    onReceiverNameChanged: (String) -> Unit,
    onReceiverPhoneChanged: (String) -> Unit,
    onNotesChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TojikTopAppBar(
                title = stringResource(R.string.additem_title),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !uiState.isSubmitting) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.additem_back_desc),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PhotoPickerSection(
                photoUri = uiState.photoUri,
                photoError = uiState.photoError,
                enabled = !uiState.isSubmitting,
                onTakePhotoClick = onTakePhotoClick,
                onGalleryClick = onGalleryClick,
                onRemovePhotoClick = onRemovePhotoClick,
            )
            PartyDetailsSection(
                uiState = uiState,
                onSellerNameChanged = onSellerNameChanged,
                onSellerPhoneChanged = onSellerPhoneChanged,
                onReceiverNameChanged = onReceiverNameChanged,
                onReceiverPhoneChanged = onReceiverPhoneChanged,
                onNotesChanged = onNotesChanged,
            )
            uiState.submitErrorMessage?.let { errorMsg ->
                SubmitErrorBanner(message = errorMsg)
            }
            Spacer(modifier = Modifier.height(4.dp))
            TojikPrimaryButton(
                text = stringResource(R.string.additem_submit),
                onClick = onSubmit,
                isLoading = uiState.isSubmitting,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PhotoPickerSection(
    photoUri: String?,
    photoError: Boolean,
    enabled: Boolean,
    onTakePhotoClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onRemovePhotoClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.additem_photo_section),
            style = MaterialTheme.typography.titleMedium,
        )
        PhotoPreviewBox(photoUri = photoUri)
        if (photoError) {
            Text(
                text = stringResource(R.string.additem_error_photo_required),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        PhotoPickerButtons(
            hasPhoto = !photoUri.isNullOrBlank(),
            enabled = enabled,
            onTakePhotoClick = onTakePhotoClick,
            onGalleryClick = onGalleryClick,
            onRemovePhotoClick = onRemovePhotoClick,
        )
    }
}

@Composable
private fun PhotoPreviewBox(photoUri: String?) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = stringResource(R.string.additem_photo_preview_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.additem_photo_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun PhotoPickerButtons(
    hasPhoto: Boolean,
    enabled: Boolean,
    onTakePhotoClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onRemovePhotoClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onTakePhotoClick,
            enabled = enabled,
            modifier = Modifier.weight(1f),
        ) {
            Icon(imageVector = Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text =
                    if (hasPhoto) {
                        stringResource(R.string.additem_change_photo)
                    } else {
                        stringResource(R.string.additem_take_photo)
                    },
            )
        }
        OutlinedButton(
            onClick = onGalleryClick,
            enabled = enabled,
            modifier = Modifier.weight(1f),
        ) {
            Icon(imageVector = Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(text = stringResource(R.string.additem_choose_gallery))
        }
    }
    if (hasPhoto) {
        TextButton(onClick = onRemovePhotoClick, enabled = enabled) {
            Icon(imageVector = Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text(text = stringResource(R.string.additem_remove_photo))
        }
    }
}

@Composable
private fun PartyDetailsSection(
    uiState: AddItemUiState,
    onSellerNameChanged: (String) -> Unit,
    onSellerPhoneChanged: (String) -> Unit,
    onReceiverNameChanged: (String) -> Unit,
    onReceiverPhoneChanged: (String) -> Unit,
    onNotesChanged: (String) -> Unit,
) {
    val enabled = !uiState.isSubmitting
    Text(text = stringResource(R.string.additem_seller_section), style = MaterialTheme.typography.titleMedium)
    TojikTextField(
        value = uiState.sellerName,
        onValueChange = onSellerNameChanged,
        label = stringResource(R.string.additem_seller_name_label),
        enabled = enabled,
        isError = uiState.sellerNameError != null,
        supportingText = fieldErrorText(uiState.sellerNameError),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
    )
    TojikTextField(
        value = uiState.sellerPhone,
        onValueChange = onSellerPhoneChanged,
        label = stringResource(R.string.additem_seller_phone_label),
        placeholder = stringResource(R.string.additem_phone_placeholder),
        enabled = enabled,
        isError = uiState.sellerPhoneError != null,
        supportingText = fieldErrorText(uiState.sellerPhoneError),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
    )
    Text(text = stringResource(R.string.additem_buyer_section), style = MaterialTheme.typography.titleMedium)
    TojikTextField(
        value = uiState.receiverName,
        onValueChange = onReceiverNameChanged,
        label = stringResource(R.string.additem_buyer_name_label),
        enabled = enabled,
        isError = uiState.receiverNameError != null,
        supportingText = fieldErrorText(uiState.receiverNameError),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
    )
    TojikTextField(
        value = uiState.receiverPhone,
        onValueChange = onReceiverPhoneChanged,
        label = stringResource(R.string.additem_buyer_phone_label),
        placeholder = stringResource(R.string.additem_phone_placeholder),
        enabled = enabled,
        isError = uiState.receiverPhoneError != null,
        supportingText = fieldErrorText(uiState.receiverPhoneError),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
    )
    TojikTextField(
        value = uiState.notes,
        onValueChange = onNotesChanged,
        label = stringResource(R.string.additem_notes_label),
        enabled = enabled,
        singleLine = false,
        maxLines = 3,
    )
}

@Composable
private fun fieldErrorText(error: AddItemFieldError?): String? =
    when (error) {
        AddItemFieldError.REQUIRED -> stringResource(R.string.additem_error_required)
        AddItemFieldError.INVALID_PHONE -> stringResource(R.string.additem_error_phone_invalid)
        null -> null
    }

@Composable
private fun SubmitErrorBanner(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(14.dp),
        )
    }
}

@Preview(name = "Add Item Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Preview(name = "Add Item Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun AddItemScreenPreview() {
    TojikMorketTheme {
        AddItemScreen(
            uiState = AddItemUiState(sellerName = "Farrukh Rahimov"),
            onNavigateBack = {},
            onTakePhotoClick = {},
            onGalleryClick = {},
            onRemovePhotoClick = {},
            onSellerNameChanged = {},
            onSellerPhoneChanged = {},
            onReceiverNameChanged = {},
            onReceiverPhoneChanged = {},
            onNotesChanged = {},
            onSubmit = {},
        )
    }
}
