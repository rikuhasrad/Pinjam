# PinjolPlugin

Plugin Minecraft (Spigot/Paper) untuk sistem "pinjaman online" yang terhubung
ke economy EssentialsX lewat Vault.

## ⚠️ PENTING — plugin ini BELUM berupa file .jar

Saya menulis **seluruh source code Java + konfigurasi**, tapi sandbox saya
tidak punya akses internet untuk mengunduh dependency (Paper API, Vault API)
dan meng-compile-nya jadi `.jar`. Jadi kamu perlu build sendiri — prosesnya
gampang, tinggal 1 perintah, dan tidak butuh ngoding sama sekali. Ikuti
langkah di bawah.

## Fitur

- `/pinjol` → buka GUI (menu klik) untuk pinjam/bayar
- `/pinjol <jumlah> <hari>` → ajukan pinjaman langsung lewat command
- `/pinjol bayar <jumlah>` → bayar cicilan/lunasi hutang
- `/pinjol info` → lihat status hutang
- `/pinjol edit` → **GUI khusus admin** (butuh `pinjol.admin`) untuk menambah/menghapus
  paket pinjaman (preset) yang muncul di GUI `/pinjol`, misal "100.000 / 10 hari" —
  tinggal klik tombol +/- buat atur jumlah & jangka waktu, lalu "Simpan Preset Baru"
- Bunga otomatis (`loan.interest-percent` di config.yml)
- Kalau telat bayar setelah jatuh tempo, sistem otomatis berurutan:
  1. Coba tarik saldo (denda) langsung dari balance player
  2. Kalau saldo kurang, sita & "jual" barang berharga di inventory (diamond, emerald, dll — bisa diatur)
  3. Kalau masih belum lunas juga → **penjara** (teleport ke lokasi penjara & dikunci sampai lunas)
- `/pinjoladmin bebaskan <player>` — hapus paksa hutang + bebaskan dari penjara
- `/pinjoladmin setpenjara` — set lokasi penjara ke posisi kamu berdiri sekarang
- `/pinjoladmin reload` — reload config.yml

## Yang harus sudah terpasang di server

1. **Paper/Spigot** server
2. **Vault**
3. **EssentialsX** (untuk economy-nya)

Sudah disesuaikan untuk **Paper 26.2** (`pom.xml` pakai `paper-api 26.2.build.112-stable`,
`plugin.yml` pakai `api-version: '26.2'`). Kalau server kamu nanti update ke drop
26.3 dst, cek build terbaru di https://papermc.io/downloads/paper dan ganti nilai
`<version>` di `pom.xml`.

## Cara build jadi .jar lewat GitHub Actions (tanpa install apa-apa)

Sudah disiapkan workflow di `.github/workflows/build.yml` yang otomatis
meng-compile project ini jadi `.jar` pakai GitHub, kamu tinggal push doang.

1. Buat repository baru di GitHub (bisa **private**), lalu upload/push seluruh
   isi folder `PinjolPlugin/` ini ke repo tersebut (termasuk folder `.github/`).
   - Paling gampang lewat web: buka repo baru di github.com → "Add file" →
     "Upload files" → drag semua isi folder ini → Commit.
   - Atau lewat git di terminal:
     ```
     cd PinjolPlugin
     git init
     git add .
     git commit -m "initial commit"
     git branch -M main
     git remote add origin https://github.com/USERNAME/NAMA-REPO.git
     git push -u origin main
     ```
2. Begitu ke-push, buka tab **Actions** di repo GitHub kamu — workflow
   "Build PinjolPlugin" otomatis jalan (butuh waktu ±1-2 menit).
3. Kalau sudah selesai (centang hijau ✅), klik run tersebut → scroll ke bagian
   **Artifacts** di bawah → download **PinjolPlugin-jar** (berupa file .zip
   berisi `PinjolPlugin.jar`).
4. Extract, ambil `PinjolPlugin.jar`, taruh di folder `plugins/` server kamu,
   restart server.
5. Edit `plugins/PinjolPlugin/config.yml` sesuai kebutuhan (jumlah min/max,
   bunga, lokasi penjara — atau tinggal pakai `/pinjoladmin setpenjara` in-game),
   lalu `/pinjoladmin reload` atau restart lagi.

**Tips:** kalau mau .jar otomatis muncul di halaman "Releases" GitHub (bukan
cuma di tab Actions), bikin tag versi:
```
git tag v1.0.0
git push --tags
```
Workflow akan otomatis membuat Release baru dengan `PinjolPlugin.jar` terlampir.

## Cara build manual di komputer sendiri (opsional)

Kalau tetap mau build lokal tanpa GitHub:
1. Install [Java JDK 25](https://adoptium.net/) dan [Maven](https://maven.apache.org/download.cgi)
2. Jalankan `mvn clean package` di folder project ini
3. Ambil jar di `target/PinjolPlugin.jar`

## Struktur project

```
PinjolPlugin/
├── pom.xml
├── src/main/java/com/pinjol/
│   ├── PinjolPlugin.java       (main class)
│   ├── Loan.java                (model data pinjaman)
│   ├── LoanManager.java         (simpan/load loans.yml)
│   ├── VaultHook.java           (koneksi ke economy EssentialsX)
│   ├── commands/
│   │   ├── PinjolCommand.java
│   │   └── PinjolAdminCommand.java
│   ├── gui/
│   │   ├── PinjolGUI.java
│   │   ├── PinjolGUIHolder.java
│   │   └── GUIListener.java
│   ├── jail/
│   │   ├── JailManager.java
│   │   └── JailListener.java
│   └── tasks/
│       └── LoanCheckTask.java
└── src/main/resources/
    ├── plugin.yml
    └── config.yml
```
