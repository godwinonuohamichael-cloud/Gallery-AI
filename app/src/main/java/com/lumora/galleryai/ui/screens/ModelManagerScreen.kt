package com.lumora.galleryai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.material.icons.outlined.PhotoSizeSelectLarge
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lumora.galleryai.ai.ModelCatalog
import com.lumora.galleryai.ai.ModelCatalogEntry
import com.lumora.galleryai.ui.components.LumoraBackHeader
import com.lumora.galleryai.ui.components.LumoraSectionHeader
import com.lumora.galleryai.ui.components.LumoraStatusPill
import com.lumora.galleryai.ui.components.LumoraStatusTone

@Composable
fun ModelManagerScreen(
    modelChecking: Boolean,
    realEsrganValidated: Boolean,
    realEsrganStatus: String,
    segmentationValidated: Boolean,
    segmentationStatus: String,
    onRunValidation: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        LumoraBackHeader(
            eyebrow = "LUMORA AI",
            title = "Model Manager",
            subtitle = "Installed models, verified files and on-device compatibility.",
            onBack = onBack
        )
        LumoraSectionHeader(title = "Bundled models", trailingText = "2 local engines")

        ModelDetailsCard(
            entry = ModelCatalog.bundledModels[0],
            icon = { Icon(Icons.Outlined.PhotoSizeSelectLarge, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(25.dp)) },
            modelChecking = modelChecking,
            validated = realEsrganValidated,
            statusText = realEsrganStatus,
            installState = if (realEsrganValidated) {
                "Graph and external weights installed in app-private storage; both SHA-256 checks passed."
            } else {
                "Files are bundled with LUMORA. App-private installation is confirmed when the model check succeeds."
            }
        )
        ModelDetailsCard(
            entry = ModelCatalog.bundledModels[1],
            icon = { Icon(Icons.Outlined.ImageSearch, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(25.dp)) },
            modelChecking = modelChecking,
            validated = segmentationValidated,
            statusText = segmentationStatus,
            installState = "TFLite file is bundled in the APK assets. The model check verifies its pinned SHA-256 before inference."
        )

        Button(
            onClick = onRunValidation,
            enabled = !modelChecking,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(if (modelChecking) "Checking both models…" else "Run model integrity and inference checks")
        }

        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f))) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Local processing and downloads", modifier = Modifier.padding(start = 9.dp), fontWeight = FontWeight.SemiBold)
                }
                Text(
                    "Both available models are included with the app. No model download is needed for these features, and no cloud inference or paid AI service is used. LUMORA does not start background downloads.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Any future large-model download must show its source, size, checksum and licence information and ask for your approval before downloading.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LumoraSectionHeader("Not installed", "Not available yet")
        CandidateRow("NAFNet", "Denoising/deblurring · weights, licence and Android runtime review required")
        CandidateRow("GFPGAN", "Face restoration · pretrained weights and redistribution terms not approved")
        CandidateRow("LaMa", "Object removal/inpainting · conversion, size and device performance not verified")

        Text(
            "Validated means the model passed its local integrity and synthetic-input inference check. It is not a guarantee of restoration or segmentation quality on every photograph.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun ModelDetailsCard(
    entry: ModelCatalogEntry,
    icon: @Composable () -> Unit,
    modelChecking: Boolean,
    validated: Boolean,
    statusText: String,
    installState: String
) {
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f))) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                icon()
                Column(Modifier.weight(1f).padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(entry.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(entry.release, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                LumoraStatusPill(
                    label = when { modelChecking -> "Testing"; validated -> "Validated"; else -> "Bundled" },
                    tone = when { modelChecking -> LumoraStatusTone.Working; validated -> LumoraStatusTone.Ready; else -> LumoraStatusTone.Caution }
                )
            }
            Text(entry.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            InfoLine("Package size", ModelCatalog.formatBytes(entry.totalAssetBytes))
            InfoLine("Storage state", installState)
            InfoLine("Runtime", entry.runtime)
            InfoLine("Precision / input", entry.precision)
            InfoLine("Compatibility", entry.compatibility)

            Text("Supported features", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            entry.supportedFeatures.forEach { feature ->
                Text("• $feature", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Text("Model files and SHA-256", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            entry.assets.forEach { asset ->
                Column(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background.copy(alpha = 0.48f), RoundedCornerShape(13.dp)).padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(asset.fileName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                    Text(
                        "${ModelCatalog.formatBytes(asset.sizeBytes)} · ${asset.sha256}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            InfoLine("Verified source", entry.source)
            InfoLine("Licence", entry.license)
            Text(
                if (modelChecking) "Running the on-device validation test…" else statusText,
                style = MaterialTheme.typography.bodySmall,
                color = if (validated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun CandidateRow(title: String, detail: String) {
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(16.dp)).padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LumoraStatusPill("Not installed", LumoraStatusTone.Quiet)
    }
}