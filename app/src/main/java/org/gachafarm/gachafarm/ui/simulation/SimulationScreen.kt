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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.gachafarm.gachafarm.data.constants.GameConstants
import org.gachafarm.gachafarm.data.model.Plant
import org.gachafarm.gachafarm.data.model.SimulasiBerkaliResult
import org.gachafarm.gachafarm.data.model.SimulasiOutput
import org.gachafarm.gachafarm.data.model.SimulasiSekaliResult
import org.gachafarm.gachafarm.ui.components.DataTable
import org.gachafarm.gachafarm.ui.components.GrandTotalCard
import org.gachafarm.gachafarm.ui.components.SectionCard
import org.gachafarm.gachafarm.ui.components.StatsGrid
import org.gachafarm.gachafarm.ui.components.StepHeader
import org.gachafarm.gachafarm.ui.theme.AmberColor
import org.gachafarm.gachafarm.ui.theme.BgColor
import org.gachafarm.gachafarm.ui.theme.BgMidColor
import org.gachafarm.gachafarm.ui.theme.BorderColor
import org.gachafarm.gachafarm.ui.theme.CellDarkColor
import org.gachafarm.gachafarm.ui.theme.GreenColor
import org.gachafarm.gachafarm.ui.theme.MonoFontFamily
import org.gachafarm.gachafarm.ui.theme.MutedColor
import org.gachafarm.gachafarm.ui.theme.TextColor
import org.gachafarm.gachafarm.util.Format

/**
 * Screen untuk tab Simulasi.
 *
 * Adaptasi dari main.py SimulasiTab KV + GachaFarmApp._show_results().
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HeaderCard()

        CategorySection(
            currentSelection = if (state.currentCategory == "berkali") "Sekali Tanam, Panen Berkali-kali"
                              else if (state.currentCategory == "sekali") "Sekali Tanam, Sekali Panen"
                              else "Pilih kategori",
            onCategorySelected = { viewModel.onCategoryChange(it) },
        )

        PlantSection(
            plants = state.currentPlants,
            selectedPlant = state.selectedPlant,
            onPlantSelected = { viewModel.onPlantChange(it) },
            isEnabled = state.currentCategory.isNotEmpty(),
        )

        if (state.selectedPlant != null) {
            PlantPreviewCard(state.selectedPlant!!)
            Spacer(Modifier.height(4.dp))
        }

        DateTimeSection(
            dtInput = state.dtInput,
            onDtChange = viewModel::onDtChange,
            harvestText = viewModel.getHarvestText(),
            countdownText = viewModel.getCountdownText(),
            enabled = state.selectedPlant != null,
        )

        IterasiSection(
            iterInput = state.iterInput,
            onIterChange = viewModel::onIterChange,
        )

        AlphaSliderSection(
            sliderValue = state.alphaSliderValue,
            onValueChange = viewModel::onAlphaChange,
        )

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

        if (state.result != null && state.resultPlant != null) {
            Spacer(Modifier.height(8.dp))
            ResultDisplay(
                result = state.result!!,
                plant = state.resultPlant!!,
                iterasi = state.resultIterasi,
                harvestTime = state.harvestTime,
            )
        }

        Spacer(Modifier.height(24.dp))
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
        )
        Text(
            text = "Native Android",
            color = GreenColor,
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.3f),
        )
    }
}

@Composable
private fun CategorySection(
    currentSelection: String,
    onCategorySelected: (String) -> Unit,
) {
    SectionCard(title = "") {
        StepHeader("LANGKAH 1 — KATEGORI TANAMAN")
        Spacer(Modifier.height(4.dp))
        val categories = listOf(
            "Sekali Tanam, Panen Berkali-kali",
            "Sekali Tanam, Sekali Panen",
        )
        categories.forEach { cat ->
            val isSelected = currentSelection == cat
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isSelected) CellDarkColor else Color(0xFF0C1014))
                    .border(
                        width = 1.dp,
                        color = if (isSelected) GreenColor else org.gachafarm.gachafarm.ui.theme.BorderLitColor,
                        shape = RoundedCornerShape(4.dp),
                    )
                    .clickableNoRipple { onCategorySelected(cat) }
            ) {
                Text(
                    text = cat,
                    color = TextColor,
                    fontFamily = MonoFontFamily,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun PlantSection(
    plants: List<Plant>,
    selectedPlant: Plant?,
    onPlantSelected: (String) -> Unit,
    isEnabled: Boolean,
) {
    SectionCard(title = "") {
        StepHeader("LANGKAH 2 — PILIH TANAMAN")
        Spacer(Modifier.height(4.dp))
        if (!isEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(CellDarkColor)
                    .padding(12.dp),
            ) {
                Text(
                    "Pilih kategori dulu",
                    color = MutedColor,
                    fontFamily = MonoFontFamily,
                    fontSize = 14.sp,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                plants.forEach { plant ->
                    val text = "[${plant.tier}] ${plant.nama}"
                    val isSelected = selectedPlant?.nama == plant.nama && selectedPlant?.tier == plant.tier
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isSelected) CellDarkColor else Color(0xFF0C1014))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) GreenColor else org.gachafarm.gachafarm.ui.theme.BorderLitColor,
                                shape = RoundedCornerShape(4.dp),
                            )
                            .clickableNoRipple { onPlantSelected(text) }
                    ) {
                        Text(
                            text = text,
                            color = TextColor,
                            fontFamily = MonoFontFamily,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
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
        Spacer(Modifier.height(4.dp))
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
                unfocusedBorderColor = org.gachafarm.gachafarm.ui.theme.BorderLitColor,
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
        Spacer(Modifier.height(4.dp))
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
                unfocusedBorderColor = org.gachafarm.gachafarm.ui.theme.BorderLitColor,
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
                inactiveTrackColor = org.gachafarm.gachafarm.ui.theme.BorderLitColor,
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
//  Result display — adaptasi dari main.py _show_results()
// ═══════════════════════════════════════════════════════════════
@Composable
private fun ResultDisplay(
    result: SimulasiOutput,
    plant: Plant,
    iterasi: Int,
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
        ) {
            Text("Alpha: $uStr", color = alphaColor, fontFamily = MonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(Format.alphaLabel(u), color = alphaColor, fontFamily = MonoFontFamily, fontSize = 11.sp)
            Text("Tier: ${plant.tier}", color = GameConstants.tierColor(plant.tier), fontFamily = MonoFontFamily, fontSize = 11.sp)
            if (harvestTime != null) {
                Text(Format.formatDatetimeId(harvestTime), color = AmberColor, fontFamily = MonoFontFamily, fontSize = 10.sp)
            }
        }
    }

    Spacer(Modifier.height(4.dp))

    when (result) {
        is SimulasiOutput.Berkali -> BerkaliResultCards(result.data, plant, iterasi)
        is SimulasiOutput.Sekali -> SekaliResultCards(result.data, plant, iterasi)
    }

    Spacer(Modifier.height(4.dp))

    val totalText = when (result) {
        is SimulasiOutput.Berkali -> "${Format.formatRibuan(result.data.totalHarga.toDouble())} LPG"
        is SimulasiOutput.Sekali -> "${Format.formatRibuan(result.data.totalHarga.toDouble())} LPG"
    }
    val subText = if (plant.isBerkali) {
        "${Format.formatRibuan((result as SimulasiOutput.Berkali).data.totalFruits.toDouble())} buah dipanen  |  Bibit: ${plant.hargaBibit} LPG"
    } else {
        "$iterasi kali panen  |  Bibit: ${plant.hargaBibit} LPG"
    }
    GrandTotalCard(totalText = totalText, subText = subText)
}

@Composable
private fun BerkaliResultCards(r: SimulasiBerkaliResult, plant: Plant, iterasi: Int) {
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

    Spacer(Modifier.height(4.dp))

    val mutHasil = r.mutasiResult.hasil.filter { it.value > 0 }
    if (mutHasil.isNotEmpty()) {
        val mutStats = mutHasil.entries.map { (k, v) ->
            Triple(k, "$v", GameConstants.rarityColor(k))
        }
        SectionCard(title = "Mutasi yang Terjadi") {
            StatsGrid(stats = mutStats, columns = 4)
        }
        Spacer(Modifier.height(4.dp))
    }

    val displayN1 = minOf(50, r.fruitCountResults.size)
    val totalN1 = r.fruitCountResults.size
    SectionCard(title = "Jumlah Buah per Iterasi (tampil $displayN1/${Format.formatRibuan(totalN1.toDouble())})") {
        DataTable(
            headers = listOf("No", "Jumlah Buah"),
            rows = r.fruitCountResults.take(50).map { listOf("${it.iterasi}", "${it.jumlah}") },
            colWeights = listOf(0.3f, 0.7f),
        )
    }

    Spacer(Modifier.height(4.dp))

    val displayN2 = minOf(100, r.weightResults.size)
    val totalN2 = r.weightResults.size
    val truncNote = if (totalN2 > 100) " (tampil $displayN2/${Format.formatRibuan(totalN2.toDouble())} buah)" else ""
    SectionCard(title = "Data per Buah$truncNote") {
        val rows = r.weightResults.take(100).map { row ->
            val vs = if (row.beratGram > plant.beratRataRataGram) "▲" else "▼"
            val mut = row.mutasi ?: "—"
            listOf(
                "${row.no}",
                Format.formatGram(row.beratGram),
                vs,
                mut,
                Format.formatRibuan(row.harga.toDouble()),
            )
        }
        val rowColors = r.weightResults.take(100).map { row ->
            if (row.mutasi != null) GameConstants.rarityColor(row.mutasi)
            else if (row.beratGram > plant.beratRataRataGram) GreenColor
            else MutedColor
        }
        DataTable(
            headers = listOf("No", "Berat", "vs", "Mutasi", "Harga (LPG)"),
            rows = rows,
            colWeights = listOf(0.12f, 0.28f, 0.08f, 0.22f, 0.30f),
            rowColors = rowColors,
        )
    }
}

@Composable
private fun SekaliResultCards(r: SimulasiSekaliResult, plant: Plant, iterasi: Int) {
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

    Spacer(Modifier.height(4.dp))

    SectionCard(title = "Data per Panen") {
        val rows = r.harvests.take(100).map { row ->
            val mut = row.mutasi ?: "—"
            listOf(
                "${row.no}",
                Format.formatGram(row.aktualGram),
                mut,
                Format.formatRibuan(row.harga.toDouble()),
            )
        }
        val rowColors = r.harvests.take(100).map { row ->
            if (row.mutasi != null) GameConstants.rarityColor(row.mutasi) else TextColor
        }
        DataTable(
            headers = listOf("No", "Hasil Aktual", "Mutasi", "Harga (LPG)"),
            rows = rows,
            colWeights = listOf(0.15f, 0.35f, 0.25f, 0.25f),
            rowColors = rowColors,
        )
    }
}

// ── Helper: clickable tanpa ripple ────────────────────────────────
@Composable
private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    return this.then(
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        )
    )
}
