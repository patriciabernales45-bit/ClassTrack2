
package com.example.classtrack

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.Text as MlKitText
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/**
 * One recognized line of text and its normalized position.
 *
 * Coordinates range from 0.0 to 1.0:
 * left/top = upper-left corner
 * right/bottom = lower-right corner
 */
data class OcrTextItem(
    val text: String,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

/**
 * OCR result containing all recognized lines and image dimensions.
 */
data class TimetableOcrResult(
    val imageWidth: Int,
    val imageHeight: Int,
    val lines: List<OcrTextItem>,
    val fullText: String
)

@Composable
fun ClassImageScanner(
    modifier: Modifier = Modifier,
    onScanComplete: (TimetableOcrResult) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current

    val recognizer = remember {
        TextRecognition.getClient(
            TextRecognizerOptions.DEFAULT_OPTIONS
        )
    }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        if (uri != null) {
            try {
                val image = InputImage.fromFilePath(context, uri)

                recognizer.process(image)
                    .addOnSuccessListener { result ->

                        val detectedLines = mutableListOf<OcrTextItem>()

                        result.textBlocks.forEach { block ->
                            block.lines.forEach { line ->

                                val bounds = line.boundingBox

                                if (bounds != null && line.text.isNotBlank()) {
                                    detectedLines.add(
                                        OcrTextItem(
                                            text = line.text.trim(),
                                            left = (bounds.left.toFloat() /
                                                    image.width).coerceIn(0f, 1f),
                                            top = (bounds.top.toFloat() /
                                                    image.height).coerceIn(0f, 1f),
                                            right = (bounds.right.toFloat() /
                                                    image.width).coerceIn(0f, 1f),
                                            bottom = (bounds.bottom.toFloat() /
                                                    image.height).coerceIn(0f, 1f)
                                        )
                                    )
                                }
                            }
                        }

                        onScanComplete(
                            TimetableOcrResult(
                                imageWidth = image.width,
                                imageHeight = image.height,
                                lines = detectedLines,
                                fullText = result.text
                            )
                        )
                    }
                    .addOnFailureListener { error ->
                        onError(
                            error.message
                                ?: "Could not recognize text in this image."
                        )
                    }

            } catch (e: Exception) {
                onError(
                    e.message ?: "Unable to open the selected image."
                )
            }
        }
    }

    Button(
        onClick = {
            picker.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        },
        modifier = modifier.fillMaxWidth()
    ) {
        Text("📷 Scan Schedule from Image")
    }
}
