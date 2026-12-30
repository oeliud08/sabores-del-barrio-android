package com.eliudsystems.saboresdelbarrio.negocios.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.eliudsystems.saboresdelbarrio.negocios.data.ImportedDishDraft
import com.eliudsystems.saboresdelbarrio.negocios.data.MenuImportResult
import com.eliudsystems.saboresdelbarrio.negocios.data.MenuOcrRecognizer
import com.eliudsystems.saboresdelbarrio.negocios.data.OwnerMenuItem
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandGreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandGreen2
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandOrange
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.DangerBg
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.DangerRed
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftAmberBg
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftAmberInk
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftGreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftGreenBorder
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftSand
import java.io.File

private enum class MenuImportStage {
    SELECT,
    READING,
    REVIEW,
    DONE,
}

@Composable
fun MenuImportScreen(
    existingItems: List<OwnerMenuItem>,
    isBusy: Boolean,
    onImport: (List<ImportedDishDraft>, (MenuImportResult?) -> Unit) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    var stage by remember { mutableStateOf(MenuImportStage.SELECT) }
    var selectedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var drafts by remember { mutableStateOf<List<ImportedDishDraft>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var importResult by remember { mutableStateOf<MenuImportResult?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5),
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedUris = (selectedUris + uris).distinct().take(5)
            errorMessage = null
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val uri = cameraUri
        if (success && uri != null) {
            selectedUris = (selectedUris + uri).distinct().take(5)
            errorMessage = null
        }
        cameraUri = null
    }

    LaunchedEffect(stage) {
        if (stage != MenuImportStage.READING) return@LaunchedEffect
        runCatching {
            MenuOcrRecognizer.recognize(context, selectedUris, existingItems)
        }.onSuccess { detected ->
            if (detected.isEmpty()) {
                errorMessage =
                    "No detectamos platillos con precio. Prueba una foto más cerca, derecha y con buena luz."
                stage = MenuImportStage.SELECT
            } else {
                drafts = detected
                errorMessage = null
                stage = MenuImportStage.REVIEW
            }
        }.onFailure { error ->
            errorMessage = error.message ?: "No se pudo leer la foto del menú."
            stage = MenuImportStage.SELECT
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onClose, enabled = !isBusy) {
                Text("← Volver", color = BrandOrange, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.weight(1f))
            Text(
                when (stage) {
                    MenuImportStage.SELECT -> "Paso 1 de 3"
                    MenuImportStage.READING -> "Paso 2 de 3"
                    MenuImportStage.REVIEW -> "Paso 3 de 3"
                    MenuImportStage.DONE -> "Listo"
                },
                color = MutedInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        when (stage) {
            MenuImportStage.SELECT -> {
                Text(
                    "Sube tu menú",
                    color = InkDark,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "Puedes agregar hasta 5 páginas. La foto se procesa en tu teléfono y nada se publica sin tu revisión.",
                    color = MutedInk,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                )

                errorMessage?.let { message ->
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(15.dp),
                        color = DangerBg,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            message,
                            color = DangerRed,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        val directory = File(context.cacheDir, "menu-import").apply {
                            mkdirs()
                        }
                        val file = File.createTempFile("menu-", ".jpg", directory)
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file,
                        )
                        cameraUri = uri
                        cameraLauncher.launch(uri)
                    },
                    enabled = selectedUris.size < 5,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Tomar foto del menú", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        galleryPicker.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly,
                            ),
                        )
                    },
                    enabled = selectedUris.size < 5,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, LineSand),
                    contentPadding = PaddingValues(vertical = 15.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "Elegir de galería",
                        color = InkDark,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                if (selectedUris.isNotEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    Text(
                        "${selectedUris.size} ${if (selectedUris.size == 1) "foto lista" else "fotos listas"}",
                        color = InkDark,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.height(9.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        items(selectedUris, key = { it.toString() }) { uri ->
                            Box {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Página del menú",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 92.dp, height = 118.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(SoftSand),
                                )
                                TextButton(
                                    onClick = {
                                        selectedUris = selectedUris.filterNot { it == uri }
                                    },
                                    modifier = Modifier.align(Alignment.TopEnd),
                                ) {
                                    Text("×", color = DangerRed, fontSize = 22.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(17.dp),
                    color = SoftGreen,
                    border = BorderStroke(1.dp, SoftGreenBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(15.dp)) {
                        Text(
                            "Para leerlo mejor",
                            color = BrandGreen,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            "• Buena luz y foto derecha.\n• Que se vean nombres y precios.\n• Una página por foto.",
                            color = BrandGreen2,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                        )
                    }
                }

                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { stage = MenuImportStage.READING },
                    enabled = selectedUris.isNotEmpty(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen2),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        if (selectedUris.size == 1) {
                            "Leer esta foto"
                        } else {
                            "Leer ${selectedUris.size} fotos"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            MenuImportStage.READING -> {
                Spacer(Modifier.weight(1f))
                CircularProgressIndicator(
                    color = BrandOrange,
                    modifier = Modifier
                        .size(54.dp)
                        .align(Alignment.CenterHorizontally),
                )
                Spacer(Modifier.height(22.dp))
                Text(
                    "Leyendo tu menú…",
                    color = InkDark,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Estamos separando platillos, descripciones y precios.\nNada se publica todavía.",
                    color = MutedInk,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.weight(1f))
            }

            MenuImportStage.REVIEW -> {
                val selectedCount = drafts.count { it.selected }
                Text(
                    "Revisa antes de guardar",
                    color = InkDark,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 32.sp,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "Corrige nombres y precios. Solo se importará lo marcado; tu menú actual no se borra.",
                    color = MutedInk,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                ) {
                    itemsIndexed(drafts, key = { _, draft -> draft.id }) { index, draft ->
                        Surface(
                            shape = RoundedCornerShape(17.dp),
                            color = if (draft.warning != null) SoftAmberBg else CardWhite,
                            border = BorderStroke(1.dp, LineSand),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = draft.selected,
                                        onCheckedChange = { checked ->
                                            drafts = drafts.mapIndexed { itemIndex, item ->
                                                if (itemIndex == index) {
                                                    item.copy(selected = checked)
                                                } else {
                                                    item
                                                }
                                            }
                                        },
                                    )
                                    OutlinedTextField(
                                        value = draft.name,
                                        onValueChange = { value ->
                                            drafts = drafts.mapIndexed { itemIndex, item ->
                                                if (itemIndex == index) {
                                                    item.copy(name = value.take(100))
                                                } else {
                                                    item
                                                }
                                            }
                                        },
                                        label = { Text("Platillo") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BrandOrange,
                                            unfocusedBorderColor = LineSand,
                                            focusedContainerColor = CardWhite,
                                            unfocusedContainerColor = CardWhite,
                                        ),
                                    )
                                    Spacer(Modifier.size(8.dp))
                                    OutlinedTextField(
                                        value = draft.priceText,
                                        onValueChange = { value ->
                                            drafts = drafts.mapIndexed { itemIndex, item ->
                                                if (itemIndex == index) {
                                                    item.copy(
                                                        priceText = value.filter {
                                                            it.isDigit() || it == '.' || it == ','
                                                        },
                                                    )
                                                } else {
                                                    item
                                                }
                                            }
                                        },
                                        label = { Text("Precio") },
                                        prefix = { Text("$") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                        ),
                                        modifier = Modifier.size(width = 96.dp, height = 64.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BrandOrange,
                                            unfocusedBorderColor = LineSand,
                                            focusedContainerColor = CardWhite,
                                            unfocusedContainerColor = CardWhite,
                                        ),
                                    )
                                }
                                if (draft.description.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = draft.description,
                                        onValueChange = { value ->
                                            drafts = drafts.mapIndexed { itemIndex, item ->
                                                if (itemIndex == index) {
                                                    item.copy(description = value.take(120))
                                                } else {
                                                    item
                                                }
                                            }
                                        },
                                        label = { Text("Descripción") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BrandOrange,
                                            unfocusedBorderColor = LineSand,
                                            focusedContainerColor = CardWhite,
                                            unfocusedContainerColor = CardWhite,
                                        ),
                                    )
                                }
                                draft.warning?.let { warning ->
                                    Spacer(Modifier.height(7.dp))
                                    Text(
                                        warning,
                                        color = SoftAmberInk,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(start = 48.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    "$selectedCount de ${drafts.size} platillos seleccionados",
                    color = MutedInk,
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        onImport(drafts) { result ->
                            if (result != null) {
                                importResult = result
                                stage = MenuImportStage.DONE
                            }
                        }
                    },
                    enabled = selectedCount > 0 && !isBusy,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = CardWhite,
                            modifier = Modifier.size(22.dp),
                        )
                    } else {
                        Text(
                            "Importar $selectedCount platillos",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            MenuImportStage.DONE -> {
                val result = importResult
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(SoftGreen)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("✓", color = BrandGreen2, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    "${result?.createdCount ?: 0} platillos importados",
                    color = InkDark,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    buildString {
                        append("Ya aparecen en Mi menú y en la app Cliente.")
                        if ((result?.skippedCount ?: 0) > 0) {
                            append("\n${result?.skippedCount} duplicados no se agregaron.")
                        }
                    },
                    color = MutedInk,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(20.dp))
                Surface(
                    shape = RoundedCornerShape(17.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, LineSand),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(15.dp)) {
                        Text(
                            "Siguiente paso recomendado",
                            color = InkDark,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Agrega una foto a tus platillos más vendidos tocando cada platillo en Mi menú.",
                            color = MutedInk,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = onClose,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen2),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Ver mi menú", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
