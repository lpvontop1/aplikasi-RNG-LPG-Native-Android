package org.gachafarm.gachafarm.ui.catalog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.gachafarm.gachafarm.ui.theme.BgColor
import org.gachafarm.gachafarm.ui.theme.BgMidColor
import org.gachafarm.gachafarm.ui.theme.BorderColor
import org.gachafarm.gachafarm.ui.theme.BorderLitColor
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
 * FIX v1.0.2:
 *   1. Sub-tab (Tanaman / Mutasi) — akses mutasi 1 tap, tidak perlu scroll 110 plants
 *   2. Search box di tab Tanaman — filter by nama/tier
 *   3. Collapsible cards — default collapsed (hanya title), tap untuk expand
 *      Sebelum: 110 cards × 7 TextField = 770 widget di-render
 *      Sekarang: 110 cards × 1 Text = 110 widget (7x lebih ringan)
 *   4. contentType di LazyColumn — recycling lebih efisien
 *
 * Logika simulasi & data TIDAK diubah.
 */
@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel = viewModel(),
    onSaveSuccess: () -> Unit = {},
    onResetSuccess: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Sub-tab state: 0 = Tanaman, 1 = Mutasi
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state.onSaveSuccess) {
        if (state.onSaveSuccess) {
            onSaveSuccess()
            // ⚡ FIX: hanya reset flag, JANGAN hapus infoMessage
            // Popup tetap visible sampai user klik OK
            viewModel.acknowledgeSaveSuccess()
        }
    }
    LaunchedEffect(state.onResetSuccess) {
        if (state.onResetSuccess) {
            onResetSuccess()
            // ⚡ FIX: hanya reset flag, JANGAN hapus infoMessage
            viewModel.acknowledgeResetSuccess()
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
    ) {
        // ═══ Sub-tab row (Tanaman / Mutasi) ═══
        TabRow(
            selectedTabIndex = selectedSubTab,
            modifier = Modifier.fillMaxWidth(),
            containerColor = BgMidColor,
            contentColor = GreenColor,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                    color = GreenColor,
                )
            },
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = {
                    Text(
                        "Tanaman (${state.plantEdits.size})",
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedSubTab == 0) GreenColor else MutedColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = {
                    Text(
                        "Mutasi (${state.mutasiEdits.size})",
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedSubTab == 1) GreenColor else MutedColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }

        Spacer(Modifier.height(8.dp))

        // ═══ Content berdasarkan sub-tab ═══
        when (selectedSubTab) {
            0 -> PlantTab(
                state = state,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                onFieldChange = viewModel::updatePlantField,
                onSave = viewModel::saveAllEdits,
                onReset = viewModel::resetToDefault,
            )
            1 -> MutasiTab(
                state = state,
                onChanceChange = viewModel::updateMutasiChance,
                onMultChange = viewModel::updateMutasiMult,
                onSave = viewModel::saveAllEdits,
                onReset = viewModel::resetToDefault,
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  PlantTab — list tanaman dengan search + collapsible cards
// ═══════════════════════════════════════════════════════════════
@Composable
private fun PlantTab(
    state: CatalogViewModel.UiState,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onFieldChange: (plantIndex: Int, fieldIndex: Int, newValue: String) -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
) {
    // ⚡ derivedStateOf: hanya recompute saat searchQuery atau plantEdits berubah
    // Filter list tanaman berdasarkan search query (case-insensitive)
    val filteredPlants by remember(state.plantEdits, searchQuery) {
        derivedStateOf {
            if (searchQuery.isBlank()) {
                state.plantEdits.mapIndexed { idx, plant -> idx to plant }
            } else {
                val q = searchQuery.lowercase().trim()
                state.plantEdits.mapIndexed { idx, plant -> idx to plant }
                    .filter { (_, plant) ->
                        plant.title.lowercase().contains(q) ||
                        plant.subtitle.lowercase().contains(q) ||
                        plant.fields.any { it.value.lowercase().contains(q) }
                    }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Search box
        item(key = "search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Cari tanaman... (mis. \"mangga\", \"[A]\", \"berkali\")",
                        color = MutedColor,
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontFamily = MonoFontFamily,
                    fontSize = 13.sp,
                    color = TextColor,
                ),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextColor,
                    unfocusedTextColor = TextColor,
                    focusedBorderColor = GreenColor,
                    unfocusedBorderColor = BorderLitColor,
                    cursorColor = GreenColor,
                    focusedContainerColor = CellDarkColor,
                    unfocusedContainerColor = CellDarkColor,
                ),
                shape = RoundedCornerShape(6.dp),
            )
        }

        // Result count
        item(key = "result_count") {
            Text(
                text = if (searchQuery.isBlank()) {
                    "Menampilkan ${filteredPlants.size} tanaman (tap kartu untuk edit)"
                } else {
                    "Ditemukan ${filteredPlants.size} tanaman untuk \"$searchQuery\""
                },
                color = MutedColor,
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                modifier = Modifier.padding(vertical = 2.dp),
            )
        }

        // Plant cards — collapsible
        itemsIndexed(
            items = filteredPlants,
            key = { _, (originalIndex, plant) -> "plant_${plant.category}_$originalIndex" },
            contentType = { _, _ -> "plant_card" },
        ) { _, (originalIndex, plant) ->
            PlantEditCardCollapsible(
                plant = plant,
                onFieldChange = { fieldIndex, newValue ->
                    onFieldChange(originalIndex, fieldIndex, newValue)
                },
            )
        }

        // Action buttons
        item(key = "actions", contentType = "actions") {
            ActionButtons(
                isSaving = state.isSaving,
                onSave = onSave,
                onReset = onReset,
            )
        }

        item(key = "bottom_spacer") { Spacer(Modifier.height(24.dp)) }
    }
}

// ═══════════════════════════════════════════════════════════════
//  MutasiTab — list mutasi (12 items, ringan)
// ═══════════════════════════════════════════════════════════════
@Composable
private fun MutasiTab(
    state: CatalogViewModel.UiState,
    onChanceChange: (Int, String) -> Unit,
    onMultChange: (Int, String) -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item(key = "mutasi_header", contentType = "header") {
            Text(
                text = "Edit chance & multiplier untuk 12 jenis mutasi. Chance 0..1, Multiplier > 0.",
                color = MutedColor,
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }

        itemsIndexed(
            items = state.mutasiEdits,
            key = { index, mutasi -> "mutasi_${mutasi.name}_$index" },
            contentType = { _, _ -> "mutasi_card" },
        ) { mutasiIndex, mutasi ->
            MutasiEditCard(
                mutasi = mutasi,
                onChanceChange = { onChanceChange(mutasiIndex, it) },
                onMultChange = { onMultChange(mutasiIndex, it) },
            )
        }

        item(key = "actions", contentType = "actions") {
            ActionButtons(
                isSaving = state.isSaving,
                onSave = onSave,
                onReset = onReset,
            )
        }

        item(key = "bottom_spacer") { Spacer(Modifier.height(24.dp)) }
    }
}

// ═══════════════════════════════════════════════════════════════
//  PlantEditCardCollapsible — kartu yang bisa di-expand/collapse
//
//  ⚡ KEY OPTIMIZATION:
//  Default collapsed (hanya title + subtitle = 2 Text widgets).
//  TextField hanya di-render saat expanded.
//  110 cards × 2 Text = 220 widgets (vs sebelumnya 770 widgets).
// ═══════════════════════════════════════════════════════════════
@Composable
private fun PlantEditCardCollapsible(
    plant: CatalogViewModel.PlantEditState,
    onFieldChange: (fieldIndex: Int, newValue: String) -> Unit,
) {
    // rememberSaveable: state survive scroll (kartu yang di-collapse saat
    // keluar layar tetap collapsed saat kembali)
    var isExpanded by rememberSaveable(plant.title) { mutableStateOf(false) }

    val accentColor = run {
        try { Color(android.graphics.Color.parseColor(plant.accentColorHex)) }
        catch (e: Exception) { LabelColor }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(org.gachafarm.gachafarm.ui.theme.CardBgColor)
            .clickable { isExpanded = !isExpanded }
    ) {
        // Accent bar
        Box(modifier = Modifier.width(4.dp).background(accentColor))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
        ) {
            // Header row — selalu visible
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plant.title,
                        color = TextColor,
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = plant.subtitle,
                        color = MutedColor,
                        fontFamily = MonoFontFamily,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                // Expand/collapse indicator
                Text(
                    text = if (isExpanded) "▼" else "▶",
                    color = GreenColor,
                    fontFamily = MonoFontFamily,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            // ⚡ AnimatedVisibility: TextField hanya di-render saat expanded
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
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
    }
}

// ═══════════════════════════════════════════════════════════════
//  MutasiEditCard — kartu editor untuk satu mutasi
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
                    maxLines = 1,
                )
            }
            Text(
                text = mutasi.rarityLabel,
                color = MutedColor,
                fontFamily = MonoFontFamily,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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

// ═══════════════════════════════════════════════════════════════
//  ActionButtons — Simpan + Reset (shared antar tab)
// ═══════════════════════════════════════════════════════════════
@Composable
private fun ActionButtons(
    isSaving: Boolean,
    onSave: () -> Unit,
    onReset: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onSave,
            modifier = Modifier.weight(1f).height(48.dp),
            enabled = !isSaving,
            colors = ButtonDefaults.buttonColors(
                containerColor = GreenColor,
                contentColor = BgColor,
                disabledContainerColor = MutedColor,
            ),
            shape = RoundedCornerShape(6.dp),
        ) {
            if (isSaving) {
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
            onClick = onReset,
            modifier = Modifier.weight(1f).height(48.dp),
            enabled = !isSaving,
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
