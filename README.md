# AnkiKlon

Aplikasi flashcard spaced-repetition ala Anki, dibangun dari nol dengan Kotlin + Jetpack Compose + Room.
Bukan kode dari Anki asli (Anki open source tapi memakai Rust/Python + lisensi AGPL) — ini adalah **implementasi ulang** konsep inti Anki (algoritma SM-2, dek, kartu, review harian) dengan arsitektur ringan sendiri.

## Fitur
- Buat / hapus **dek** flashcard
- Tambah / hapus **kartu** (depan & belakang) per dek
- **Review harian** dengan kartu yang jatuh tempo (due) saja
- Algoritma **SM-2** (prinsip sama dengan scheduler Anki): 4 tombol penilaian — Lagi, Sulit, Bagus, Mudah — yang mengatur interval pengulangan berikutnya secara otomatis
- Penyimpanan lokal dengan **Room** (SQLite), data tetap ada walau aplikasi ditutup
- UI minimalis Material 3, tanpa dependency berat (tanpa Glide/Coil/Dagger/dll) supaya ukuran APK kecil

## Cara build
1. Buka folder ini di **Android Studio** (Koala/2024.1+ direkomendasikan).
2. Biarkan Gradle sync otomatis mengunduh dependency.
3. Klik Run ▶, atau jalankan dari terminal:
   ```
   ./gradlew assembleRelease
   ```
   APK hasil build ada di `app/build/outputs/apk/release/`.

## Struktur proyek
```
app/src/main/java/com/ankiklon/app/
├── data/           # Entity (Deck, Card), DAO, Room database
├── srs/            # Algoritma SM-2 (Sm2.kt)
├── ui/             # Layar Compose: daftar dek, daftar kartu, sesi review
├── MainActivity.kt # Navigasi antar layar (state sederhana, tanpa library nav berat)
└── MainViewModel.kt
```

## Pengembangan lanjutan yang bisa ditambahkan
- Import/export `.apkg` (format asli Anki) — perlu parser ZIP + SQLite khusus
- Statistik & grafik progres belajar
- Dukungan gambar/audio pada kartu
- Mode cloze deletion (isian kosong)
- Sinkronisasi cloud
