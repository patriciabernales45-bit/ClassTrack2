
package com.example.classtrack

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

@Composable
fun ClassImageScanner(
    modifier: Modifier = Modifier,
    onTextRecognized: (String) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val image = InputImage.fromFilePath(context, uri)
                val recognizer = TextRecognition.getClient(
                    TextRecognizerOptions.DEFAULT_OPTIONS
                )

                recognizer.process(image)
                    .addOnSuccessListener { result ->
                        onTextRecognized(result.text)
                        recognizer.close()
                    }
                    .addOnFailureListener { error ->
                        onError(
                            error.message ?: "Could not read the image."
                        )
                        recognizer.close()
                    }
            } catch (e: Exception) {
                onError(e.message ?: "Unable to open the selected image.")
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
