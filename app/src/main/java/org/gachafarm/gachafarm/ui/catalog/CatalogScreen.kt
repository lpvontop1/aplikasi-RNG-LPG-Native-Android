package org.gachafarm.gachafarm.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.gachafarm.gachafarm.ui.theme.BgColor
import org.gachafarm.gachafarm.ui.theme.BgMidColor
import org.gachafarm.gachafarm.ui.theme.BorderColor
import org.gachafarm.gachafarm.ui.theme.CellDarkColor
import org.gachafarm.gachafarm.ui.theme.GreenColor
import org.gachafarm.gachafarm.ui.theme.LabelColor
import org.gachafarm.gachafarm.ui.theme.MonoFontFamily
import org.gachafarm.gachafarm.ui.theme.MutedColor
import org.gachafarm.gachafarm.ui.theme.RedColor
import org.gachafarm.gachafarm.ui.theme.TextColor

/**
 * Screen untuk tab Katalog — editor tanaman & mutasi.
 *
 * ⚡ PERFORMANCE FIX: Menggunakan LazyColumn (virtualisasi) daripada
 * Column + verticalScroll. Hanya item yang visible di-render.
 *
 * Sebelumnya: 110 plants × 7 fields = 770 OutlinedTextField di-render sekaligus → FREEZE
 * Sekarang: hanya ~5-8 card yang visible di-render pada satu waktu → smooth 60 FPS
 */
@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel = viewModel(),
    onSaveSuccess: () -> Unit = {},
    onResetSuccess: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Trigger callback saat save/reset berhasil
    LaunchedEffect(state.onSaveSuccess) {
        if (state.onSaveSuccess) {
            onSaveSuccess()
            viewModel.clearInfo()
        }
    }
    LaunchedEffect(state.onResetSuccess) {
        if (state.onResetSuccess) {
            onResetSuccess()
            viewModel.clearInfo()
        }
    }

    // Error dialog
    if (state.errorMessage != null) {
        val msg = state.errorMessage!!
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Error", color = TextColor, fontFamily = MonoFontFamily) },
            text = { Text(msg, color = TextColor, fontFamily = MonoFontFamily, fontSize = 12.sp) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK", color = GreenColor)
                }
            },
            containerColor = BgMidColor,
        )
    }

    // Info dialog
    if (state.infoMessage != null) {
        val msg = state.infoMessage!!
        AlertDialog(
            onDismissRequest = { viewModel.clearInfo() },
            title = { Text("Info", color = TextColor, fontFamily = MonoFontFamily) },
            text = { Text(msg, color = TextColor, fontFamily = MonoFontFamily, fontSize = 12.sp) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearInfo() }) {
                    Text("OK", color = GreenColor)
                }
            },
            containerColor = BgMidColor,
        )
    }

    // ⚡ LazyColumn: hanya render item yang visible di layar
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // ═══ Header ═══
        item(key = "header") {
            Column {
                Text(
                    text = "KATALOG EDITOR",
                    color = TextColor,
                    fontFamily = MonoFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Edit data tanaman & chance mutasi. Klik Simpan untuk apply.",
                    color = MutedColor,
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                )
            }
        }

        // ═══ Plants section header ═══
        item(key = "plants_header") {
            Text(
                text = "TANAMAN (${state.plantEdits.size})",
                color = LabelColor,
                fontFamily = MonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        // ═══ Plants editors — LAZY (virtualized) ═══
        itemsIndexed(
            items = state.plantEdits,
            key = { index, plant -> "plant_${plant.category}_$index" },
        ) { plantIndex, plant ->
            PlantEditCard(
                plant = plant,
                onFieldChange = { fieldIndex, newValue ->
                    viewModel.updatePlantField(plantIndex, fieldIndex, newValue)
                }
            )
        }

        // ═══ Mutasi section header ═══
        item(key = "mutasi_header") {
            Text(
                text = "MUTASI (${state.mutasiEdits.size})",
                color = LabelColor,
                fontFamily = MonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        // ═══ Mutasi editors — LAZY (virtualized) ═══
        itemsIndexed(
            items = state.mutasiEdits,
            key = { index, mutasi -> "mutasi_${mutasi.name}_$index" },
        ) { mutasiIndex, mutasi ->
            MutasiEditCard(
                mutasi = mutasi,
                onChanceChange = { viewModel.updateMutasiChance(mutasiIndex, it) },
                onMultChange = { viewModel.updateMutasiMult(mutasiIndex, it) },
            )
        }

        // ═══ Action buttons (sticky at bottom of list) ═══
        item(key = "actions") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { viewModel.saveAllEdits() },
                    modifier = Modifier.weight(1f).height(48.dp),
                    enabled = !state.isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenColor,
                        contentColor = BgColor,
                        disabledContainerColor = MutedColor,
                    ),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.width(20.dp).height(20.dp),
                            color = BgColor,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("SIMPAN", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Button(
                    onClick = { viewModel.resetToDefault() },
                    modifier = Modifier.weight(1f).height(48.dp),
                    enabled = !state.isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RedColor,
                        contentColor = BgColor,
                        disabledContainerColor = MutedColor,
                    ),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text("RESET", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // Bottom spacing
        item(key = "bottom_spacer") {
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  PlantEditCard — kartu editor untuk satu tanaman
//  Adaptasi dari main.py PlantEditCard class
// ═══════════════════════════════════════════════════════════════
@Composable
private fun PlantEditCard(
    plant: CatalogViewModel.PlantEditState,
    onFieldChange: (fieldIndex: Int, newValue: String) -> Unit,
) {
    val accentColor = run {
        try { Color(android.graphics.Color.parseColor(plant.accentColorHex)) }
        catch (e: Exception) { LabelColor }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(org.gachafarm.gachafarm.ui.theme.CardBgColor)
    ) {
        // Accent bar
        Box(modifier = Modifier.width(4.dp).background(accentColor))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = plant.title,
                color = TextColor,
                fontFamily = MonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = plant.subtitle,
                color = MutedColor,
                fontFamily = MonoFontFamily,
                fontSize = 9.sp,
            )
            plant.fields.forEachIndexed { fieldIndex, field ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = field.label,
                        color = LabelColor,
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    OutlinedTextField(
                        value = field.value,
                        onValueChange = { onFieldChange(fieldIndex, it) },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp,
                            color = TextColor,
                        ),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextColor,
                            unfocusedTextColor = TextColor,
                            focusedBorderColor = GreenColor,
                            unfocusedBorderColor = BorderColor,
                            cursorColor = GreenColor,
                            focusedContainerColor = CellDarkColor,
                            unfocusedContainerColor = CellDarkColor,
                        ),
                        shape = RoundedCornerShape(4.dp),
                    )
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  MutasiEditCard — kartu editor untuk satu mutasi
//  Adaptasi dari main.py MutasiEditCard class
// ═══════════════════════════════════════════════════════════════
@Composable
private fun MutasiEditCard(
    mutasi: CatalogViewModel.MutasiEditState,
    onChanceChange: (String) -> Unit,
    onMultChange: (String) -> Unit,
) {
    val accentColor = run {
        try { Color(android.graphics.Color.parseColor(mutasi.accentColorHex)) }
        catch (e: Exception) { LabelColor }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(org.gachafarm.gachafarm.ui.theme.CardBgColor)
    ) {
        // Accent bar
        Box(modifier = Modifier.width(4.dp).background(accentColor))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = mutasi.name,
                    color = accentColor,
                    fontFamily = MonoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = mutasi.rarityLabel,
                color = MutedColor,
                fontFamily = MonoFontFamily,
                fontSize = 9.sp,
            )
            Text(
                text = mutasi.hint,
                color = MutedColor,
                fontFamily = MonoFontFamily,
                fontSize = 8.sp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Chance",
                        color = LabelColor,
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    OutlinedTextField(
                        value = mutasi.chanceValue,
                        onValueChange = onChanceChange,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp,
                            color = TextColor,
                        ),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextColor,
                            unfocusedTextColor = TextColor,
                            focusedBorderColor = GreenColor,
                            unfocusedBorderColor = BorderColor,
                            cursorColor = GreenColor,
                            focusedContainerColor = CellDarkColor,
                            unfocusedContainerColor = CellDarkColor,
                        ),
                        shape = RoundedCornerShape(4.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Multiplier",
                        color = LabelColor,
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    OutlinedTextField(
                        value = mutasi.multValue,
                        onValueChange = onMultChange,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp,
                            color = TextColor,
                        ),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextColor,
                            unfocusedTextColor = TextColor,
                            focusedBorderColor = GreenColor,
                            unfocusedBorderColor = BorderColor,
                            cursorColor = GreenColor,
                            focusedContainerColor = CellDarkColor,
                            unfocusedContainerColor = CellDarkColor,
                        ),
                        shape = RoundedCornerShape(4.dp),
                    )
                }
            }
        }
    }
}
