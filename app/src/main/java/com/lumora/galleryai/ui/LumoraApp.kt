package com.lumora.galleryai.ui

import android.Manifest
import android.app.Activity
import android.app.RecoverableSecurityException
import android.content.ClipData
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lumora.galleryai.ai.ModelValidationResult
import com.lumora.galleryai.ai.SegmentationSmokeTest
import com.lumora.galleryai.ai.SegmentationValidationResult
import com.lumora.galleryai.ai.OnnxImageUpscaler
import com.lumora.galleryai.ai.OnnxSmokeTest
import com.lumora.galleryai.ai.PersonSegmentationProcessor
import com.lumora.galleryai.data.ImageExportRepository
import com.lumora.galleryai.data.PhotoAdjustments
import com.lumora.galleryai.data.PhotoItem
import com.lumora.galleryai.data.PhotoRepository
import com.lumora.galleryai.data.PhotoSelection
import com.lumora.galleryai.data.ProcessingPreferences
import com.lumora.galleryai.data.ProcessingPreferencesStore
import com.lumora.galleryai.data.ThemeSettings
import com.lumora.galleryai.data.ThemeStore
import com.lumora.galleryai.ui.components.LumoraLiquidGlassBottomBar
import com.lumora.galleryai.ui.components.LumoraAmbientBackdrop
import com.lumora.galleryai.ui.screens.AiStudioScreen
import com.lumora.galleryai.ui.screens.AlbumsScreen
import com.lumora.galleryai.ui.screens.BackgroundIsolationScreen
import com.lumora.galleryai.ui.screens.CollectionsScreen
import com.lumora.galleryai.ui.screens.GalleryMenuSheet
import com.lumora.galleryai.ui.screens.EditorScreen
import com.lumora.galleryai.ui.screens.PhotoViewerScreen
import com.lumora.galleryai.ui.screens.PhotosScreen
import com.lumora.galleryai.ui.screens.ModelManagerScreen
import com.lumora.galleryai.ui.screens.SettingsScreen
import com.lumora.galleryai.ui.screens.SharedPhotosScreen
import com.lumora.galleryai.ui.screens.ThemeStudioScreen
import com.lumora.galleryai.ui.theme.LumoraTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class MainTab(val title: String) {
    PHOTOS("Pictures"),
    ALBUMS("Albums"),
    COLLECTIONS("Collections"),
    MENU("Menu")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LumoraApp(
    incomingSharedUris: List<Uri> = emptyList(),
    onIncomingSharedUrisConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val themeStore = remember { ThemeStore(context.applicationContext) }
    val themeSettings by themeStore.settings.collectAsState(initial = ThemeSettings())
    val processingPreferencesStore = remember { ProcessingPreferencesStore(context.applicationContext) }
    val processingPreferences by processingPreferencesStore.settings.collectAsState(initial = ProcessingPreferences())
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableStateOf(MainTab.PHOTOS) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var showSettingsPage by remember { mutableStateOf(false) }
    var showAiStudio by remember { mutableStateOf(false) }
    val galleryMenuSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showThemeStudio by remember { mutableStateOf(false) }
    var showModelManager by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var showBackgroundIsolation by remember { mutableStateOf(false) }
    var viewerUri by remember { mutableStateOf<Uri?>(null) }
    var viewerTitle by remember { mutableStateOf("Photograph") }
    val favoritePreferences = remember {
        context.applicationContext.getSharedPreferences("lumora_gallery_preferences", 0)
    }
    var favoritePhotoIds by remember {
        mutableStateOf(
            favoritePreferences.getStringSet("favorite_photo_ids", null)
                ?.mapNotNull { it.toLongOrNull() }
                ?.toSet()
                ?: emptySet()
        )
    }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var showSharedPhotos by remember { mutableStateOf(false) }
    var sharedPhotoUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var editingUri by remember { mutableStateOf<Uri?>(null) }
    var photos by remember { mutableStateOf<List<PhotoItem>>(emptyList()) }
    var loadingPhotos by remember { mutableStateOf(false) }
    var selectedPhotoIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var galleryActionStatus by remember { mutableStateOf<String?>(null) }
    var pendingDeleteUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var legacyDeleteQueue by remember { mutableStateOf<List<PhotoItem>>(emptyList()) }
    var legacyDeleteCompleted by remember { mutableStateOf(0) }
    var legacyDeleteApprovalPending by remember { mutableStateOf(false) }
    var legacyDeleteRetryVersion by remember { mutableStateOf(0) }
    var hasPermission by remember { mutableStateOf(hasImageAccess(context)) }
    var pickerTarget by remember { mutableStateOf("viewer") }
    val photoRepository = remember { PhotoRepository(context.applicationContext) }
    var modelValidation by remember { mutableStateOf<ModelValidationResult?>(null) }
    var segmentationValidation by remember { mutableStateOf<SegmentationValidationResult?>(null) }
    var modelChecking by remember { mutableStateOf(false) }
    var enhancedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isUpscaling by remember { mutableStateOf(false) }
    var processingProgress by remember { mutableStateOf(0f) }
    var processingError by remember { mutableStateOf<String?>(null) }
    var enhancementSummary by remember { mutableStateOf<String?>(null) }
    var enhancementScale by remember { mutableStateOf(4) }
    var saveStatus by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var isSavingAdjustedCopy by remember { mutableStateOf(false) }
    var adjustedSaveStatus by remember { mutableStateOf<String?>(null) }
    var upscaleJob by remember { mutableStateOf<Job?>(null) }
    var isolatedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedBackgroundColor by remember { mutableStateOf<Int?>(null) }
    var selectedBackgroundPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var photoBackgroundZoom by remember { mutableStateOf(1f) }
    var photoBackgroundOffsetX by remember { mutableStateOf(0f) }
    var photoBackgroundOffsetY by remember { mutableStateOf(0f) }
    var isIsolatingBackground by remember { mutableStateOf(false) }
    var isSavingIsolation by remember { mutableStateOf(false) }
    var isolationError by remember { mutableStateOf<String?>(null) }
    var isolationSummary by remember { mutableStateOf<String?>(null) }
    var isolationSaveStatus by remember { mutableStateOf<String?>(null) }
    var isolationJob by remember { mutableStateOf<Job?>(null) }
    val modelReady = modelValidation?.success == true
    val segmentationReady = segmentationValidation?.success == true
    val modelStatus = modelValidation?.let { result ->
        if (result.success) {
            "CPU inference passed · ${result.elapsedMillis} ms · 128×128 to 512×512"
        } else {
            result.message
        }
    } ?: "Waiting for first model validation"
    val segmentationStatus = segmentationValidation?.let { result ->
        if (result.success) {
            "MediaPipe CPU test passed · ${result.elapsedMillis} ms · ${result.maskWidth}×${result.maskHeight} person/background mask"
        } else {
            result.message
        }
    } ?: "Waiting for first model validation"

    fun runModelCheck() {
        if (modelChecking) return
        scope.launch {
            modelChecking = true
            modelValidation = withContext(Dispatchers.IO) {
                OnnxSmokeTest.run(context.applicationContext)
            }
            segmentationValidation = withContext(Dispatchers.IO) {
                SegmentationSmokeTest.run(context.applicationContext)
            }
            modelChecking = false
        }
    }

    fun clearEnhancement() {
        enhancedBitmap?.recycle()
        enhancedBitmap = null
        enhancementSummary = null
        enhancementScale = 4
        processingError = null
        saveStatus = null
    }

    fun startUpscaling(outputScale: Int) {
        val sourceUri = editingUri ?: return
        if (!modelReady || isUpscaling) return
        require(outputScale == 2 || outputScale == 4)
        processingError = null
        saveStatus = null
        enhancementSummary = null
        enhancementScale = outputScale
        processingProgress = 0f

        upscaleJob = scope.launch {
            isUpscaling = true
            try {
                val output = OnnxImageUpscaler.upscale(
                    context.applicationContext,
                    sourceUri,
                    outputScale = outputScale,
                    maxInputPixels = processingPreferences.maxInputPixels
                ) { done, total ->
                    processingProgress = if (total == 0) 0f else done.toFloat() / total.toFloat()
                }
                enhancedBitmap?.recycle()
                enhancedBitmap = output.bitmap
                enhancementScale = outputScale
                enhancementSummary =
                    "${output.decodedWidth}×${output.decodedHeight} input → ${output.outputWidth}×${output.outputHeight} output · ${outputScale}× saved size · Real-ESRGAN 4× inference · ${output.tileCount} tiles · CPU · ${output.elapsedMillis} ms"
            } catch (cancelled: CancellationException) {
                processingError = "Enhancement was cancelled. Your original photo was not changed."
                throw cancelled
            } catch (failure: Throwable) {
                processingError = failure.message?.take(240) ?: "The photo could not be enhanced."
            } finally {
                isUpscaling = false
                processingProgress = 0f
                upscaleJob = null
            }
        }
    }

    fun cancelUpscaling() {
        upscaleJob?.cancel()
    }

    fun saveEnhancement() {
        if (isSaving) return
        val resultBitmap = enhancedBitmap ?: return
        scope.launch {
            isSaving = true
            saveStatus = "Saving a separate copy…"
            try {
                withContext(Dispatchers.IO) {
                    ImageExportRepository.saveUpscaledJpeg(
                        context.applicationContext,
                        resultBitmap,
                        outputScale = enhancementScale
                    )
                }
                saveStatus = "Saved a separate JPEG in Pictures/LUMORA."
            } catch (failure: Throwable) {
                saveStatus = "Could not save the enhanced copy: ${failure.message ?: "unknown error"}"
            } finally {
                isSaving = false
            }
        }
    }

    fun saveAdjustedCopy(adjustments: PhotoAdjustments) {
        val sourceUri = editingUri ?: return
        if (isSavingAdjustedCopy) return
        scope.launch {
            isSavingAdjustedCopy = true
            adjustedSaveStatus = "Applying adjustments and saving a separate copy…"
            try {
                withContext(Dispatchers.IO) {
                    ImageExportRepository.saveAdjustedJpeg(
                        context.applicationContext,
                        sourceUri,
                        adjustments,
                        maxInputPixels = processingPreferences.maxInputPixels
                    )
                }
                adjustedSaveStatus = "Saved adjusted JPEG in Pictures/LUMORA. Original unchanged."
            } catch (failure: Throwable) {
                adjustedSaveStatus = "Could not save adjusted copy: ${failure.message ?: "unknown error"}"
            } finally {
                isSavingAdjustedCopy = false
            }
        }
    }

    fun clearBackgroundIsolation() {
        isolatedBitmap?.recycle()
        isolatedBitmap = null
        selectedBackgroundColor = null
        selectedBackgroundPhotoUri = null
        photoBackgroundZoom = 1f
        photoBackgroundOffsetX = 0f
        photoBackgroundOffsetY = 0f
        isolationError = null
        isolationSummary = null
        isolationSaveStatus = null
    }

    fun startBackgroundIsolation() {
        val sourceUri = editingUri ?: return
        if (!segmentationReady || isIsolatingBackground) return
        clearBackgroundIsolation()

        isolationJob = scope.launch {
            isIsolatingBackground = true
            try {
                val result = PersonSegmentationProcessor.isolatePerson(
                    context.applicationContext,
                    sourceUri,
                    maxInputPixels = processingPreferences.maxInputPixels
                )
                isolatedBitmap?.recycle()
                isolatedBitmap = result.bitmap
                isolationSummary =
                    "${result.width}×${result.height} · person mask covers about ${result.subjectCoveragePercent}% of the image · CPU · ${result.elapsedMillis} ms"
            } catch (cancelled: CancellationException) {
                isolationError = "Background isolation was cancelled. Your original photo was not changed."
                throw cancelled
            } catch (failure: Throwable) {
                isolationError = failure.message?.take(240) ?: "The person could not be isolated."
            } finally {
                isIsolatingBackground = false
                isolationJob = null
            }
        }
    }

    fun saveBackgroundIsolation() {
        if (isSavingIsolation) return
        val resultBitmap = isolatedBitmap ?: return
        val backgroundColor = selectedBackgroundColor
        val backgroundPhotoUri = selectedBackgroundPhotoUri
        val backgroundZoom = photoBackgroundZoom
        val backgroundOffsetX = photoBackgroundOffsetX
        val backgroundOffsetY = photoBackgroundOffsetY
        scope.launch {
            isSavingIsolation = true
            isolationSaveStatus = when {
                backgroundPhotoUri != null -> "Saving a JPEG with your photo background…"
                backgroundColor == null -> "Saving a transparent PNG…"
                else -> "Saving a JPEG with the selected colour…"
            }
            try {
                withContext(Dispatchers.IO) {
                    when {
                        backgroundPhotoUri != null -> ImageExportRepository.saveJpegWithPhotoBackground(
                            context.applicationContext,
                            resultBitmap,
                            backgroundPhotoUri,
                            backgroundZoom,
                            backgroundOffsetX,
                            backgroundOffsetY,
                            maxBackgroundDecodePixels = processingPreferences.maxInputPixels.toDouble()
                        )
                        backgroundColor != null -> ImageExportRepository.saveJpegWithBackground(
                            context.applicationContext,
                            resultBitmap,
                            backgroundColor
                        )
                        else -> ImageExportRepository.saveTransparentPng(
                            context.applicationContext,
                            resultBitmap
                        )
                    }
                }
                isolationSaveStatus = when {
                    backgroundPhotoUri != null ->
                        "Saved JPEG with your photo background in Pictures/LUMORA."
                    backgroundColor == null ->
                        "Saved transparent PNG in Pictures/LUMORA."
                    else ->
                        "Saved JPEG with the selected background in Pictures/LUMORA."
                }
            } catch (failure: Throwable) {
                isolationSaveStatus =
                    "Could not save the cutout: ${failure.message ?: "unknown error"}"
            } finally {
                isSavingIsolation = false
            }
        }
    }

    fun reloadPhotos() {
        scope.launch {
            loadingPhotos = true
            photos = withContext(Dispatchers.IO) { photoRepository.loadPhotos() }
            selectedPhotoIds = selectedPhotoIds.intersect(photos.mapTo(mutableSetOf()) { it.id })
            loadingPhotos = false
        }
    }

    fun shareSelectedPhotos(items: List<PhotoItem>) {
        val uris = items.map { it.uri }
        if (uris.isEmpty()) return
        runCatching {
            val clip = ClipData.newUri(context.contentResolver, "Selected LUMORA photos", uris.first()).apply {
                uris.drop(1).forEach { addItem(ClipData.Item(it)) }
            }
            val sendIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "image/*"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
                clipData = clip
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share selected photos"))
            galleryActionStatus = "Choose an app to share ${uris.size} selected photos."
        }.onFailure { failure ->
            galleryActionStatus = "Could not open sharing: ${failure.message ?: "no compatible app"}"
        }
    }

    val deleteRequestLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val requestedCount = pendingDeleteUris.size
            pendingDeleteUris = emptyList()
            if (result.resultCode == Activity.RESULT_OK) {
                selectedPhotoIds = emptySet()
                galleryActionStatus = "Android confirmed deletion of ${requestedCount} selected photos."
                reloadPhotos()
            } else {
                galleryActionStatus = "Deletion cancelled. Your photos were left unchanged."
            }
        } else {
            legacyDeleteApprovalPending = false
            if (result.resultCode == Activity.RESULT_OK) {
                // The API 29 approval activity granted access to retry the
                // pending delete. The LaunchedEffect below retries that URI.
                legacyDeleteRetryVersion += 1
            } else {
                val remaining = legacyDeleteQueue.size
                val completed = legacyDeleteCompleted
                legacyDeleteQueue = emptyList()
                galleryActionStatus = if (completed == 0) {
                    "Deletion cancelled. Your photos were left unchanged."
                } else {
                    "Deletion stopped after $completed photo(s). The remaining $remaining photo(s) were left unchanged."
                }
                if (completed > 0) reloadPhotos()
            }
        }
    }

    LaunchedEffect(legacyDeleteQueue, legacyDeleteRetryVersion, legacyDeleteApprovalPending) {
        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q &&
            legacyDeleteQueue.isNotEmpty() &&
            !legacyDeleteApprovalPending
        ) {
            val currentPhoto = legacyDeleteQueue.first()
            try {
                val deletedRows = withContext(Dispatchers.IO) {
                    context.contentResolver.delete(currentPhoto.uri, null, null)
                }
                if (deletedRows > 0) {
                    legacyDeleteCompleted += 1
                    selectedPhotoIds = selectedPhotoIds - currentPhoto.id
                    legacyDeleteQueue = legacyDeleteQueue.drop(1)
                    if (legacyDeleteQueue.isEmpty()) {
                        selectedPhotoIds = emptySet()
                        val completed = legacyDeleteCompleted
                        legacyDeleteCompleted = 0
                        galleryActionStatus = "Android confirmed deletion of $completed selected photos."
                        reloadPhotos()
                    }
                } else {
                    val remaining = legacyDeleteQueue.size
                    val completed = legacyDeleteCompleted
                    legacyDeleteQueue = emptyList()
                    legacyDeleteCompleted = 0
                    galleryActionStatus = if (completed == 0) {
                        "Android did not delete the selected photo. It remains in your library."
                    } else {
                        "Deletion stopped after $completed photo(s). The remaining $remaining photo(s) were left unchanged."
                    }
                    if (completed > 0) reloadPhotos()
                }
            } catch (recoverable: RecoverableSecurityException) {
                legacyDeleteApprovalPending = true
                runCatching {
                    deleteRequestLauncher.launch(
                        IntentSenderRequest.Builder(
                            recoverable.userAction.actionIntent.intentSender
                        ).build()
                    )
                }.onFailure { failure ->
                    val remaining = legacyDeleteQueue.size
                    val completed = legacyDeleteCompleted
                    legacyDeleteQueue = emptyList()
                    legacyDeleteCompleted = 0
                    legacyDeleteApprovalPending = false
                    galleryActionStatus =
                        "Could not open Android's delete approval. $completed deleted; $remaining photo(s) remain unchanged. ${failure.message ?: ""}".trim()
                    if (completed > 0) reloadPhotos()
                }
            } catch (failure: Throwable) {
                val remaining = legacyDeleteQueue.size
                val completed = legacyDeleteCompleted
                legacyDeleteQueue = emptyList()
                legacyDeleteCompleted = 0
                galleryActionStatus =
                    "Deletion stopped. $completed deleted; $remaining photo(s) remain unchanged. ${failure.message ?: "unknown error"}"
                if (completed > 0) reloadPhotos()
            }
        }
    }

    fun requestDeleteSelectedPhotos(items: List<PhotoItem>) {
        if (items.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                val uris = items.map { it.uri }
                pendingDeleteUris = uris
                val request = MediaStore.createDeleteRequest(context.contentResolver, uris)
                deleteRequestLauncher.launch(
                    IntentSenderRequest.Builder(request.intentSender).build()
                )
            }.onFailure { failure ->
                pendingDeleteUris = emptyList()
                galleryActionStatus = "Could not request Android deletion approval: ${failure.message ?: "unknown error"}"
            }
        } else if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
            legacyDeleteQueue = items
            legacyDeleteCompleted = 0
            legacyDeleteApprovalPending = false
            legacyDeleteRetryVersion = 0
            galleryActionStatus = "Android will ask you to approve each photo that needs deletion access."
        } else {
            galleryActionStatus =
                "Bulk deletion is not available on this Android version. No photos were deleted."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        hasPermission = hasImageAccess(context)
        if (hasPermission) reloadPhotos()
    }

    val pickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (pickerTarget == "edit" || pickerTarget == "background_tool") {
                upscaleJob?.cancel()
                isolationJob?.cancel()
                clearEnhancement()
                clearBackgroundIsolation()
                editingUri = uri
                showAiStudio = true
                if (pickerTarget == "background_tool") {
                    showEditor = false
                    showBackgroundIsolation = true
                } else {
                    showBackgroundIsolation = false
                    showEditor = true
                }
            } else if (pickerTarget == "background") {
                selectedBackgroundPhotoUri = uri
                selectedBackgroundColor = null
                photoBackgroundZoom = 1f
                photoBackgroundOffsetX = 0f
                photoBackgroundOffsetY = 0f
                isolationSaveStatus = null
                isolationError = null
            } else {
                viewerUri = uri
                viewerTitle = "Imported photograph"
            }
        }
    }

    fun launchPhotoPicker(target: String) {
        pickerTarget = target
        pickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    LaunchedEffect(Unit) {
        runModelCheck()
    }

    LaunchedEffect(incomingSharedUris) {
        val acceptedUris = incomingSharedUris.distinct()
        if (acceptedUris.isNotEmpty()) {
            sharedPhotoUris = acceptedUris
            showSharedPhotos = true
            activeTab = MainTab.PHOTOS
            selectedPhotoIds = emptySet()
            viewerUri = null
            galleryActionStatus = null
            onIncomingSharedUrisConsumed()
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            loadingPhotos = true
            photos = withContext(Dispatchers.IO) { photoRepository.loadPhotos() }
            loadingPhotos = false
        }
    }

    LumoraTheme(themeSettings) {
        var predictiveBackProgress by remember { mutableFloatStateOf(0f) }
        val hasNestedDestination = showThemeStudio || showModelManager || showBackgroundIsolation ||
            showEditor || viewerUri != null || showSharedPhotos || showSettingsPage || showAiStudio

        PredictiveBackHandler(enabled = hasNestedDestination) { backEvents ->
            try {
                backEvents.collect { event ->
                    predictiveBackProgress = event.progress
                }
                when {
                    showThemeStudio -> showThemeStudio = false
                    showModelManager -> showModelManager = false
                    showBackgroundIsolation -> showBackgroundIsolation = false
                    showEditor -> showEditor = false
                    viewerUri != null -> viewerUri = null
                    showSharedPhotos -> {
                        showSharedPhotos = false
                        sharedPhotoUris = emptyList()
                        activeTab = MainTab.PHOTOS
                    }
                    showSettingsPage -> showSettingsPage = false
                    showAiStudio -> showAiStudio = false
                }
                predictiveBackProgress = 0f
            } catch (cancelled: CancellationException) {
                predictiveBackProgress = 0f
                throw cancelled
            }
        }

        androidx.compose.foundation.layout.Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val progress = predictiveBackProgress.coerceIn(0f, 1f)
                    scaleX = 1f - (0.035f * progress)
                    scaleY = 1f - (0.025f * progress)
                    translationX = 26.dp.toPx() * progress
                    alpha = 1f - (0.025f * progress)
                }
        ) {
        when {
            showThemeStudio -> ThemeStudioScreen(
                settings = themeSettings,
                onChange = { next -> scope.launch { themeStore.update { next } } },
                onBack = { showThemeStudio = false }
            )
            showModelManager -> ModelManagerScreen(
                modelChecking = modelChecking,
                realEsrganValidated = modelReady,
                realEsrganStatus = modelStatus,
                segmentationValidated = segmentationReady,
                segmentationStatus = segmentationStatus,
                onRunValidation = { runModelCheck() },
                onBack = { showModelManager = false }
            )
            showBackgroundIsolation -> BackgroundIsolationScreen(
                photoUri = editingUri,
                isolatedBitmap = isolatedBitmap,
                selectedBackgroundColor = selectedBackgroundColor,
                onSelectBackgroundColor = {
                    selectedBackgroundPhotoUri = null
                    photoBackgroundZoom = 1f
                    photoBackgroundOffsetX = 0f
                    photoBackgroundOffsetY = 0f
                    selectedBackgroundColor = it
                },
                selectedBackgroundPhotoUri = selectedBackgroundPhotoUri,
                onChooseBackgroundPhoto = { launchPhotoPicker("background") },
                photoBackgroundZoom = photoBackgroundZoom,
                photoBackgroundOffsetX = photoBackgroundOffsetX,
                photoBackgroundOffsetY = photoBackgroundOffsetY,
                onPhotoBackgroundZoomChange = { photoBackgroundZoom = it },
                onPhotoBackgroundOffsetXChange = { photoBackgroundOffsetX = it },
                onPhotoBackgroundOffsetYChange = { photoBackgroundOffsetY = it },
                onResetPhotoBackgroundFraming = {
                    photoBackgroundZoom = 1f
                    photoBackgroundOffsetX = 0f
                    photoBackgroundOffsetY = 0f
                },
                segmentationReady = segmentationReady,
                isProcessing = isIsolatingBackground,
                isSaving = isSavingIsolation,
                resultSummary = isolationSummary,
                errorMessage = isolationError,
                saveStatus = isolationSaveStatus,
                onBack = { showBackgroundIsolation = false },
                onIsolate = { startBackgroundIsolation() },
                onSave = { saveBackgroundIsolation() },
                onClear = { if (!isSavingIsolation) clearBackgroundIsolation() },
                onOpenAi = {
                    showBackgroundIsolation = false
                    showAiStudio = true
                }
            )
            showEditor -> EditorScreen(
                photoUri = editingUri,
                onBack = { showEditor = false },
                enhancedBitmap = enhancedBitmap,
                enhancementScale = enhancementScale,
                modelReady = modelReady,
                isProcessing = isUpscaling,
                isSaving = isSaving,
                isSavingAdjustedCopy = isSavingAdjustedCopy,
                adjustedSaveStatus = adjustedSaveStatus,
                progress = processingProgress,
                processingError = processingError,
                saveStatus = saveStatus,
                enhancementSummary = enhancementSummary,
                onChoosePhoto = { launchPhotoPicker("edit") },
                onUpscale = { requestedScale -> startUpscaling(requestedScale) },
                onSaveResult = { saveEnhancement() },
                onSaveAdjustedCopy = { saveAdjustedCopy(it) },
                onCancel = { cancelUpscaling() },
                onClearResult = { if (!isSaving) clearEnhancement() },
                onOpenAi = { showAiStudio = true },
                onOpenBackgroundIsolation = { showBackgroundIsolation = true }
            )
            viewerUri != null -> PhotoViewerScreen(
                uri = viewerUri!!,
                title = viewerTitle,
                photos = photos,
                favoritePhotoIds = favoritePhotoIds,
                onNavigate = { photo ->
                    viewerUri = photo.uri
                    viewerTitle = photo.name
                },
                onToggleFavorite = { photoId ->
                    val updated = if (photoId in favoritePhotoIds) {
                        favoritePhotoIds - photoId
                    } else {
                        favoritePhotoIds + photoId
                    }
                    favoritePhotoIds = updated
                    favoritePreferences.edit()
                        .putStringSet("favorite_photo_ids", updated.map { it.toString() }.toSet())
                        .apply()
                },
                onBack = { viewerUri = null },
                onEdit = {
                    editingUri = viewerUri
                    viewerUri = null
                    showAiStudio = true
                    showEditor = true
                }
            )
            showSharedPhotos -> SharedPhotosScreen(
                photoUris = sharedPhotoUris,
                onOpenPhoto = { uri, index ->
                    viewerUri = uri
                    viewerTitle = "Shared photo ${index + 1}"
                },
                onDone = {
                    showSharedPhotos = false
                    sharedPhotoUris = emptyList()
                    activeTab = MainTab.PHOTOS
                }
            )
            showSettingsPage -> SettingsScreen(
                settings = themeSettings,
                modelReady = modelReady,
                modelStatus = modelStatus,
                lowMemoryMode = processingPreferences.lowMemoryMode,
                onLowMemoryModeChange = { enabled ->
                    scope.launch { processingPreferencesStore.setLowMemoryMode(enabled) }
                },
                onOpenTheme = { showThemeStudio = true },
                onOpenModelManager = { showModelManager = true }
            )
            showAiStudio -> AiStudioScreen(
                modelReady = modelReady,
                modelChecking = modelChecking,
                modelStatus = modelStatus,
                segmentationReady = segmentationReady,
                segmentationStatus = segmentationStatus,
                onChoosePhoto = { launchPhotoPicker("edit") },
                onOpenBackgroundIsolation = {
                    if (editingUri != null) showBackgroundIsolation = true
                    else launchPhotoPicker("background_tool")
                },
                onRecheck = { runModelCheck() },
                onOpenModelManager = { showModelManager = true }
            )
            else -> Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    LumoraLiquidGlassBottomBar(
                        selectedIndex = if (showMenuSheet) 3 else MainTab.entries.indexOf(activeTab),
                        onTabSelected = { tabIndex ->
                            if (tabIndex == 3) {
                                showMenuSheet = true
                            } else {
                                showMenuSheet = false
                                activeTab = MainTab.entries[tabIndex]
                                showFavoritesOnly = false
                                galleryActionStatus = null
                                if (activeTab != MainTab.PHOTOS) selectedPhotoIds = emptySet()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            ) { innerPadding ->
                androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().padding(innerPadding)) {
                    LumoraAmbientBackdrop(Modifier.fillMaxSize())
                    AnimatedContent(
                        targetState = activeTab,
                        label = "gallery_destination_transition",
                        transitionSpec = {
                            (fadeIn(tween(190)) + slideInHorizontally { it / 18 }) togetherWith
                                (fadeOut(tween(130)) + slideOutHorizontally { -it / 24 })
                        }
                    ) { tab ->
                    when (tab) {
                        MainTab.PHOTOS -> PhotosScreen(
                            photos = if (showFavoritesOnly) {
                                photos.filter { it.id in favoritePhotoIds }
                            } else {
                                photos
                            },
                            hasPermission = hasPermission,
                            loading = loadingPhotos,
                            onRequestPermission = {
                                val requested = when {
                                    Build.VERSION.SDK_INT >= 34 -> arrayOf(
                                        Manifest.permission.READ_MEDIA_IMAGES,
                                        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
                                    )
                                    Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
                                    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                                }
                                permissionLauncher.launch(requested)
                            },
                            onPickPhoto = { launchPhotoPicker("viewer") },
                            onOpenPhoto = { photo ->
                                selectedPhotoIds = emptySet()
                                viewerUri = photo.uri
                                viewerTitle = photo.name
                            },
                            selectedPhotoIds = selectedPhotoIds,
                            onTogglePhotoSelection = { photoId ->
                                selectedPhotoIds = PhotoSelection.toggle(selectedPhotoIds, photoId)
                                galleryActionStatus = null
                            },
                            onSelectAllVisible = { visibleIds ->
                                selectedPhotoIds = PhotoSelection.selectAllVisible(selectedPhotoIds, visibleIds)
                            },
                            onClearSelection = { selectedPhotoIds = emptySet() },
                            onShareSelected = { shareSelectedPhotos(it) },
                            onDeleteSelected = { requestDeleteSelectedPhotos(it) },
                            actionStatus = galleryActionStatus ?: when {
                                showFavoritesOnly && favoritePhotoIds.isEmpty() ->
                                    "No favourites yet. Open a photo and choose Add to favourites."
                                showFavoritesOnly ->
                                    "${favoritePhotoIds.size} favourite photos"
                                else -> null
                            }
                        )
                        MainTab.ALBUMS -> AlbumsScreen(
                            photos = photos,
                            onOpenPhoto = { photo ->
                                viewerUri = photo.uri
                                viewerTitle = photo.name
                            },
                            onPickPhoto = { launchPhotoPicker("viewer") }
                        )
                        MainTab.COLLECTIONS -> CollectionsScreen(
                            photos = photos,
                            onOpenPhoto = { photo ->
                                viewerUri = photo.uri
                                viewerTitle = photo.name
                            }
                        )
                        MainTab.MENU -> CollectionsScreen(
                            photos = photos,
                            onOpenPhoto = { photo ->
                                viewerUri = photo.uri
                                viewerTitle = photo.name
                            }
                        )
                    }
                    }
                    if (showMenuSheet) {
                        ModalBottomSheet(
                            onDismissRequest = { showMenuSheet = false },
                            sheetState = galleryMenuSheetState,
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                        ) {
                            GalleryMenuSheet(
                                onVideos = {
                                    showMenuSheet = false
                                    activeTab = MainTab.PHOTOS
                                    galleryActionStatus = "Video browsing is not available in this build yet."
                                },
                                onFavorites = {
                                    showMenuSheet = false
                                    activeTab = MainTab.PHOTOS
                                    showFavoritesOnly = true
                                    selectedPhotoIds = emptySet()
                                    galleryActionStatus = null
                                },
                                onRecent = {
                                    showMenuSheet = false
                                    activeTab = MainTab.PHOTOS
                                    showFavoritesOnly = false
                                    selectedPhotoIds = emptySet()
                                    galleryActionStatus = null
                                },
                                onShotTypes = {
                                    showMenuSheet = false
                                    activeTab = MainTab.PHOTOS
                                    galleryActionStatus = "Shot-type grouping is not available in this build yet."
                                },
                                onPrivateAlbum = {
                                    showMenuSheet = false
                                    activeTab = MainTab.PHOTOS
                                    galleryActionStatus = "Private album is not available in this build yet."
                                },
                                onTrash = {
                                    showMenuSheet = false
                                    activeTab = MainTab.PHOTOS
                                    galleryActionStatus = "Trash is not available in this build yet."
                                },
                                onSettings = {
                                    showMenuSheet = false
                                    showSettingsPage = true
                                },
                                onStudio = {
                                    showMenuSheet = false
                                    showAiStudio = true
                                }
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

private fun hasImageAccess(context: android.content.Context): Boolean {
    return when {
        Build.VERSION.SDK_INT >= 34 -> {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) == PackageManager.PERMISSION_GRANTED
        }
        Build.VERSION.SDK_INT >= 33 -> ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
        else -> ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
    }
}