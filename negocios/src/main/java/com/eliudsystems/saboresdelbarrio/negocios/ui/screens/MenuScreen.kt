package com.eliudsystems.saboresdelbarrio.negocios.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.eliudsystems.saboresdelbarrio.negocios.data.OwnerMenuItem
import com.eliudsystems.saboresdelbarrio.negocios.ui.NegociosUiState
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandOrange
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.DangerRed
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftSand
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.WhatsAppGreen

// N4 · Mi menú (marcar agotado en un toque, editar/eliminar platillos y agregar nuevos).
@Composable
fun MenuScreen(
    state: NegociosUiState,
    onToggleSoldOut: (OwnerMenuItem) -> Unit,
    onAddDish: (name: String, description: String, priceText: String, isDailySpecial: Boolean) -> Unit,
    onUpdateDish: (OwnerMenuItem, String, String, String, Boolean, Boolean) -> Unit,
    onDeleteDish: (OwnerMenuItem) -> Unit,
) {
    val restaurant = state.restaurant
    var newName by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }
    var newPrice by remember { mutableStateOf("") }
    var newDaily by remember { mutableStateOf(false) }
    var editingDish by remember { mutableStateOf<OwnerMenuItem?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column {
                Text("Mi menú", color = InkDark, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Apaga lo que se acabó: en la app Cliente se marca como AGOTADO al instante. Toca un platillo para editarlo.",
                    color = MutedInk,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                )
            }
        }

        val items = restaurant?.menuItems.orEmpty()
        if (items.isEmpty()) {
            item {
                Text(
                    "Todavía no tienes platillos. Agrega el primero abajo.",
                    color = MutedInk,
                    fontSize = 13.5.sp,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
        } else {
            items(items, key = { it.id }) { item ->
                OwnerDishRow(
                    item = item,
                    onClick = { editingDish = item },
                    onToggleSoldOut = { onToggleSoldOut(item) },
                )
            }
        }

        item {
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, LineSand),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    Text(
                        "Agregar platillo",
                        color = InkDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    BizInputField("Nombre", newName, "Ej. Taco de suadero", onValueChange = { newName = it })
                    BizInputField(
                        "Descripción (opcional, máx. 120)",
                        newDesc,
                        "Ingredientes o porción",
                        onValueChange = { newDesc = it.take(120) },
                    )
                    BizInputField(
                        "Precio ($)",
                        newPrice,
                        "25",
                        keyboardType = KeyboardType.Decimal,
                        onValueChange = { newPrice = it },
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = newDaily, onCheckedChange = { newDaily = it })
                        Text("Marcar como menú del día", color = InkDark, fontSize = 13.5.sp)
                    }
                    Button(
                        onClick = {
                            onAddDish(newName, newDesc, newPrice, newDaily)
                            if (newName.isNotBlank() && newPrice.isNotBlank()) {
                                newName = ""
                                newDesc = ""
                                newPrice = ""
                                newDaily = false
                            }
                        },
                        enabled = !state.isBusy,
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("+ Agregar al menú", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }

    editingDish?.let { dish ->
        EditDishDialog(
            item = dish,
            onDismiss = { editingDish = null },
            onSave = { name, desc, price, daily, soldOut ->
                onUpdateDish(dish, name, desc, price, daily, soldOut)
                editingDish = null
            },
            onDelete = {
                onDeleteDish(dish)
                editingDish = null
            },
        )
    }
}

@Composable
private fun OwnerDishRow(
    item: OwnerMenuItem,
    onClick: () -> Unit,
    onToggleSoldOut: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, LineSand),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (item.imageUrl != null) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(SoftSand),
                )
            } else {
                Box(
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(SoftSand),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("🍽️", fontSize = 22.sp)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, color = InkDark, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold)
                val priceStr = if (item.price % 1.0 == 0.0) "$${item.price.toInt()}" else "$${String.format("%.2f", item.price)}"
                Text(
                    text = "$priceStr · ${if (item.isSoldOut) "Agotado hoy" else "Disponible"}",
                    color = if (item.isSoldOut) DangerRed else MutedInk,
                    fontSize = 12.5.sp,
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Switch(
                    checked = !item.isSoldOut,
                    onCheckedChange = { onToggleSoldOut() },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = WhatsAppGreen,
                        checkedThumbColor = CardWhite,
                        uncheckedTrackColor = Color(0xFFCFD6CF),
                        uncheckedThumbColor = CardWhite,
                    ),
                )
                Text(
                    text = if (item.isSoldOut) "AGOTADO" else "HAY",
                    color = MutedInk,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
private fun EditDishDialog(
    item: OwnerMenuItem,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Boolean, Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    var name by remember { mutableStateOf(item.name) }
    var desc by remember { mutableStateOf(item.description) }
    var price by remember {
        mutableStateOf(if (item.price % 1.0 == 0.0) item.price.toInt().toString() else item.price.toString())
    }
    var daily by remember { mutableStateOf(item.isDailySpecial) }
    var soldOut by remember { mutableStateOf(item.isSoldOut) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text("Editar platillo", color = InkDark, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BizInputField("Nombre", name, "Nombre", onValueChange = { name = it })
                BizInputField("Descripción", desc, "Opcional", onValueChange = { desc = it.take(120) })
                BizInputField("Precio ($)", price, "0", keyboardType = KeyboardType.Decimal, onValueChange = { price = it })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = daily, onCheckedChange = { daily = it })
                    Text("Menú del día", fontSize = 13.sp, color = InkDark)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = soldOut, onCheckedChange = { soldOut = it })
                    Text("Agotado hoy", fontSize = 13.sp, color = InkDark)
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DangerRed),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Eliminar platillo", color = DangerRed, fontWeight = FontWeight.ExtraBold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, desc, price, daily, soldOut) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
            ) {
                Text("Guardar", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = MutedInk) }
        },
    )
}
