package com.example.lab9bluromatic

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.lab9bluromatic.ui.theme.Lab9BluromaticTheme

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private val viewModel: BlurViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Lab9BluromaticTheme {
                val context = LocalContext.current
                val resultUriString by viewModel.resultUri.collectAsState()
                var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
                var selectedBlur by remember { mutableStateOf(1) }

                val pickImageLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent(),
                    onResult = { uri -> pickedImageUri = uri }
                )

                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(title = { Text("Blur-O-Matic") })
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        val uriToUse: Uri = pickedImageUri ?: Uri.parse(
                            "android.resource://${context.packageName}/${R.drawable.android_cupcake}"
                        )

                        Text("Original Image:")
                        Spacer(Modifier.height(8.dp))
                        Image(
                            painter = rememberAsyncImagePainter(uriToUse),
                            contentDescription = "Original image",
                            modifier = Modifier.size(220.dp)
                        )

                        Spacer(Modifier.height(16.dp))


                        Text("Select Blur Level:")
                        Spacer(Modifier.height(8.dp))
                        RadioButtonRow(selected = selectedBlur) { selectedBlur = it }

                        Spacer(Modifier.height(12.dp))


                        Button(onClick = { pickImageLauncher.launch("image/*") }) {
                            Text("Choose Image")
                        }

                        Spacer(Modifier.height(8.dp))


                        Button(onClick = {
                            viewModel.startBlur(context, uriToUse, selectedBlur)
                        }) {
                            Text("Start Blur")
                        }

                        Spacer(Modifier.height(24.dp))


                        resultUriString?.let { uriStr ->
                            Text("Blurred Image:")
                            Spacer(Modifier.height(8.dp))
                            Image(
                                painter = rememberAsyncImagePainter(uriStr),
                                contentDescription = "Blurred image",
                                modifier = Modifier.size(220.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RadioButtonRow(selected: Int, onSelect: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(1, 2, 3).forEach { level ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selected == level, onClick = { onSelect(level) })
                Text("Level $level")
            }
        }
    }
}
