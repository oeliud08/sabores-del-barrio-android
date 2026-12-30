package com.eliudsystems.saboresdelbarrio.negocios.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eliudsystems.saboresdelbarrio.negocios.ui.NegociosUiState
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandGreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandGreen2
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandOrange
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandOrange2
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.DangerBg
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.DangerRed
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.MintText
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftGreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftGreenBorder

// N1 · Iniciar sesión (exacto al prototipo UI/UX Negocios)
@Composable
fun LoginScreen(
    state: NegociosUiState,
    onLogin: (String, String) -> Unit,
    onResendVerification: (String) -> Unit,
    onRequestPasswordReset: (String) -> Unit,
    onGoToRegister: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState()),
    ) {
        BizAuthHero(
            title = "Tu negocio,\nsin comisiones.",
            subtitle = "Recibe pedidos por WhatsApp de tus vecinos. Tú te quedas con el 100% de cada venta.",
        )

        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 22.dp)) {
            if (state.authNotice != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SoftGreen,
                    border = BorderStroke(1.dp, SoftGreenBorder),
                ) {
                    Text(
                        text = state.authNotice,
                        color = BrandGreen,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(14.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
            }

            if (state.authError != null) {
                ErrorBanner(message = state.authError)
                if (state.unverifiedEmail != null) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onResendVerification(state.unverifiedEmail) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BrandGreen2),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            "Reenviar enlace de confirmación",
                            color = BrandGreen2,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            BizInputField(
                label = "Correo del negocio",
                value = email,
                placeholder = "tunegocio@correo.com",
                keyboardType = KeyboardType.Email,
                onValueChange = { email = it },
            )
            Spacer(Modifier.height(13.dp))
            BizInputField(
                label = "Contraseña",
                value = password,
                placeholder = "Tu contraseña",
                isPassword = true,
                onValueChange = { password = it },
            )
            TextButton(
                onClick = { onRequestPasswordReset(email) },
                enabled = !state.isBusy,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(
                    "¿Olvidaste tu contraseña?",
                    color = BrandOrange,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { onLogin(email, password) },
                enabled = !state.isBusy,
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (state.isBusy) {
                    CircularProgressIndicator(
                        color = CardWhite,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Text("Entrar a mi panel", fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = LineSand)
            Spacer(Modifier.height(16.dp))

            Text(
                text = "¿Tu negocio aún no está en Sabores?",
                color = MutedInk,
                fontSize = 13.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onGoToRegister,
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.5.dp, LineSand),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Crear cuenta gratis", color = InkDark, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

// N2 · Registro del negocio
@Composable
fun RegisterScreen(
    state: NegociosUiState,
    onRegister: (String, String, String) -> Unit,
    onGoToLogin: () -> Unit,
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState()),
    ) {
        BizAuthHero(
            title = "Suma tu negocio\nen 1 minuto.",
            subtitle = "Deja de hacer spam en los grupos de vecinos. Tu menú vive en un solo lugar.",
        )

        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SoftGreen)
                    .border(1.dp, SoftGreenBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("🎉", fontSize = 20.sp)
                Column {
                    Text(
                        "Totalmente gratis, sin comisión",
                        color = Color(0xFF14532D),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        "Nos sostenemos con donaciones voluntarias para que la comunidad crezca.",
                        color = Color(0xFF14532D),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (state.registerSuccessMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SoftGreen)
                        .border(1.dp, SoftGreenBorder, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                ) {
                    Text(
                        text = state.registerSuccessMessage,
                        color = Color(0xFF14532D),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(14.dp))
            }

            if (state.authNotice != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SoftGreen,
                    border = BorderStroke(1.dp, SoftGreenBorder),
                ) {
                    Text(
                        text = state.authNotice,
                        color = BrandGreen,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(14.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
            }

            if (state.authError != null) {
                ErrorBanner(message = state.authError)
                Spacer(Modifier.height(14.dp))
            }

            BizInputField(
                label = "Usuario (sin espacios)",
                value = username,
                placeholder = "Ej. tacoselguero",
                onValueChange = { username = it.replace(" ", "") },
            )
            Spacer(Modifier.height(13.dp))
            BizInputField(
                label = "Correo",
                value = email,
                placeholder = "tunegocio@correo.com",
                keyboardType = KeyboardType.Email,
                onValueChange = { email = it },
            )
            Spacer(Modifier.height(13.dp))
            BizInputField(
                label = "Crea una contraseña",
                value = password,
                placeholder = "Mínimo 8 caracteres",
                isPassword = true,
                onValueChange = { password = it },
            )
            Spacer(Modifier.height(18.dp))

            Button(
                onClick = { onRegister(username, email, password) },
                enabled = !state.isBusy,
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (state.isBusy) {
                    CircularProgressIndicator(
                        color = CardWhite,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Text("Crear mi cuenta gratis", fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onGoToLogin,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    "Ya tengo cuenta, entrar",
                    color = BrandGreen2,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
private fun BizAuthHero(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
            .background(BrandGreen),
    ) {
        Box(
            modifier = Modifier
                .size(190.dp)
                .align(Alignment.TopEnd)
                .offset(x = 60.dp, y = (-60).dp)
                .clip(CircleShape)
                .background(BrandOrange.copy(alpha = 0.25f)),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(top = 24.dp, bottom = 28.dp),
        ) {
            Text(
                text = "SABORES",
                color = CardWhite,
                fontSize = 25.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 23.sp,
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = CardWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)) {
                        append("del ")
                    }
                    withStyle(SpanStyle(color = BrandOrange2, fontSize = 25.sp, fontWeight = FontWeight.Black)) {
                        append("BARRIO")
                    }
                },
                lineHeight = 23.sp,
            )
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(BrandOrange)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "NEGOCIOS",
                    color = CardWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                color = CardWhite,
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 31.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = subtitle,
                color = MintText,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
            )
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DangerBg)
            .padding(13.dp),
    ) {
        Text(
            text = message,
            color = DangerRed,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun BizInputField(
    label: String,
    value: String,
    placeholder: String,
    isPassword: Boolean = false,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = InkDark,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = MutedInk.copy(alpha = 0.7f)) },
            singleLine = singleLine,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else keyboardType),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedBorderColor = BrandGreen2,
                unfocusedBorderColor = LineSand,
                focusedTextColor = InkDark,
                unfocusedTextColor = InkDark,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BizTimeField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by remember { mutableStateOf(false) }
    val parts = value.split(":")
    val initialHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 10
    val initialMinute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
    val timeState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true,
    )

    Column(modifier = modifier) {
        Text(
            text = label,
            color = InkDark,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(6.dp))
        OutlinedButton(
            onClick = { showPicker = true },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, LineSand),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = CardWhite,
                contentColor = InkDark,
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 17.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = value.ifBlank { "Seleccionar" },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Text("◷", color = BrandGreen2, fontSize = 20.sp)
        }
    }

    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text(label) },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onValueChange(
                            "%02d:%02d".format(timeState.hour, timeState.minute),
                        )
                        showPicker = false
                    },
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Cancelar")
                }
            },
        )
    }
}


val BizDayOptions = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
val BizDeliveryOptions = listOf(
    "Gratis en la colonia",
    "Entrega a domicilio",
    "Recoger en tienda",
)
val BizPaymentOptions = listOf("Efectivo", "Tarjeta", "Transferencia")

fun normalizeBizDelivery(value: String): String {
    val selected = mutableListOf<String>()
    if (value.contains("Gratis", ignoreCase = true)) {
        selected += "Gratis en la colonia"
    }
    if (
        value.contains("domicilio", ignoreCase = true) ||
        value.contains("Entrega", ignoreCase = true)
    ) {
        selected += "Entrega a domicilio"
    }
    if (
        value.contains("Recoger", ignoreCase = true) ||
        value.contains("presencial", ignoreCase = true)
    ) {
        selected += "Recoger en tienda"
    }
    return selected.joinToString(", ")
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BizOptionSelector(
    label: String,
    options: List<String>,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = options.filter { value.contains(it) }

    Column(modifier = modifier) {
        Text(
            text = label,
            color = InkDark,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                val isSelected = option in selected
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        val updated = if (isSelected) {
                            selected - option
                        } else {
                            options.filter { it in selected || it == option }
                        }
                        onValueChange(updated.joinToString(", "))
                    },
                    label = {
                        Text(
                            text = if (isSelected) "✓ $option" else option,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CardWhite,
                        labelColor = InkDark,
                        selectedContainerColor = BrandGreen2,
                        selectedLabelColor = CardWhite,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = LineSand,
                        selectedBorderColor = BrandGreen2,
                    ),
                )
            }
        }
        if (selected.isEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Marca al menos una opción.",
                color = DangerRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
