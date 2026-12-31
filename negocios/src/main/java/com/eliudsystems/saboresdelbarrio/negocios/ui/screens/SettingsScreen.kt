package com.eliudsystems.saboresdelbarrio.negocios.ui.screens
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandGreen2
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandOrange
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftOrangeBg
import androidx.compose.ui.platform.LocalContext
import com.eliudsystems.saboresdelbarrio.negocios.data.NotificationPreferencesStorage
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.eliudsystems.saboresdelbarrio.negocios.data.NotificationPreferences
import com.eliudsystems.saboresdelbarrio.negocios.notifications.OrderNotificationManager

// N7 · Settings. Por ahora contiene únicamente Notificaciones.
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val storage = remember { NotificationPreferencesStorage(context) }
    val initialPreferences = remember { storage.load() }
    var newOrdersEnabled by remember {
        mutableStateOf(initialPreferences.newOrdersEnabled)
    }
    var soundEnabled by remember {
        mutableStateOf(initialPreferences.soundEnabled)
    }
    var vibrationEnabled by remember {
        mutableStateOf(initialPreferences.vibrationEnabled)
    }
    var showDetailsEnabled by remember {
        mutableStateOf(initialPreferences.showDetailsEnabled)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Settings",
            color = InkDark,
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = "Configuración de Sabores Negocios en este teléfono.",
            color = MutedInk,
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(19.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, LineSand),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(SoftOrangeBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Notificaciones",
                            color = InkDark,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Avisos de pedidos nuevos",
                            color = MutedInk,
                            fontSize = 13.sp,
                        )
                    }
                }

                HorizontalDivider(
                    color = LineSand,
                    modifier = Modifier.padding(vertical = 14.dp),
                )

                NotificationSettingRow(
                    icon = Icons.Default.Notifications,
                    title = "Pedidos nuevos",
                    description = "Avisar aunque la app esté cerrada.",
                    checked = newOrdersEnabled,
                    enabled = true,
                    onCheckedChange = {
                        newOrdersEnabled = it
                        storage.setNewOrdersEnabled(it)
                    },
                )

                NotificationSettingRow(
                    icon = Icons.Default.VolumeUp,
                    title = "Sonido",
                    description = "Usar el sonido del teléfono.",
                    checked = soundEnabled,
                    enabled = newOrdersEnabled,
                    onCheckedChange = {
                        soundEnabled = it
                        storage.setSoundEnabled(it)
                    },
                )

                NotificationSettingRow(
                    icon = Icons.Default.Vibration,
                    title = "Vibración",
                    description = "Vibrar al recibir un pedido.",
                    checked = vibrationEnabled,
                    enabled = newOrdersEnabled,
                    onCheckedChange = {
                        vibrationEnabled = it
                        storage.setVibrationEnabled(it)
                    },
                )

                NotificationSettingRow(
                    icon = Icons.Default.Visibility,
                    title = "Mostrar cliente y total",
                    description = "Si se apaga, solo dirá “Tienes un pedido nuevo”.",
                    checked = showDetailsEnabled,
                    enabled = newOrdersEnabled,
                    onCheckedChange = {
                        showDetailsEnabled = it
                        storage.setShowDetailsEnabled(it)
                    },
                )

                var testMessage by remember { mutableStateOf<String?>(null) }

                fun currentPreferences() = NotificationPreferences(
                    newOrdersEnabled = newOrdersEnabled,
                    soundEnabled = soundEnabled,
                    vibrationEnabled = vibrationEnabled,
                    showDetailsEnabled = showDetailsEnabled,
                )

                fun sendTestNotification() {
                    val sent = OrderNotificationManager.showTestNotification(
                        context = context,
                        preferences = currentPreferences(),
                    )
                    testMessage = if (sent) {
                        "Notificación de prueba enviada."
                    } else {
                        "No se pudo enviar. Revisa el permiso de notificaciones."
                    }
                }

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                ) { granted ->
                    if (granted) {
                        sendTestNotification()
                    } else {
                        testMessage =
                            "Permiso denegado. Actívalo en los ajustes del teléfono para recibir pedidos."
                    }
                }

                OutlinedButton(
                    onClick = {
                        val hasPermission =
                            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS,
                                    ) == PackageManager.PERMISSION_GRANTED

                        if (hasPermission) {
                            sendTestNotification()
                        } else {
                            notificationPermissionLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        }
                    },
                    enabled = newOrdersEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                ) {
                    Text("Enviar notificación de prueba")
                }

                testMessage?.let { message ->
                    Text(
                        text = message,
                        color = MutedInk,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }

        Text(
            text = "Por ahora, Settings contiene únicamente Notificaciones.",
            color = MutedInk,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        )
    }
}

@Composable
private fun NotificationSettingRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) BrandGreen2 else MutedInk,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = InkDark,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = description,
                color = MutedInk,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CardWhite,
                checkedTrackColor = BrandGreen2,
            ),
        )
    }
}