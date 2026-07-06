package org.gachafarm.gachafarm.ui.simulation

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
import org.gachafarm.gachafarm.data.model.Plant
import org.gachafarm.gachafarm.data.model.SimulasiOutput
import org.gachafarm.gachafarm.data.parser.ShopParser
import org.gachafarm.gachafarm.data.storage.DataStorage
import org.gachafarm.gachafarm.simulation.Simulator
import org.gachafarm.gachafarm.util.Format
import java.util.Calendar

/**
 * ViewModel untuk tab Simulasi.
 *
 * Mengelola state:
 *   - List tanaman berkali & sekali
 *   - Kategori & tanaman yang dipilih
 *   - Input: datetime, iterasi, alpha slider
 *   - Hasil simulasi
 *   - Loading state
 *
 * Logika simulasi didelegasikan ke Simulator (port 1:1 dari main.py).
 */
class SimulationViewModel(app: Application) : AndroidViewModel(app) {

    private val storage = DataStorage(app)

    // ── State UI ──────────────────────────────────────────────────
    data class UiState(
        // Data tanaman (loaded dari storage)
        val plantsBerkali: List<Plant> = emptyList(),
        val plantsSekali: List<Plant> = emptyList(),

        // Pilihan user
        val currentCategory: String = "",      // "berkali" / "sekali"
        val currentPlants: List<Plant> = emptyList(),
        val selectedPlant: Plant? = null,

        // Input
        val dtInput: String = Format.nowString(),
        val iterInput: String = "10",
        val alphaSliderValue: Int = 0,    // -100..100 (akan dibagi 100 → -1.0..+1.0)
        val harvestTime: Calendar? = null,

        // Hasil simulasi
        val result: SimulasiOutput? = null,
        val resultPlant: Plant? = null,
        val resultIterasi: Int = 0,

        // Status
        val isSimulating: Boolean = false,
        val errorMessage: String? = null,
        val infoMessage: String? = null,
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // Simulator instance (chance & multiplier di-load dari storage)
    private var simulator: Simulator? = null

    init {
        loadInitialData()
    }

    // ═══════════════════════════════════════════════════════════════
    //  Initial load — IDENTIK dengan main.py build() + _post_build()
    // ═══════════════════════════════════════════════════════════════
    private fun loadInitialData() {
        // IDENTIK dengan main.py init_active_mutasi()
        val (activeMutasi, rarityMultiplier) = storage.initActiveMutasi()
        simulator = Simulator(activeMutasi, rarityMultiplier)

        // IDENTIK dengan main.py load_shop_data() + build_plant_info
        val shop = storage.loadShopData()
        val (berkali, sekali) = ShopParser.buildAllPlants(shop)

        _uiState.update { it.copy(
            plantsBerkali = berkali,
            plantsSekali = sekali,
        ) }
    }

    /** Reload data setelah save di Catalog (chance/multiplier mungkin berubah). */
    fun reloadAfterCatalogSave() {
        loadInitialData()
        // Refresh current plants & selected plant
        val state = _uiState.value
        val currentPlants = if (state.currentCategory == "berkali") state.plantsBerkali
                            else if (state.currentCategory == "sekali") state.plantsSekali
                            else emptyList()
        // Re-find selected plant by nama+tier (IDENTIK dengan main.py save_all_edits)
        val newSelected = state.selectedPlant?.let { old ->
            currentPlants.find { it.nama == old.nama && it.tier == old.tier }
        }
        _uiState.update { it.copy(
            currentPlants = currentPlants,
            selectedPlant = newSelected,
            harvestTime = newSelected?.let { p ->
                Format.hitungWaktuPanen(state.dtInput, p.durasi)
            },
        ) }
    }

    // ═══════════════════════════════════════════════════════════════
    //  Event handlers — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════

    /** IDENTIK dengan main.py _on_category_change(). */
    fun onCategoryChange(text: String) {
        if (text.isEmpty() || text == "Pilih kategori") return
        val category = if (text.contains("Berkali")) "berkali" else "sekali"
        val plants = if (category == "berkali") _uiState.value.plantsBerkali
                     else _uiState.value.plantsSekali
        _uiState.update { it.copy(
            currentCategory = category,
            currentPlants = plants,
            selectedPlant = null,
            harvestTime = null,
            result = null,    // clear results
        ) }
    }

    /** IDENTIK dengan main.py _on_plant_change(). */
    fun onPlantChange(text: String) {
        if (text.isEmpty() || text == "Pilih tanaman" || text == "Pilih kategori dulu") return
        // Parse format: "[E] Abelmoschus (Okra)"
        try {
            val closeBracket = text.indexOf("]")
            if (closeBracket < 0) return
            val tier = text.substring(1, closeBracket)
            val nama = text.substring(closeBracket + 2).trim()
            val plant = _uiState.value.currentPlants.find {
                it.nama == nama && it.tier == tier
            }
            if (plant != null) {
                val ht = Format.hitungWaktuPanen(_uiState.value.dtInput, plant.durasi)
                _uiState.update { it.copy(
                    selectedPlant = plant,
                    harvestTime = ht,
                ) }
            }
        } catch (e: Exception) {
            // IDENTIK: return (ignore)
        }
    }

    /** IDENTIK dengan main.py _on_dt_change(). */
    fun onDtChange(text: String) {
        val plant = _uiState.value.selectedPlant ?: return
        val ht = Format.hitungWaktuPanen(text, plant.durasi)
        _uiState.update { it.copy(
            dtInput = text,
            harvestTime = ht,
        ) }
    }

    /** IDENTIK dengan main.py _on_alpha_change(). */
    fun onAlphaChange(value: Int) {
        _uiState.update { it.copy(alphaSliderValue = value) }
    }

    fun onIterChange(text: String) {
        _uiState.update { it.copy(iterInput = text) }
    }

    // ═══════════════════════════════════════════════════════════════
    //  Run simulation — IDENTIK dengan main.py run_simulation()
    // ═══════════════════════════════════════════════════════════════
    fun runSimulation() {
        val state = _uiState.value
        if (state.isSimulating) return
        val plant = state.selectedPlant ?: run {
            _uiState.update { it.copy(errorMessage = "Pilih tanaman terlebih dahulu!") }
            return
        }
        val iterasi = try {
            state.iterInput.toInt().also {
                if (it < 1 || it > 100_000) throw IllegalArgumentException()
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(errorMessage = "Iterasi harus 1 - 100.000!") }
            return
        }
        val userAlpha = state.alphaSliderValue / 100.0

        _uiState.update { it.copy(isSimulating = true) }

        // IDENTIK: threading.Thread + Clock.schedule_once
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.Default) {
                    simulator!!.simulate(plant, iterasi, userAlpha)
                }
                _uiState.update { it.copy(
                    isSimulating = false,
                    result = result,
                    resultPlant = plant,
                    resultIterasi = iterasi,
                ) }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isSimulating = false,
                    errorMessage = "Simulasi gagal: ${e.message}",
                ) }
            }
        }
    }

    /** Clear error message. */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /** Clear info message. */
    fun clearInfo() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    /** Reset form — IDENTIK dengan main.py reset_all(). */
    fun resetForm() {
        _uiState.update { it.copy(
            currentCategory = "",
            currentPlants = emptyList(),
            selectedPlant = null,
            harvestTime = null,
            dtInput = Format.nowString(),
            iterInput = "10",
            alphaSliderValue = 0,
            result = null,
            resultPlant = null,
            resultIterasi = 0,
        ) }
    }

    /** Helper: format current countdown string. */
    fun getCountdownText(): String = Format.formatCountdown(_uiState.value.harvestTime)

    /** Helper: format harvest time string. */
    fun getHarvestText(): String = Format.formatDatetimeId(_uiState.value.harvestTime)
}
