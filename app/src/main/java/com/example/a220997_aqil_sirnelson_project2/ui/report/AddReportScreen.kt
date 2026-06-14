package com.example.a220997_aqil_sirnelson_project2.ui.report

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.* // This provides access to 'getValue' and 'setValue'
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Crucial imports for the "by" delegate to work
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.a220997_aqil_sirnelson_project2.R
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import android.graphics.BitmapFactory
import java.io.File

@SuppressLint("ResourceType")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class) // Required for ExposedDropdownMenuBox
@Composable
fun ReportForm(
    modifier: Modifier = Modifier,
    initialSubject: String = "",
    initialCategory: String = "Select Category",
    initialLocation: String = "",
    initialDescription: String = "",
    initialEvidenceImage: String? = null,
    title: String = "Submit New Report",
    submitButtonText: Int = R.string.submit,
    onCancelButtonClicked: () -> Unit = {},
    onSubmitButtonClicked: (String, String, String, String, Bitmap?) -> Unit = { _, _, _, _, _ -> },
) {
    // State for form fields
    var subject by remember { mutableStateOf(initialSubject) }
    var location by remember { mutableStateOf(initialLocation) }
    var description by remember { mutableStateOf(initialDescription) }
    var category by remember { mutableStateOf(initialCategory) }
    var isExpanded by remember { mutableStateOf(false) }
    var evidenceBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(initialEvidenceImage) {
        if (initialEvidenceImage != null && evidenceBitmap == null) {
            val file = File(initialEvidenceImage)
            if (file.exists()) {
                evidenceBitmap = BitmapFactory.decodeFile(file.absolutePath)
            }
        }
    }

    val cameraPermissionState = rememberPermissionState(
        android.Manifest.permission.CAMERA
    )

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        evidenceBitmap = bitmap
    }

    val categories = listOf("Pothole", "Street Light", "Drainage", "Others")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        // Subject Field - FIXED
        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it }, // Directly assign the input 'it'
            label = { Text("Subject") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Category Dropdown
        ExposedDropdownMenuBox(
            expanded = isExpanded,
            onExpandedChange = { isExpanded = !isExpanded }
        ) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Category") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = isExpanded,
                onDismissRequest = { isExpanded = false }
            ) {
                categories.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            category = item
                            isExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = location,
            onValueChange = { location = it }, // Directly assign the input 'it'
            label = { Text("Location") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Description Field
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description of issue") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            maxLines = 5
        )

        // Evidence section
        Text(
            text = "Evidence",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                .clickable {
                    if (cameraPermissionState.status.isGranted) {
                        takePictureLauncher.launch(null)
                    } else {
                        cameraPermissionState.launchPermissionRequest()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (evidenceBitmap != null) {
                Image(
                    bitmap = evidenceBitmap!!.asImageBitmap(),
                    contentDescription = "Evidence Thumbnail",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Take Photo",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "Click to take photo",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = onCancelButtonClicked,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer, // Background color
                    contentColor = MaterialTheme.colorScheme.onErrorContainer, // Text/Icon color
                )
            ) {
                Text(stringResource(R.string.cancel))
            }
            // Submit Button
            Button(
                onClick = { onSubmitButtonClicked(subject, category, description, location, evidenceBitmap) },
                modifier = Modifier
                    .weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary, // Background color
                    contentColor = MaterialTheme.colorScheme.onPrimary   // Text/Icon color
                ),
                enabled = subject.isNotBlank() &&
                        description.isNotBlank() &&
                        category != "Select Category"
            ) {
                Spacer(Modifier.width(8.dp))
                Text(stringResource(submitButtonText))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ReportFormPreview() {
    // You can wrap this in your AppTheme if you have one
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        ReportForm(

        )
    }
}
