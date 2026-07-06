# GachaFarm Simulator — Android Native (Kotlin + Jetpack Compose)

Konversi dari aplikasi Kivy (Python) ke Android Native.
Logika simulasi & katalog **IDENTIK** dengan versi asli.

## 📦 Spesifikasi

- **Package**: `org.gachafarm.gachafarm`
- **Version**: 1.0.0
- **Min Android**: 10 (API 29)
- **Target Android**: 14 (API 34)
- **Language**: Kotlin 1.9.24
- **UI**: Jetpack Compose (Material 3)
- **Architecture**: MVVM (ViewModel + StateFlow)
- **Storage**: Internal Storage (JSON files)
- **Theme**: Dark (identik dengan versi Kivy)

## 📁 Struktur Project

```
GachaFarmNative/
├── build.gradle.kts                    # Root build script
├── settings.gradle.kts                 # Project settings
├── gradle.properties                   # Gradle config
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties   # Wrapper version (8.7)
├── gradlew                             # Unix wrapper script
├── gradlew.bat                         # Windows wrapper script
└── app/
    ├── build.gradle.kts                # App build script
    ├── proguard-rules.pro              # ProGuard rules
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/
        │   ├── values/
        │   │   ├── strings.xml
        │   │   ├── themes.xml
        │   │   └── colors.xml
        │   ├── assets/
        │   │   └── shop.json           # Data tanaman bawaan (110 tanaman)
        │   ├── drawable/
        │   │   ├── ic_launcher_background.xml
        │   │   └── ic_launcher_foreground.xml
        │   └── mipmap-anydpi-v26/
        │       ├── ic_launcher.xml
        │       └── ic_launcher_round.xml
        └── java/org/gachafarm/gachafarm/
            ├── GachaFarmApp.kt         # Application class
            ├── MainActivity.kt         # Activity + TabRow
            ├── data/
            │   ├── model/
            │   │   ├── Plant.kt
            │   │   ├── MutasiData.kt
            │   │   ├── ShopData.kt
            │   │   └── SimulationResult.kt
            │   ├── parser/
            │   │   └── ShopParser.kt   # Regex parsing (identik Python)
            │   ├── storage/
            │   │   ├── JsonCodec.kt    # JSON encode/decode
            │   │   └── DataStorage.kt  # Internal storage I/O
            │   └── constants/
            │       └── GameConstants.kt # DEFAULT_MUTASI, RARITY_COLORS, dll
            ├── simulation/
            │   ├── Distribution.kt     # Poisson, exponential, mutation algo
            │   └── Simulator.kt        # simulasi_berkali, simulasi_sekali
            ├── ui/
            │   ├── theme/
            │   │   ├── Color.kt        # Dark theme colors
            │   │   ├── Type.kt         # Monospace typography
            │   │   └── Theme.kt        # MaterialTheme setup
            │   ├── components/
            │   │   └── CommonComponents.kt  # Card, StatCell, DataTable
            │   ├── simulation/
            │   │   ├── SimulationViewModel.kt
            │   │   └── SimulationScreen.kt
            │   └── catalog/
            │       ├── CatalogViewModel.kt
            │       └── CatalogScreen.kt
            └── util/
                └── Format.kt           # format_gram, format_ribuan, dll
```

## 🔨 Cara Build

### Opsi 1: Android Studio (Recommended)

1. **Install Android Studio** (Hedgehog 2023.1.1 atau newer)
   - Download: https://developer.android.com/studio
   - Pastikan Android SDK 34 & Build Tools 34 terinstall

2. **Buka project:**
   - File → Open → pilih folder `GachaFarmNative/`
   - Android Studio akan auto-generate `gradle-wrapper.jar` & `local.properties`
   - Tunggu Gradle sync selesai (5-10 menit untuk pertama kali)

3. **Build APK:**
   - Build → Build Bundle(s) / APK(s) → Build APK(s)
   - APK akan muncul di: `app/build/outputs/apk/debug/app-debug.apk`

### Opsi 2: Command Line (Linux/Mac)

1. **Prasyarat:**
   - JDK 17 (Temurin recommended)
   - Android SDK 34 + Build Tools 34
   - Set `ANDROID_HOME` env var

2. **Generate gradle-wrapper.jar** (jika belum ada):
   ```bash
   # Jika sudah punya gradle terinstall:
   gradle wrapper --gradle-version 8.7

   # Atau copy dari project Android lain:
   cp /path/to/other/project/gradle/wrapper/gradle-wrapper.jar gradle/wrapper/
   ```

3. **Build APK:**
   ```bash
   export JAVA_HOME=/path/to/jdk-17
   export PATH=$JAVA_HOME/bin:$PATH
   export ANDROID_HOME=/path/to/android/sdk

   ./gradlew assembleDebug
   ```

4. **APK akan muncul di:**
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

### Opsi 3: Install ke device

```bash
# Enable USB debugging di HP Android 10+
adb install app/build/outputs/apk/debug/app-debug.apk
```

Atau transfer file APK ke HP dan install manual (enable "Install from unknown sources").

## 🎮 Cara Pakai

1. Buka app "GachaFarm Simulator"
2. Tab **Simulasi**:
   - Pilih kategori tanaman (Berkali-kali / Sekali Panen)
   - Pilih tanaman dari list
   - Set waktu tanam (opsional)
   - Set jumlah iterasi (1-100.000)
   - Set luck (alpha slider -1.0 s/d +1.0)
   - Tap "JALANKAN SIMULASI"
   - Hasil: statistik, mutasi, tabel detail, grand total
3. Tab **Katalog**:
   - Edit field tanaman (nama, tier, durasi, harga, dll)
   - Edit chance & multiplier mutasi
   - Tap "SIMPAN" untuk apply changes
   - Tap "RESET" untuk kembalikan ke default

## ✅ Logika yang DIPERTAHANKAN (identik dengan versi Kivy)

Berikut adalah logika yang **TIDAK diubah** — port 1:1 dari `main.py`:

### Algoritma Distribusi (`Distribution.kt`)
- `getPoissonRandom()` — Knuth algorithm + normal approximation untuk mean > 30
- `generateFruitCount()` — Poisson dengan luck weighting
- `userAlphaToInternal()` — alpha conversion (-1.0→0.001, 0→0.125, +1.0→2.0)
- `kalkulasiBeratEksponensial()` — exponential distribution
- `kalkulasiHargaDinamis()` — dynamic pricing based on weight
- `simulasiMutasi()` — mutation simulation dengan chance aktif

### Simulasi Utama (`Simulator.kt`)
- `simulasiBerkali()` — simulasi tanaman panen berkali-kali
- `simulasiSekali()` — simulasi tanaman panen sekali

### Parsing (`ShopParser.kt`)
- `parsePanenRange()` — regex `(\d+)\s*-\s*(\d+)\s*(.+)`
- `parseBeratRataRata()` — regex `([\d.]+)\s*(gram|kg)\s*/\s*(.+)`
- `parseHargaJual()` — regex `([\d.]+)`
- `parseDurasi()` — regex `([\d.]+)`
- `parseHasilPanen()` — regex `([\d.]+)\s*(kg|gr|g)\b`
- `buildPlantInfo()` — build objek Plant dari raw JSON

### Storage (`DataStorage.kt`)
- `loadShopData()` — load dari custom.json, fallback ke assets/shop.json
- `saveShopData()` — simpan ke internal storage
- `loadMutasiData()` — load chance & multiplier
- `saveMutasiData()` — simpan chance & multiplier
- `resetAllToDefault()` — hapus file custom
- `initActiveMutasi()` — sync active state dari storage

### Constants (`GameConstants.kt`)
- `DEFAULT_MUTASI` — 12 jenis mutasi dengan chance default
- `DEFAULT_MULTIPLIER` — 12 multiplier default
- `RARITY_COLORS` — warna untuk setiap mutasi
- `TIER_COLORS` — warna untuk setiap tier (E/D/C/B/A)

### Format Helpers (`Format.kt`)
- `formatGram()` — format berat (gram/kg)
- `formatRibuan()` — format ribuan dengan pemisah titik
- `hitungWaktuPanen()` — hitung waktu panen dari datetime input
- `formatDatetimeId()` — format datetime Indonesian
- `formatCountdown()` — format countdown (Xj Ym Zd)
- `alphaLabel()` / `alphaLabelColorHex()` / `getAlphaSublabel()` — label untuk alpha slider

## 🔄 Perubahan dari Kivy → Android Native

Yang **berubah** (hanya infrastruktur, bukan logika):
- Python → Kotlin (syntax)
- Kivy UI widgets → Jetpack Compose
- `threading.Thread` → `viewModelScope.launch(Dispatchers.Default)`
- `Clock.schedule_once` → `StateFlow.update`
- Global `ACTIVE_MUTASI` / `RARITY_MULTIPLIER` → pass sebagai parameter ke `Simulator`
- File path `/data/data/<pkg>/files/` → `Context.filesDir`
- `random.random()` (Python) → `Random.nextDouble()` (Kotlin) — PRNG berbeda, distribusi sama

Yang **TIDAK berubah**:
- ✅ Semua algoritma simulasi (Poisson, exponential, mutation)
- ✅ Semua rumus perhitungan (harga dinamis, berat eksponensial)
- ✅ Semua konstanta (DEFAULT_MUTASI, DEFAULT_MULTIPLIER, dll)
- ✅ Semua regex parsing
- ✅ Struktur data shop.json (42 berkali + 68 sekali = 110 tanaman)
- ✅ Logika save/reset katalog
- ✅ Format output (gram, ribuan, datetime ID, countdown)

## 🐛 Troubleshooting

### Build gagal: "gradle-wrapper.jar not found"
- Buka project di Android Studio (auto-generate)
- Atau jalankan `gradle wrapper` di folder project

### Build gagal: "SDK location not found"
- Set `ANDROID_HOME` env var ke path Android SDK
- Atau buat `local.properties` dengan: `sdk.dir=/path/to/android/sdk`

### Build gagal: "JDK 17 required"
- Install JDK 17 (Temurin recommended)
- Set `JAVA_HOME` ke path JDK 17

### App crash di startup
- Pastikan minSdk = 29 (Android 10)
- Cek logcat: `adb logcat | grep GachaFarm`

### Data tanaman hilang setelah edit
- Cek `Context.filesDir/data/shop_custom.json` via Device File Explorer
- Tekan tombol "RESET" di tab Katalog untuk kembalikan ke default

## 📞 Notes

- Aplikasi ini adalah konversi 1:1 dari Kivy (Python) ke Kotlin (Android Native)
- Logika simulasi DIPERTAHANKAN persis — hanya UI & infrastruktur yang berubah
- Theme dark (#07090b bg, #22c55e green accent, monospace font) identik dengan Kivy
- Data shop.json (110 tanaman + 12 mutasi) disertakan di `assets/`
