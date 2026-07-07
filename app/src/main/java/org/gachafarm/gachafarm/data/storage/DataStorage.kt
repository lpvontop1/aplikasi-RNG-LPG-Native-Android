package org.gachafarm.gachafarm.data.storage

import android.content.Context
import org.gachafarm.gachafarm.data.constants.GameConstants
import org.gachafarm.gachafarm.data.model.MutasiData
import org.gachafarm.gachafarm.data.model.ShopData
import org.gachafarm.gachafarm.data.parser.ShopParser
import java.io.File

/**
 * Storage helper — PORT 1:1 dari main.py storage functions.
 *
 * Menggunakan internal storage Android (Context.filesDir) sebagai
 * pengganti `/data/data/<pkg>/files/` di Kivy/python-for-android.
 *
 * Path di Android native:
 *   <filesDir>/data/shop_custom.json
 *   <filesDir>/data/mutasi_custom.json
 *
 * Setara dengan Kivy:
 *   /data/data/<pkg>/files/data/shop_custom.json
 *   /data/data/<pkg>/files/data/mutasi_custom.json
 *
 * Sumber: main.py baris 627-784
 */
class DataStorage(private val context: Context) {

    // ═══════════════════════════════════════════════════════════════
    //  Path helpers — IDENTIK struktur dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py get_app_root_dir() / get_data_dir() / get_custom_*_path()

    /** <filesDir> — setara dengan get_app_root_dir() di Kivy. */
    private val appRootDir: File get() = context.filesDir

    /** <filesDir>/data — setara dengan get_data_dir(). */
    private val dataDir: File get() = File(appRootDir, "data").apply { mkdirs() }

    /** <filesDir>/data/shop_custom.json */
    private val customShopFile: File get() = File(dataDir, "shop_custom.json")

    /** <filesDir>/data/mutasi_custom.json */
    private val customMutasiFile: File get() = File(dataDir, "mutasi_custom.json")

    // ═══════════════════════════════════════════════════════════════
    //  Default shop data — IDENTIK dengan main.py load_default_shop_data()
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 694-703
    // Di Android native, aset dibaca dari `assets/` via AssetManager.

    /**
     * Baca shop.json bawaan dari assets APK.
     * IDENTIK dengan main.py load_default_shop_data().
     */
    fun loadDefaultShopData(): ShopData {
        val jsonString = context.assets.open("shop.json").bufferedReader().use { it.readText() }
        return ShopParser.parseShopJson(jsonString)
    }

    // ═══════════════════════════════════════════════════════════════
    //  Shop data load/save — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 706-727

    /**
     * Muat data tanaman:
     *   1. shop_custom.json (jika ada di internal storage)
     *   2. fallback ke shop.json bawaan (aset APK)
     *
     * IDENTIK dengan main.py load_shop_data().
     */
    fun loadShopData(): ShopData {
        if (customShopFile.exists()) {
            try {
                val jsonString = customShopFile.readText()
                return ShopParser.parseShopJson(jsonString)
            } catch (e: Exception) {
                // IDENTIK: korup — fallback ke default
                // (main.py menangkap json.JSONDecodeError & OSError)
            }
        }
        return loadDefaultShopData()
    }

    /**
     * Simpan data tanaman hasil edit ke internal storage.
     * IDENTIK dengan main.py save_shop_data().
     */
    fun saveShopData(data: ShopData) {
        val jsonString = JsonCodec.shopDataToJson(data)
        customShopFile.writeText(jsonString)
    }

    /**
     * Cek apakah file custom data ada di internal storage.
     * Dipakai untuk verifikasi bahwa save berhasil.
     * Return: Pair(shopCustomExists, mutasiCustomExists)
     */
    fun checkCustomDataExists(): Pair<Boolean, Boolean> {
        return Pair(customShopFile.exists(), customMutasiFile.exists())
    }

    /**
     * Dapatkan path absolut file custom data (untuk debugging/verifikasi).
     */
    fun getCustomShopPath(): String = customShopFile.absolutePath
    fun getCustomMutasiPath(): String = customMutasiFile.absolutePath

    // ═══════════════════════════════════════════════════════════════
    //  Mutasi data load/save — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 730-753

    /**
     * Muat data mutasi (chance + multiplier) dari internal storage.
     * Return: MutasiData(chance, multiplier).
     *
     * IDENTIK dengan main.py load_mutasi_data().
     */
    fun loadMutasiData(): MutasiData {
        if (customMutasiFile.exists()) {
            try {
                val jsonString = customMutasiFile.readText()
                val root = JsonCodec.parseJsonObject(jsonString)
                // IDENTIK: chance = d.get("chance", dict(DEFAULT_MUTASI))
                val chance = parseChanceMap(root)
                // IDENTIK: multiplier = d.get("multiplier", dict(DEFAULT_MULTIPLIER))
                val multiplier = parseMultiplierMap(root)
                return MutasiData(chance = chance, multiplier = multiplier)
            } catch (e: Exception) {
                // korup — fallback ke default
            }
        }
        // IDENTIK: return {"chance": dict(DEFAULT_MUTASI), "multiplier": dict(DEFAULT_MULTIPLIER)}
        return MutasiData(
            chance = GameConstants.DEFAULT_MUTASI.toMap(),
            multiplier = GameConstants.DEFAULT_MULTIPLIER.toMap(),
        )
    }

    /**
     * Simpan data mutasi hasil edit ke internal storage.
     * IDENTIK dengan main.py save_mutasi_data().
     */
    fun saveMutasiData(chance: Map<String, Double>, multiplier: Map<String, Double>) {
        val jsonString = JsonCodec.mutasiDataToJson(chance, multiplier)
        customMutasiFile.writeText(jsonString)
    }

    // ═══════════════════════════════════════════════════════════════
    //  Reset all to default — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 756-770

    /**
     * Hapus file custom (shop_custom.json & mutasi_custom.json).
     * Return Pair (shop_data, mutasi_data) yang merupakan nilai default.
     *
     * IDENTIK dengan main.py reset_all_to_default().
     */
    fun resetAllToDefault(): Pair<ShopData, MutasiData> {
        // IDENTIK: for p in (get_custom_shop_path(), get_custom_mutasi_path()):
        //             if os.path.exists(p): os.remove(p)
        for (f in listOf(customShopFile, customMutasiFile)) {
            try {
                if (f.exists()) f.delete()
            } catch (e: Exception) {
                // IDENTIK: pass (ignore OSError)
            }
        }
        // IDENTIK: return load_default_shop_data(), {"chance": ..., "multiplier": ...}
        return loadDefaultShopData() to MutasiData(
            chance = GameConstants.DEFAULT_MUTASI.toMap(),
            multiplier = GameConstants.DEFAULT_MULTIPLIER.toMap(),
        )
    }

    // ═══════════════════════════════════════════════════════════════
    //  init_active_mutasi — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 773-783

    /**
     * Sinkronkan ACTIVE_MUTASI & RARITY_MULTIPLIER dari storage.
     * Dipanggil saat startup.
     *
     * IDENTIK dengan main.py init_active_mutasi().
     *
     * Di Kotlin, tidak ada global mutable state — return pair (chance, multiplier)
     * yang akan di-pass ke Simulator.
     */
    fun initActiveMutasi(): Pair<Map<String, Double>, Map<String, Double>> {
        val data = loadMutasiData()
        // IDENTIK: ACTIVE_MUTASI = dict(DEFAULT_MUTASI)
        val activeMutasi = GameConstants.DEFAULT_MUTASI.toMutableMap()
        // IDENTIK: RARITY_MULTIPLIER = dict(DEFAULT_MULTIPLIER)
        val rarityMultiplier = GameConstants.DEFAULT_MULTIPLIER.toMutableMap()
        // IDENTIK: for k in DEFAULT_MUTASI:
        //             if k in data["chance"]: ACTIVE_MUTASI[k] = data["chance"][k]
        //             if k in data["multiplier"]: RARITY_MULTIPLIER[k] = data["multiplier"][k]
        for (k in GameConstants.DEFAULT_MUTASI.keys) {
            data.chance[k]?.let { activeMutasi[k] = it }
            data.multiplier[k]?.let { rarityMultiplier[k] = it }
        }
        return activeMutasi.toMap() to rarityMultiplier.toMap()
    }

    // ── Helper parsing untuk mutasi JSON ─────────────────────────────

    /** Parse map "chance" dari root JSON. Fallback ke DEFAULT_MUTASI. */
    private fun parseChanceMap(root: Map<String, Any>): Map<String, Double> {
        @Suppress("UNCHECKED_CAST")
        val raw = root["chance"] as? Map<String, Any> ?: return GameConstants.DEFAULT_MUTASI.toMap()
        val result = LinkedHashMap<String, Double>()
        for ((k, v) in GameConstants.DEFAULT_MUTASI) {
            result[k] = (raw[k] as? Number)?.toDouble() ?: v
        }
        return result
    }

    /** Parse map "multiplier" dari root JSON. Fallback ke DEFAULT_MULTIPLIER. */
    private fun parseMultiplierMap(root: Map<String, Any>): Map<String, Double> {
        @Suppress("UNCHECKED_CAST")
        val raw = root["multiplier"] as? Map<String, Any> ?: return GameConstants.DEFAULT_MULTIPLIER.toMap()
        val result = LinkedHashMap<String, Double>()
        for ((k, v) in GameConstants.DEFAULT_MULTIPLIER) {
            result[k] = (raw[k] as? Number)?.toDouble() ?: v
        }
        return result
    }
}
