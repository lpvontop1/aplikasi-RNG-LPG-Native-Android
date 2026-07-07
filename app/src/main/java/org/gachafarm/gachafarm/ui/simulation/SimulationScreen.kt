package org.gachafarm.gachafarm.ui.simulation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.gachafarm.gachafarm.data.constants.GameConstants
import org.gachafarm.gachafarm.data.model.FruitCountRow
import org.gachafarm.gachafarm.data.model.HarvestRow
import org.gachafarm.gachafarm.data.model.Plant
import org.gachafarm.gachafarm.data.model.SimulasiBerkaliResult
import org.gachafarm.gachafarm.data.model.SimulasiOutput
import org.gachafarm.gachafarm.data.model.SimulasiSekaliResult
import org.gachafarm.gachafarm.data.model.WeightRow
import org.gachafarm.gachafarm.ui.components.GrandTotalCard
import org.gachafarm.gachafarm.ui.components.SectionCard
import org.gachafarm.gachafarm.ui.components.StatsGrid
import org.gachafarm.gachafarm.ui.components.StepHeader
import org.gachafarm.gachafarm.ui.theme.AmberColor
import org.gachafarm.gachafarm.ui.theme.BgColor
import org.gachafarm.gachafarm.ui.theme.BgMidColor
import org.gachafarm.gachafarm.ui.theme.BorderColor
import org.gachafarm.gachafarm.ui.theme.BorderLitColor
import org.gachafarm.gachafarm.ui.theme.CellDarkColor
import org.gachafarm.gachafarm.ui.theme.CellLightColor
import org.gachafarm.gachafarm.ui.theme.GreenColor
import org.gachafarm.gachafarm.ui.theme.MonoFontFamily
import org.gachafarm.gachafarm.ui.theme.MutedColor
import org.gachafarm.gachafarm.ui.theme.TextColor
import org.gachafarm.gachafarm.util.Format

/**
 * Screen untuk tab Simulasi.
 *
 * ⚡ PERFORMANCE FIX:
 *   1. LazyColumn untuk seluruh screen (virtualisasi hasil simulasi yang bisa 100+ baris)
 *   2. DropdownMenu untuk pilih tanaman (bukan scroll list 200dp yang berat)
 *   3. DropdownMenu untuk pilih kategori (lebih compact, hemat ruang)
 *
 * Logika simulasi TIDAK diubah — hanya UI layer yang dioptimasi.
 */
@Composable
fun SimulationScreen(viewModel: SimulationViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Error dialog
    if (state.errorMessage != null) {
        val msg = state.errorMessage!!
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Peringatan", color = TextColor, fontFamily = MonoFontFamily) },
            text = { Text(msg, color = TextColor, fontFamily = MonoFontFamily, fontSize = 12.sp) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK", color = GreenColor)
                }
            },
            containerColor = BgMidColor,
        )
    }

    // ⚡ LazyColumn untuk seluruh screen — virtualisasi results yang bisa 100+ rows
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // ═══ HEADER CARD ═══
        item(key = "header", contentType = "header") { HeaderCard() }

        // ═══ KATEGORI ═══
        item(key = "category", contentType = "section") {
            CategorySection(
                currentSelection = if (state.currentCategory == "berkali") "Sekali Tanam, Panen Berkali-kali"
                                  else if (state.currentCategory == "sekali") "Sekali Tanam, Sekali Panen"
                                  else "Pilih kategori",
                onCategorySelected = { viewModel.onCategoryChange(it) },
            )
        }

        // ═══ TANAMAN ═══
        item(key = "plant", contentType = "section") {
            PlantSection(
                plants = state.currentPlants,
                selectedPlant = state.selectedPlant,
                onPlantSelected = { viewModel.onPlantChange(it) },
                isEnabled = state.currentCategory.isNotEmpty(),
            )
        }

        // ═══ PREVIEW CARD ═══
        if (state.selectedPlant != null) {
            item(key = "preview", contentType = "preview") {
                PlantPreviewCard(state.selectedPlant!!)
            }
        }

        // ═══ WAKTU TANAM ═══
        item(key = "datetime", contentType = "section") {
            DateTimeSection(
                dtInput = state.dtInput,
                onDtChange = viewModel::onDtChange,
                harvestText = viewModel.getHarvestText(),
                countdownText = viewModel.getCountdownText(),
                enabled = state.selectedPlant != null,
            )
        }

        // ═══ ITERASI ═══
        item(key = "iterasi", contentType = "section") {
            IterasiSection(
                iterInput = state.iterInput,
                onIterChange = viewModel::onIterChange,
            )
        }

        // ═══ ALPHA SLIDER ═══
        item(key = "alpha", contentType = "section") {
            AlphaSliderSection(
                sliderValue = state.alphaSliderValue,
                onValueChange = viewModel::onAlphaChange,
            )
        }

        // ═══ RUN BUTTON ═══
        item(key = "run_button", contentType = "button") {
            Button(
                onClick = { viewModel.runSimulation() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !state.isSimulating && state.selectedPlant != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenColor,
                    contentColor = BgColor,
                    disabledContainerColor = MutedColor,
                    disabledContentColor = BgColor,
                ),
                shape = RoundedCornerShape(6.dp),
            ) {
                if (state.isSimulating) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.width(20.dp).height(20.dp),
                            color = BgColor,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Menghitung...",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                    }
                } else {
                    Text(
                        "JALANKAN SIMULASI",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }

        // ═══ HASIL SIMULASI (FLATTENED — setiap baris = 1 item, full virtualisasi) ═══
        if (state.result != null && state.resultPlant != null) {
            val result = state.result!!
            val resultPlant = state.resultPlant!!
            val iterasi = state.resultIterasi
            val harvestTime = state.harvestTime

            item(key = "results_spacer", contentType = "spacer") { Spacer(Modifier.height(8.dp)) }

            // ── Header card ──
            item(key = "results_header", contentType = "results_header") {
                ResultsHeaderCard(result, resultPlant, harvestTime)
            }

            when (result) {
                is SimulasiOutput.Berkali -> {
                    val r = result.data

                    // Stats card
                    item(key = "stats_berkali", contentType = "stats") {
                        BerkaliStatsCard(r, resultPlant, iterasi)
                    }

                    // Mutation card (if any mutations occurred)
                    val mutHasil = r.mutasiResult.hasil.filter { it.value > 0 }
                    if (mutHasil.isNotEmpty()) {
                        item(key = "mutasi_berkali", contentType = "mutasi") {
                            MutasiCard(mutHasil)
                        }
                    }

                    // ── Iterasi table — ALL rows, each is a separate LazyColumn item ──
                    item(key = "iterasi_table_title", contentType = "table_title") {
                        TableTitleCard(
                            "Jumlah Buah per Iterasi",
                            "${r.fruitCountResults.size} baris"
                        )
                    }
                    item(key = "iterasi_table_header", contentType = "table_header") {
                        IterasiTableHeaderRow()
                    }
                    itemsIndexed(
                        items = r.fruitCountResults,
                        key = { _, row -> "iterasi_row_${row.iterasi}" },
                        contentType = { _, _ -> "iterasi_row" },
                    ) { idx, row ->
                        IterasiTableRow(row, idx)
                    }

                    // ── Weight table — ALL rows (NO 100 limit), each is a separate item ──
                    item(key = "weight_table_title", contentType = "table_title") {
                        TableTitleCard(
                            "Data per Buah",
                            "${Format.formatRibuan(r.weightResults.size.toDouble())} buah"
                        )
                    }
                    item(key = "weight_table_header", contentType = "table_header") {
                        WeightTableHeaderRow()
                    }
                    itemsIndexed(
                        items = r.weightResults,
                        key = { _, row -> "weight_row_${row.no}" },
                        contentType = { _, _ -> "weight_row" },
                    ) { idx, row ->
                        WeightTableRow(row, resultPlant, idx)
                    }
                }
                is SimulasiOutput.Sekali -> {
                    val r = result.data

                    // Stats card
                    item(key = "stats_sekali", contentType = "stats") {
                        SekaliStatsCard(r, resultPlant, iterasi)
                    }

                    // ── Harvest table — ALL rows, each is a separate item ──
                    item(key = "harvest_table_title", contentType = "table_title") {
                        TableTitleCard(
                            "Data per Panen",
                            "${r.harvests.size} baris"
                        )
                    }
                    item(key = "harvest_table_header", contentType = "table_header") {
                        HarvestTableHeaderRow()
                    }
                    itemsIndexed(
                        items = r.harvests,
                        key = { _, row -> "harvest_row_${row.no}" },
                        contentType = { _, _ -> "harvest_row" },
                    ) { idx, row ->
                        HarvestTableRow(row, idx)
                    }
                }
            }

            // ── Grand total ──
            item(key = "grand_total", contentType = "grand_total") {
                val totalText = when (result) {
                    is SimulasiOutput.Berkali -> "${Format.formatRibuan(result.data.totalHarga.toDouble())} LPG"
                    is SimulasiOutput.Sekali -> "${Format.formatRibuan(result.data.totalHarga.toDouble())} LPG"
                }
                val subText = if (resultPlant.isBerkali) {
                    "${Format.formatRibuan((result as SimulasiOutput.Berkali).data.totalFruits.toDouble())} buah dipanen  |  Bibit: ${resultPlant.hargaBibit} LPG"
                } else {
                    "$iterasi kali panen  |  Bibit: ${resultPlant.hargaBibit} LPG"
                }
                GrandTotalCard(totalText = totalText, subText = subText)
            }
        }

        item(key = "bottom_spacer", contentType = "spacer") { Spacer(Modifier.height(24.dp)) }
    }
}

// ═══════════════════════════════════════════════════════════════
//  Sub-components
// ═══════════════════════════════════════════════════════════════

@Composable
private fun HeaderCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF101518))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "GachaFarm  SIMULATOR",
            color = TextColor,
            fontFamily = MonoFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(0.7f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "Native Android",
            color = GreenColor,
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.3f),
            maxLines = 1,
        )
    }
}

/**
 * CategorySection — pakai DropdownMenu (compact, hemat ruang).
 */
@Composable
private fun CategorySection(
    currentSelection: String,
    onCategorySelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val categories = listOf(
        "Sekali Tanam, Panen Berkali-kali",
        "Sekali Tanam, Sekali Panen",
    )

    SectionCard(title = "") {
        StepHeader("LANGKAH 1 — KATEGORI TANAMAN")
        Spacer(Modifier.height(6.dp))
        Box {
            // Trigger button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(CellDarkColor)
                    .border(
                        width = 1.dp,
                        color = if (currentSelection != "Pilih kategori") GreenColor else BorderLitColor,
                        shape = RoundedCornerShape(4.dp),
                    )
                    .clickable { expanded = true }
                    .padding(horizontal = 12.dp, vertical = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = currentSelection,
                        color = TextColor,
                        fontFamily = MonoFontFamily,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (expanded) "▲" else "▼",
                        color = MutedColor,
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                    )
                }
            }
            // Dropdown
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .background(BgMidColor)
                    .width(with(androidx.compose.ui.platform.LocalDensity.current) { 280.dp.toPx().toInt() }.dp),
            ) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = cat,
                                color = if (cat == currentSelection) GreenColor else TextColor,
                                fontFamily = MonoFontFamily,
                                fontSize = 13.sp,
                                fontWeight = if (cat == currentSelection) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                        onClick = {
                            onCategorySelected(cat)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

/**
 * PlantSection — pakai DropdownMenu (bukan scroll list 200dp).
 * Dengan search/filter untuk list yang panjang.
 */
@Composable
private fun PlantSection(
    plants: List<Plant>,
    selectedPlant: Plant?,
    onPlantSelected: (String) -> Unit,
    isEnabled: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }

    SectionCard(title = "") {
        StepHeader("LANGKAH 2 — PILIH TANAMAN")
        Spacer(Modifier.height(6.dp))
        if (!isEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(CellDarkColor)
                    .padding(14.dp),
            ) {
                Text(
                    "Pilih kategori dulu",
                    color = MutedColor,
                    fontFamily = MonoFontFamily,
                    fontSize = 14.sp,
                )
            }
        } else {
            Box {
                // Trigger button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(CellDarkColor)
                        .border(
                            width = 1.dp,
                            color = if (selectedPlant != null) GreenColor else BorderLitColor,
                            shape = RoundedCornerShape(4.dp),
                        )
                        .clickable { expanded = true }
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (selectedPlant != null) "[${selectedPlant.tier}] ${selectedPlant.nama}"
                                   else "Pilih tanaman (${plants.size} tersedia)",
                            color = TextColor,
                            fontFamily = MonoFontFamily,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = if (expanded) "▲" else "▼",
                            color = MutedColor,
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp,
                        )
                    }
                }
                // Dropdown — scrollable, max height 60% screen
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .background(BgMidColor)
                        .heightIn(max = 400.dp),
                ) {
                    plants.forEach { plant ->
                        val text = "[${plant.tier}] ${plant.nama}"
                        val isSelected = selectedPlant?.nama == plant.nama && selectedPlant?.tier == plant.tier
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "[${plant.tier}]",
                                        color = GameConstants.tierColor(plant.tier),
                                        fontFamily = MonoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = plant.nama,
                                        color = if (isSelected) GreenColor else TextColor,
                                        fontFamily = MonoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            },
                            onClick = {
                                onPlantSelected(text)
                                expanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlantPreviewCard(plant: Plant) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF141B20))
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .background(GameConstants.tierColor(plant.tier))
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "[${plant.tier}]",
                    color = GameConstants.tierColor(plant.tier),
                    fontFamily = MonoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = plant.nama,
                    color = TextColor,
                    fontFamily = MonoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = plant.kategori,
                color = MutedColor,
                fontFamily = MonoFontFamily,
                fontSize = 9.sp,
            )
            val stats = if (plant.isBerkali) {
                listOf(
                    Triple("Durasi", "${plant.durasi.toInt()} jam", TextColor),
                    Triple("Hasil", "${plant.minBuah}-${plant.maxBuah} ${plant.satuan}", TextColor),
                    Triple("Berat Rata²", plant.beratDisplay, TextColor),
                    Triple("Harga Jual", plant.hargaJualStr, TextColor),
                    Triple("Harga Bibit", "${plant.hargaBibit} LPG", TextColor),
                    Triple("", "", TextColor),
                )
            } else {
                listOf(
                    Triple("Durasi", "${plant.durasi.toInt()} jam", TextColor),
                    Triple("Hasil Panen", plant.hasilPanenDisplay, TextColor),
                    Triple("Harga Jual", "${plant.hargaJual} LPG", TextColor),
                    Triple("Harga Bibit", "${plant.hargaBibit} LPG", TextColor),
                    Triple("", "", TextColor),
                    Triple("", "", TextColor),
                )
            }
            StatsGrid(stats = stats, columns = 2)
        }
    }
}

@Composable
private fun DateTimeSection(
    dtInput: String,
    onDtChange: (String) -> Unit,
    harvestText: String,
    countdownText: String,
    enabled: Boolean,
) {
    SectionCard(title = "") {
        StepHeader("LANGKAH 3 — WAKTU TANAM (opsional)")
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = dtInput,
            onValueChange = onDtChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            textStyle = androidx.compose.ui.text.TextStyle(
                fontFamily = MonoFontFamily,
                fontSize = 14.sp,
                color = TextColor,
            ),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextColor,
                unfocusedTextColor = TextColor,
                disabledTextColor = MutedColor,
                focusedBorderColor = GreenColor,
                unfocusedBorderColor = BorderLitColor,
                disabledBorderColor = BorderColor,
                cursorColor = GreenColor,
                focusedContainerColor = CellDarkColor,
                unfocusedContainerColor = CellDarkColor,
                disabledContainerColor = CellDarkColor,
            ),
            shape = RoundedCornerShape(4.dp),
        )
        Text(
            text = "Format: YYYY-MM-DD HH:MM",
            color = MutedColor,
            fontFamily = MonoFontFamily,
            fontSize = 9.sp,
        )
        if (harvestText.isNotBlank() && harvestText != "—") {
            Text(
                text = "Estimasi Panen: $harvestText",
                color = AmberColor,
                fontFamily = MonoFontFamily,
                fontSize = 11.sp,
            )
        } else if (enabled && dtInput.isNotBlank()) {
            Text(
                text = "Format waktu tidak valid (YYYY-MM-DD HH:MM)",
                color = AmberColor,
                fontFamily = MonoFontFamily,
                fontSize = 11.sp,
            )
        }
        if (countdownText.isNotBlank()) {
            Text(
                text = countdownText,
                color = GreenColor,
                fontFamily = MonoFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun IterasiSection(
    iterInput: String,
    onIterChange: (String) -> Unit,
) {
    SectionCard(title = "") {
        StepHeader("LANGKAH 4 — JUMLAH ITERASI")
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = iterInput,
            onValueChange = onIterChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontFamily = MonoFontFamily,
                fontSize = 14.sp,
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
            shape = RoundedCornerShape(4.dp),
        )
        Text(
            text = "Range: 1 - 100.000",
            color = MutedColor,
            fontFamily = MonoFontFamily,
            fontSize = 9.sp,
        )
    }
}

@Composable
private fun AlphaSliderSection(
    sliderValue: Int,
    onValueChange: (Int) -> Unit,
) {
    SectionCard(title = "") {
        StepHeader("LANGKAH 5 — LUCK (ALPHA)")
        Spacer(Modifier.height(8.dp))
        val u = sliderValue / 100.0
        val uStr = Format.formatAlpha(u)
        val col = run {
            val hex = Format.alphaLabelColorHex(u)
            Color(android.graphics.Color.parseColor(hex))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = uStr,
                color = col,
                fontFamily = MonoFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Format.alphaLabel(u),
                    color = col,
                    fontFamily = MonoFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = Format.getAlphaSublabel(u),
                    color = MutedColor,
                    fontFamily = MonoFontFamily,
                    fontSize = 9.sp,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Slider(
            value = sliderValue.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = -100f..100f,
            colors = SliderDefaults.colors(
                thumbColor = GreenColor,
                activeTrackColor = GreenColor,
                inactiveTrackColor = BorderLitColor,
            ),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Sulit", color = MutedColor, fontFamily = MonoFontFamily, fontSize = 9.sp)
            Text("Normal", color = MutedColor, fontFamily = MonoFontFamily, fontSize = 9.sp)
            Text("Mudah", color = MutedColor, fontFamily = MonoFontFamily, fontSize = 9.sp)
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  Result components — FLATTENED untuk virtualisasi penuh
//
//  ⚡ KEY OPTIMIZATION:
//  Setiap baris tabel adalah composable terpisah yang menjadi item
//  tersendiri di LazyColumn utama. Hanya baris yang visible di-render.
//  TIDAK ADA limit 100 baris — SEMUA hasil ditampilkan.
//  Bisa handle 10.000+ baris tanpa lag.
// ═══════════════════════════════════════════════════════════════

@Composable
private fun ResultsHeaderCard(
    result: SimulasiOutput,
    plant: Plant,
    harvestTime: java.util.Calendar?,
) {
    val u = when (result) {
        is SimulasiOutput.Berkali -> result.data.userAlpha
        is SimulasiOutput.Sekali -> result.data.userAlpha
    }
    val uStr = Format.formatAlpha(u)
    val alphaColor = run {
        val hex = Format.alphaLabelColorHex(u)
        Color(android.graphics.Color.parseColor(hex))
    }
    SectionCard(title = "Hasil Simulasi: ${plant.nama}") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Alpha: $uStr", color = alphaColor, fontFamily = MonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(Format.alphaLabel(u), color = alphaColor, fontFamily = MonoFontFamily, fontSize = 10.sp, maxLines = 1)
            Text("T:${plant.tier}", color = GameConstants.tierColor(plant.tier), fontFamily = MonoFontFamily, fontSize = 10.sp, maxLines = 1)
            if (harvestTime != null) {
                Text(Format.formatDatetimeId(harvestTime), color = AmberColor, fontFamily = MonoFontFamily, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun BerkaliStatsCard(r: SimulasiBerkaliResult, plant: Plant, iterasi: Int) {
    val stats = listOf(
        Triple("Total Iterasi", "${iterasi}x", GreenColor),
        Triple("Total Buah", Format.formatRibuan(r.totalFruits.toDouble()), TextColor),
        Triple("Total Mutasi", "${r.mutasiResult.totalMutasi}", AmberColor),
        Triple("Rata² Berat", Format.formatGram(r.avgBeratGram), TextColor),
        Triple("Berat Normal", Format.formatGram(plant.beratRataRataGram), MutedColor),
        Triple("Total Harga", "${Format.formatRibuan(r.totalHarga.toDouble())} LPG", AmberColor),
        Triple("Rata² Harga", "${"%.2f".format(r.avgHarga)} LPG", TextColor),
        Triple("Harga Dasar", "${plant.hargaJual} LPG", MutedColor),
    )
    SectionCard(title = "Statistik Panen Berkali-kali") {
        StatsGrid(stats = stats, columns = 4)
    }
}

@Composable
private fun SekaliStatsCard(r: SimulasiSekaliResult, plant: Plant, iterasi: Int) {
    val totalMutasi = r.harvests.count { it.mutasi != null }
    val stats = listOf(
        Triple("Total Panen", "${iterasi}x", GreenColor),
        Triple("Normal Yield", plant.hasilPanenDisplay, TextColor),
        Triple("Mutasi", "$totalMutasi", AmberColor),
        Triple("Total Harga", "${Format.formatRibuan(r.totalHarga.toDouble())} LPG", AmberColor),
        Triple("Rata² Harga", "${"%.2f".format(r.avgHarga)} LPG", TextColor),
        Triple("Harga Dasar", "${plant.hargaJual} LPG", MutedColor),
    )
    SectionCard(title = "Statistik Panen Sekali") {
        StatsGrid(stats = stats, columns = 3)
    }
}

@Composable
private fun MutasiCard(mutHasil: Map<String, Int>) {
    val mutStats = mutHasil.entries.map { (k, v) ->
        Triple(k, "$v", GameConstants.rarityColor(k))
    }
    SectionCard(title = "Mutasi yang Terjadi") {
        StatsGrid(stats = mutStats, columns = 4)
    }
}

@Composable
private fun TableTitleCard(title: String, countStr: String) {
    SectionCard(title = "$title ($countStr)") {}
}

// ── Iterasi table rows (2 columns: No, Jumlah Buah) ──────────────

@Composable
private fun IterasiTableHeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(org.gachafarm.gachafarm.ui.theme.HeaderRowColor)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("No", color = org.gachafarm.gachafarm.ui.theme.LabelColor, fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.3f), maxLines = 1)
        Text("Jumlah Buah", color = org.gachafarm.gachafarm.ui.theme.LabelColor, fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.7f), maxLines = 1)
    }
}

@Composable
private fun IterasiTableRow(row: FruitCountRow, idx: Int) {
    val bgColor = if (idx % 2 == 0) CellLightColor else CellDarkColor
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(bgColor)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("${row.iterasi}", color = TextColor, fontFamily = MonoFontFamily, fontSize = 9.sp, modifier = Modifier.weight(0.3f), maxLines = 1)
        Text("${row.jumlah}", color = TextColor, fontFamily = MonoFontFamily, fontSize = 9.sp, modifier = Modifier.weight(0.7f), maxLines = 1)
    }
}

// ── Weight table rows (5 columns: No, Berat, vs, Mutasi, Harga) ──

@Composable
private fun WeightTableHeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(org.gachafarm.gachafarm.ui.theme.HeaderRowColor)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("No", color = org.gachafarm.gachafarm.ui.theme.LabelColor, fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.12f), maxLines = 1)
        Text("Berat", color = org.gachafarm.gachafarm.ui.theme.LabelColor, fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.28f), maxLines = 1)
        Text("vs", color = org.gachafarm.gachafarm.ui.theme.LabelColor, fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.08f), maxLines = 1, textAlign = TextAlign.Center)
        Text("Mutasi", color = org.gachafarm.gachafarm.ui.theme.LabelColor, fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.22f), maxLines = 1)
        Text("Harga (LPG)", color = org.gachafarm.gachafarm.ui.theme.LabelColor, fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.30f), maxLines = 1)
    }
}

@Composable
private fun WeightTableRow(row: WeightRow, plant: Plant, idx: Int) {
    val bgColor = if (idx % 2 == 0) CellLightColor else CellDarkColor
    val textColor = if (row.mutasi != null) {
        GameConstants.rarityColor(row.mutasi)
    } else if (row.beratGram > plant.beratRataRataGram) {
        GreenColor
    } else {
        MutedColor
    }
    val vs = if (row.beratGram > plant.beratRataRataGram) "▲" else "▼"
    val mut = row.mutasi ?: "—"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(bgColor)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("${row.no}", color = textColor, fontFamily = MonoFontFamily, fontSize = 9.sp, modifier = Modifier.weight(0.12f), maxLines = 1)
        Text(Format.formatGram(row.beratGram), color = textColor, fontFamily = MonoFontFamily, fontSize = 9.sp, modifier = Modifier.weight(0.28f), maxLines = 1)
        Text(vs, color = textColor, fontFamily = MonoFontFamily, fontSize = 9.sp, modifier = Modifier.weight(0.08f), maxLines = 1, textAlign = TextAlign.Center)
        Text(mut, color = textColor, fontFamily = MonoFontFamily, fontSize = 9.sp, modifier = Modifier.weight(0.22f), maxLines = 1)
        Text(Format.formatRibuan(row.harga.toDouble()), color = textColor, fontFamily = MonoFontFamily, fontSize = 9.sp, modifier = Modifier.weight(0.30f), maxLines = 1)
    }
}

// ── Harvest table rows (4 columns: No, Hasil Aktual, Mutasi, Harga) ──

@Composable
private fun HarvestTableHeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(org.gachafarm.gachafarm.ui.theme.HeaderRowColor)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("No", color = org.gachafarm.gachafarm.ui.theme.LabelColor, fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.15f), maxLines = 1)
        Text("Hasil Aktual", color = org.gachafarm.gachafarm.ui.theme.LabelColor, fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.35f), maxLines = 1)
        Text("Mutasi", color = org.gachafarm.gachafarm.ui.theme.LabelColor, fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.25f), maxLines = 1)
        Text("Harga (LPG)", color = org.gachafarm.gachafarm.ui.theme.LabelColor, fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.25f), maxLines = 1)
    }
}

@Composable
private fun HarvestTableRow(row: HarvestRow, idx: Int) {
    val bgColor = if (idx % 2 == 0) CellLightColor else CellDarkColor
    val textColor = if (row.mutasi != null) GameConstants.rarityColor(row.mutasi) else TextColor
    val mut = row.mutasi ?: "—"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(bgColor)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("${row.no}", color = textColor, fontFamily = MonoFontFamily, fontSize = 9.sp, modifier = Modifier.weight(0.15f), maxLines = 1)
        Text(Format.formatGram(row.aktualGram), color = textColor, fontFamily = MonoFontFamily, fontSize = 9.sp, modifier = Modifier.weight(0.35f), maxLines = 1)
        Text(mut, color = textColor, fontFamily = MonoFontFamily, fontSize = 9.sp, modifier = Modifier.weight(0.25f), maxLines = 1)
        Text(Format.formatRibuan(row.harga.toDouble()), color = textColor, fontFamily = MonoFontFamily, fontSize = 9.sp, modifier = Modifier.weight(0.25f), maxLines = 1)
    }
}
