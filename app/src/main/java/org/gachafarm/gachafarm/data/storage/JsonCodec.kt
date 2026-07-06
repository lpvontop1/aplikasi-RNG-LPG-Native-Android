package org.gachafarm.gachafarm.data.storage

import org.json.JSONArray
import org.json.JSONObject

/**
 * Utility untuk encode/decode JSON menggunakan org.json (sudah ada di Android SDK).
 *
 * Menghasilkan struktur Map<String, Any> dan List<Map<String, Any>> agar
 * konsisten dengan pendekatan `_raw` dict di main.py — semua field mentah
 * dari JSON dipertahankan, sehingga editor katalog bisa menyimpan ulang
 * tanpa kehilangan data.
 */
object JsonCodec {

    // ═══════════════════════════════════════════════════════════════
    //  Parsing JSON string → Map<String, Any>
    // ═══════════════════════════════════════════════════════════════

    /** Parse JSON object string → Map<String, Any>. */
    fun parseJsonObject(jsonString: String): Map<String, Any> {
        val jo = JSONObject(jsonString)
        return jsonObjectToMap(jo)
    }

    /** Convert JSONObject → Map<String, Any> (recursively). */
    fun jsonObjectToMap(jo: JSONObject): Map<String, Any> {
        val map = LinkedHashMap<String, Any>()
        val keys = jo.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            map[key] = jsonValueToObject(jo.get(key))
        }
        return map
    }

    /** Convert JSONArray → List<Any> (recursively). */
    fun jsonArrayToList(ja: JSONArray): List<Any> {
        val list = ArrayList<Any>(ja.length())
        for (i in 0 until ja.length()) {
            list.add(jsonValueToObject(ja.get(i)))
        }
        return list
    }

    /** Convert any JSON value to Kotlin object (Map/List/String/Int/Double/Boolean/null). */
    private fun jsonValueToObject(v: Any): Any {
        return when (v) {
            is JSONObject -> jsonObjectToMap(v)
            is JSONArray -> jsonArrayToList(v)
            is String -> v
            is Int -> v
            is Long -> v
            is Double -> v
            is Boolean -> v
            JSONObject.NULL -> ""   // treat null as empty string (match Python .get default)
            else -> v.toString()
        }
    }

    /** Helper: ambil List<Map<String,Any>> dari root Map. */
    fun getListOfMaps(map: Map<String, Any>, key: String): List<Map<String, Any>> {
        @Suppress("UNCHECKED_CAST")
        val list = map[key] as? List<Any> ?: return emptyList()
        return list.mapNotNull {
            @Suppress("UNCHECKED_CAST")
            it as? Map<String, Any>
        }
    }

    /** Alias agar lebih readable di call site. */
    fun getAsListOfMaps(map: Map<String, Any>, key: String): List<Map<String, Any>> =
        getListOfMaps(map, key)

    // ═══════════════════════════════════════════════════════════════
    //  Encoding Map<String, Any> → JSON string
    // ═══════════════════════════════════════════════════════════════

    /** Convert Map<String, Any> → JSONObject (recursively). */
    fun mapToJsonObject(map: Map<String, Any>): JSONObject {
        val jo = JSONObject()
        for ((k, v) in map) {
            jo.put(k, objectToJsonValue(v))
        }
        return jo
    }

    /** Convert List<Any> → JSONArray (recursively). */
    fun listToJsonArray(list: List<Any>): JSONArray {
        val ja = JSONArray()
        for (item in list) {
            ja.put(objectToJsonValue(item))
        }
        return ja
    }

    /** Convert Kotlin object → JSON-compatible value. */
    private fun objectToJsonValue(v: Any?): Any {
        return when (v) {
            is Map<*, *> -> {
                @Suppress("UNCHECKED_CAST")
                mapToJsonObject(v as Map<String, Any>)
            }
            is List<*> -> {
                @Suppress("UNCHECKED_CAST")
                listToJsonArray(v as List<Any>)
            }
            is String -> v
            is Int -> v
            is Long -> v
            is Double -> v
            is Float -> v.toDouble()
            is Boolean -> v
            null -> JSONObject.NULL
            else -> v.toString()
        }
    }

    /** Pretty-print JSON dengan indent 2 (identik dengan json.dump indent=2 di Python). */
    fun toPrettyJson(root: Map<String, Any>): String {
        val jo = mapToJsonObject(root)
        return jo.toString(2)
    }

    /** Pretty-print JSON untuk ShopData. */
    fun shopDataToJson(shop: org.gachafarm.gachafarm.data.model.ShopData): String {
        val root = LinkedHashMap<String, Any>()
        root["tanaman_sekali_tanam_panen_berkali_kali"] = shop.berkali
        root["tanaman_sekali_tanam_sekali_panen"] = shop.sekali
        return toPrettyJson(root)
    }

    /** Pretty-print JSON untuk MutasiData. */
    fun mutasiDataToJson(chance: Map<String, Double>, multiplier: Map<String, Double>): String {
        val root = LinkedHashMap<String, Any>()
        // Convert Double → Any (akan diperlakukan sebagai Double oleh objectToJsonValue)
        root["chance"] = chance
        root["multiplier"] = multiplier
        return toPrettyJson(root)
    }
}
