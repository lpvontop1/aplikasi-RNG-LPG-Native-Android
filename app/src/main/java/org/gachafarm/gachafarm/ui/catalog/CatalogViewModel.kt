package org.gachafarm.gachafarm.ui.catalog

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.gachafarm.gachafarm.data.constants.GameConstants
import org.gachafarm.gachafarm.data.model.MutasiData
import org.gachafarm.gachafarm.data.model.Plant
import org.gachafarm.gachafarm.data.model.ShopData
import org.gachafarm.gachafarm.data.parser.ShopParser
import org.gachafarm.gachafarm.data.storage.DataStorage
import org.gachafarm.gachafarm.data.storage.JsonCodec

/**
 * ViewModel untuk tab Katalog.
 *
 * Mengelola:
 *   - List tanaman berkali & sekali (editable)
 *   - List mutasi (chance + multiplier, editable)
 *   - Save semua edits ke internal storage
 *   - Reset ke default
 *
 * Logika save/reset IDENTIK dengan main.py save_all_edits() & reset_to_default().
 */
class CatalogViewModel(app: Application) : AndroidViewModel(app) {

    private val storage = DataStorage(app)

    /** Field editor untuk satu plant. */
    data class PlantEditField(
        val label: String,
        val fieldName: String,
        val value: String,
    )

    /** State untuk satu plant card editor. */
    data class PlantEditState(
        val title: String,
        val subtitle: String,
        val accentColorHex: String,
        val category: String,        // "berkali" / "sekali"
        val raw: Map<String, Any>,
        val fields: List<PlantEditField>,
    )

    /** State untuk satu mutasi card editor. */
    data class MutasiEditState(
        val name: String,
        val accentColorHex: String,
        val rarityLabel: String,
        val hint: String,
        val chanceValue: String,
        val multValue: String,
    )

    data class UiState(
        val plantEdits: List<PlantEditState> = emptyList(),
        val mutasiEdits: List<MutasiEditState> = emptyList(),
        val isSaving: Boolean = false,
        val errorMessage: String? = null,
        val infoMessage: String? = null,
        // Callback ke SimulationViewModel untuk reload (dipanggil dari Activity)
        val onSaveSuccess: Boolean = false,
        val onResetSuccess: Boolean = false,
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadEditorData()
    }

    /** Build editor dari data terkini. IDENTIK dengan main.py _build_katalog_editor(). */
    private fun loadEditorData() {
        val shop = storage.loadShopData()
        val (berkali, sekali) = ShopParser.buildAllPlants(shop)
        val mutasi = storage.loadMutasiData()

        val plantEdits = ArrayList<PlantEditState>()

        // ── Plants — berkali (IDENTIK main.py baris 2494-2514) ──
        for (plant in berkali) {
            val raw = plant.raw
            plantEdits.add(PlantEditState(
                title = "[${plant.tier}] ${plant.nama}",
                subtitle = "Sekali Tanam, Panen Berkali-kali",
                accentColorHex = GameConstants.tierColorHex(plant.tier),
                category = "berkali",
                raw = raw,
                fields = listOf(
                    PlantEditField("Nama Tanaman",     "nama_tanaman",      asString(raw["nama_tanaman"])),
                    PlantEditField("Tier (E/D/C/B/A)", "tier",              asString(raw["tier"])),
                    PlantEditField("Durasi (jam)",      "durasi",            asString(raw["durasi"])),
                    PlantEditField("Hasil Panen",      "hasil_panen_range", asString(raw["hasil_panen_range"])),
                    PlantEditField("Berat Rata²",       "berat_rata_rata",   asString(raw["berat_rata_rata"])),
                    PlantEditField("Harga Bibit",      "harga_bibit",       asString(raw["harga_bibit"])),
                    PlantEditField("Harga Jual",       "harga_jual",        asString(raw["harga_jual"])),
                ),
            ))
        }

        // ── Plants — sekali (IDENTIK main.py baris 2517-2534) ──
        for (plant in sekali) {
            val raw = plant.raw
            plantEdits.add(PlantEditState(
                title = "[${plant.tier}] ${plant.nama}",
                subtitle = "Sekali Tanam, Sekali Panen",
                accentColorHex = GameConstants.tierColorHex(plant.tier),
                category = "sekali",
                raw = raw,
                fields = listOf(
                    PlantEditField("Nama Tanaman",       "nama_tanaman",     asString(raw["nama_tanaman"])),
                    PlantEditField("Tier (E/D/C/B/A)",   "tier",             asString(raw["tier"])),
                    PlantEditField("Durasi Panen",       "durasi_panen",     asString(raw["durasi_panen"])),
                    PlantEditField("Hasil Panen",        "hasil_panen",      asString(raw["hasil_panen"])),
                    PlantEditField("Harga Bibit (LPG)",  "harga_bibit_lpg",  asString(raw["harga_bibit_lpg"])),
                    PlantEditField("Harga Jual (LPG)",   "harga_jual_lpg",   asString(raw["harga_jual_lpg"])),
                ),
            ))
        }

        // ── Mutasi (IDENTIK main.py baris 2537-2546) ──
        val mutasiEdits = ArrayList<MutasiEditState>()
        for (name in GameConstants.DEFAULT_MUTASI.keys) {
            mutasiEdits.add(MutasiEditState(
                name = name,
                accentColorHex = GameConstants.rarityColorHex(name),
                // IDENTIK: f"Default chance: {DEFAULT_MUTASI[name]:.5f}  |  Multiplier: {DEFAULT_MULTIPLIER[name]}x"
                rarityLabel = "Default chance: ${"%.5f".format(GameConstants.DEFAULT_MUTASI[name])}  |  Multiplier: ${GameConstants.DEFAULT_MULTIPLIER[name]}x",
                hint = "Chance 0..1 (mis. 0.025). Multiplier > 0 (mis. 1.5).",
                chanceValue = (mutasi.chance[name] ?: GameConstants.DEFAULT_MUTASI[name]!!).toString(),
                multValue = (mutasi.multiplier[name] ?: GameConstants.DEFAULT_MULTIPLIER[name]!!).toString(),
            ))
        }

        _uiState.update { it.copy(
            plantEdits = plantEdits,
            mutasiEdits = mutasiEdits,
            onSaveSuccess = false,
            onResetSuccess = false,
        ) }
    }

    /** Update field value untuk plant edit. */
    fun updatePlantField(plantIndex: Int, fieldIndex: Int, newValue: String) {
        _uiState.update { state ->
            val newPlants = state.plantEdits.toMutableList()
            val plant = newPlants[plantIndex]
            val newFields = plant.fields.toMutableList()
            newFields[fieldIndex] = newFields[fieldIndex].copy(value = newValue)
            newPlants[plantIndex] = plant.copy(fields = newFields)
            state.copy(plantEdits = newPlants)
        }
    }

    /** Update chance value untuk mutasi edit. */
    fun updateMutasiChance(mutasiIndex: Int, newValue: String) {
        _uiState.update { state ->
            val newMutasi = state.mutasiEdits.toMutableList()
            newMutasi[mutasiIndex] = newMutasi[mutasiIndex].copy(chanceValue = newValue)
            state.copy(mutasiEdits = newMutasi)
        }
    }

    /** Update multiplier value untuk mutasi edit. */
    fun updateMutasiMult(mutasiIndex: Int, newValue: String) {
        _uiState.update { state ->
            val newMutasi = state.mutasiEdits.toMutableList()
            newMutasi[mutasiIndex] = newMutasi[mutasiIndex].copy(multValue = newValue)
            state.copy(mutasiEdits = newMutasi)
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  Save all edits — IDENTIK dengan main.py save_all_edits()
    // ═══════════════════════════════════════════════════════════════
    fun saveAllEdits() {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true, errorMessage = null, infoMessage = null) }

        viewModelScope.launch {
            try {
                val state = _uiState.value

                // ── Plants (IDENTIK main.py baris 2553-2589) ──
                val newBerkali = ArrayList<Map<String, Any>>()
                val newSekali = ArrayList<Map<String, Any>>()

                for (card in state.plantEdits) {
                    // IDENTIK: raw = dict(card.plant_raw)
                    val raw = LinkedHashMap(card.raw)
                    // Apply edits
                    for (field in card.fields) {
                        val fieldName = field.fieldName
                        val value = field.value
                        // IDENTIK: if field in ("harga_bibit", "harga_bibit_lpg", "harga_jual_lpg"):
                        //             raw[field] = int(val)
                        if (fieldName in listOf("harga_bibit", "harga_bibit_lpg", "harga_jual_lpg")) {
                            try {
                                raw[fieldName] = value.toInt()
                            } catch (e: NumberFormatException) {
                                throw IllegalArgumentException("${card.title}: $fieldName harus integer")
                            }
                        }
                        // IDENTIK: elif field == "no":  (no field di editor, skip)
                        else {
                            raw[fieldName] = value
                        }
                    }
                    // IDENTIK: validate nama_tanaman
                    val nama = asString(raw["nama_tanaman"])
                    if (nama.isEmpty()) {
                        throw IllegalArgumentException("Nama tanaman tidak boleh kosong")
                    }
                    // IDENTIK: validate tier
                    val tier = asString(raw["tier"])
                    if (tier !in listOf("E", "D", "C", "B", "A")) {
                        throw IllegalArgumentException("Tier harus E/D/C/B/A (dapat: $tier)")
                    }
                    if (card.category == "berkali") {
                        newBerkali.add(raw)
                    } else {
                        newSekali.add(raw)
                    }
                }

                // ── Mutasi (IDENTIK main.py baris 2592-2601) ──
                val newChance = LinkedHashMap<String, Double>()
                val newMult = LinkedHashMap<String, Double>()
                for (card in state.mutasiEdits) {
                    val chance = try {
                        card.chanceValue.trim().toDouble()
                    } catch (e: NumberFormatException) {
                        throw IllegalArgumentException("${card.name}: input harus angka valid (chance='${card.chanceValue}', mult='${card.multValue}')")
                    }
                    val mult = try {
                        card.multValue.trim().toDouble()
                    } catch (e: NumberFormatException) {
                        throw IllegalArgumentException("${card.name}: input harus angka valid (chance='${card.chanceValue}', mult='${card.multValue}')")
                    }
                    // IDENTIK: if not (0.0 <= chance <= 1.0):
                    if (chance !in 0.0..1.0) {
                        throw IllegalArgumentException("Chance ${card.name} harus 0..1 (dapat: $chance)")
                    }
                    // IDENTIK: if mult <= 0:
                    if (mult <= 0) {
                        throw IllegalArgumentException("Multiplier ${card.name} harus > 0 (dapat: $mult)")
                    }
                    newChance[card.name] = chance
                    newMult[card.name] = mult
                }

                // ── Save to storage (IDENTIK main.py baris 2604-2605) ──
                withContext(Dispatchers.IO) {
                    storage.saveShopData(ShopData(berkali = newBerkali, sekali = newSekali))
                    storage.saveMutasiData(newChance, newMult)
                }

                // ⚡ Verifikasi: cek file benar-benar tersimpan di internal storage
                val (shopExists, mutasiExists) = withContext(Dispatchers.IO) {
                    storage.checkCustomDataExists()
                }
                val verifyMsg = if (shopExists && mutasiExists) {
                    "✓ Tersimpan & terverifikasi di internal storage.\n" +
                    "  • ${newBerkali.size} tanaman berkali + ${newSekali.size} tanaman sekali\n" +
                    "  • ${newChance.size} mutasi (chance + multiplier)\n" +
                    "  • File: shop_custom.json + mutasi_custom.json\n" +
                    "Data ini akan otomatis dimuat saat aplikasi dibuka kembali."
                } else {
                    "⚠ Perubahan disimpan tapi verifikasi gagal. Coba restart aplikasi."
                }

                _uiState.update { it.copy(
                    isSaving = false,
                    infoMessage = verifyMsg,
                    onSaveSuccess = true,
                ) }
            } catch (e: IllegalArgumentException) {
                _uiState.update { it.copy(
                    isSaving = false,
                    errorMessage = "Validasi Gagal: ${e.message}",
                ) }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isSaving = false,
                    errorMessage = "Gagal menyimpan: ${e.message}",
                ) }
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  Reset to default — IDENTIK dengan main.py reset_to_default()
    // ═══════════════════════════════════════════════════════════════
    fun resetToDefault() {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true, errorMessage = null, infoMessage = null) }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    // IDENTIK: reset_all_to_default() akan hapus file & return default
                    storage.resetAllToDefault()
                }
                // Reload editor dari default
                loadEditorData()
                _uiState.update { it.copy(
                    isSaving = false,
                    infoMessage = "Semua data tanaman & mutasi dikembalikan ke nilai bawaan.",
                    onResetSuccess = true,
                ) }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isSaving = false,
                    errorMessage = "Gagal reset: ${e.message}",
                ) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /** Hapus infoMessage (dipanggil saat user klik OK di popup). */
    fun clearInfo() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    /**
     * Reset flag onSaveSuccess TANPA menghapus infoMessage.
     * Dipanggil oleh LaunchedEffect untuk trigger reload simulation data,
     * tapi popup info tetap visible sampai user klik OK.
     */
    fun acknowledgeSaveSuccess() {
        _uiState.update { it.copy(onSaveSuccess = false) }
    }

    /** Reset flag onResetSuccess TANPA menghapus infoMessage. */
    fun acknowledgeResetSuccess() {
        _uiState.update { it.copy(onResetSuccess = false) }
    }

    /**
     * Cek apakah data custom ada di internal storage (untuk verifikasi save berhasil).
     * Return: Pair(shopCustomExists, mutasiCustomExists)
     */
    fun verifyCustomDataExists(): Pair<Boolean, Boolean> {
        return storage.checkCustomDataExists()
    }

    /** Reload editor data (dipanggil saat masuk tab Katalog). */
    fun reload() {
        loadEditorData()
    }

    // ── Helper ───────────────────────────────────────────────────────
    private fun asString(v: Any?): String = when (v) {
        is String -> v
        is Number -> v.toString()
        null -> ""
        else -> v.toString()
    }
}
