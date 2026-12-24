# Panduan Publikasi Google Play Store — Toko Buku Sahabat Nabi (Aksara)

Dokumen ini berisi seluruh data siap salin (*copy-paste*) dan langkah rilis aplikasi Android **`com.Toko_buku_sahabat_nabi`** ke **Google Play Console**.

---

## 1. Berkas & Aset Siap Upload

1. **Android App Bundle (`.aab`) bertanda tangan Release + R8**
   - Unduh dari tab **GitHub Actions → Build & Publish Play Store AAB** → bagian **Artifacts**:
     - `TokoBukuSahabatNabi-v<versi>-playstore.aab` ← **file ini yang diunggah ke Play Console**
     - `mapping.txt` ← *(opsional, untuk simbolikasi crash R8 di Play Console)*
2. **Ikon Aplikasi Hi-Res (512 × 512 px):** [`playstore/icon-512.png`](icon-512.png)
3. **Feature Graphic (1024 × 500 px):** [`playstore/feature-graphic-1024x500.png`](feature-graphic-1024x500.png)
4. **URL Kebijakan Privasi (Aktif HTTPS):**
   `https://tokobukusahabatnabi.web-id.id/privacy-policy.html`
5. **Screenshot HP Android (minimal 2–4 gambar):**
   - Instal `TokoBukuSahabatNabi-latest.apk` di HP Android Anda, lalu ambil 4 screenshot asli layar:
     1. Halaman **Katalog & Pilihan Editor**
     2. Halaman **Detail Buku / Intip Bab 1 & Tawar Harga**
     3. Halaman **Kurator Buku Pintar**
     4. Halaman **Jual Buku Auto-ISBN / Keranjang**

---

## 2. Teks Listing Toko (Bahasa Indonesia — Siap Copy-Paste)

### Nama Aplikasi *(maks. 30 karakter)*
```text
Toko Buku Sahabat Nabi
```

### Deskripsi Singkat *(maks. 80 karakter)*
```text
Pasar buku baru, preloved & kolektor dengan Kurator Pintar & Intip Bab 1.
```

### Deskripsi Lengkap *(maks. 4.000 karakter)*
```text
Toko Buku Sahabat Nabi (Aksara) adalah aplikasi pasar buku baru bersegel, preloved mulus, dan edisi kolektor dengan antarmuka editorial yang hangat, cepat, dan nyaman dibaca di HP Android.

FITUR UNGGULAN
• Katalog Editorial & Sampul Buku 3D: Telusuri koleksi buku terkurasi lengkap dengan pencarian cepat (judul, penulis, ISBN, kota, penjual), filter kategori, kondisi fisik, hemat ≥30%, bisa tawar, dan rentang harga.
• Kurator Buku Pintar: Jawab 3 pertanyaan singkat (tujuan baca, ketebalan halaman, dan anggaran) untuk mendapatkan rekomendasi buku lengkap dengan skor % Cocok.
• Intip Bab 1 & Tawar Harga Langsung: Baca pratinjau kutipan Bab 1 dengan pengaturan ukuran huruf (A- / A+), lihat laporan cek kondisi fisik dan ulasan pembaca, serta ajukan tawar harga instan untuk buku preloved maupun kolektor.
• Jual Buku dalam 30 Detik: Dilengkapi deteksi cepat ISBN-13, estimator saran harga cepat laku, kalkulasi estimasi terima bersih penjual, pemilihan warna sampul, dan pratinjau langsung.
• Akun Pengguna / Penjual & Rak Saya: Daftar sebagai perorangan atau pustaka/toko buku, kelola Wishlist, Lapak Saya, dan riwayat Pesanan Saya beserta fitur berbagi ringkasan pesanan.
• Keranjang Belanja & Promo: Diskon paket otomatis 5% untuk pembelian 2+ buku, progres gratis ongkir reguler (≥ Rp 150.000), serta dukungan kode promo (AKSARA10 & ONGKIRFREE).
• Panel Admin Terintegrasi: Pengelola toko dapat menambah/mengedit buku, mengatur stok eksemplar, memantau penjual terdaftar, serta memperbarui status pesanan.
• Mendukung Mode Terang & Gelap (Dark Mode) dan seluruh data tersimpan secara lokal di perangkat Anda.
```

### Kategori & Kontak
- **Jenis Aplikasi:** Aplikasi (*App*) — Gratis (*Free*)
- **Kategori:** `Belanja` (*Shopping*) atau `Buku & Referensi` (*Books & Reference*)
- **Email Pengembang:** `reeennnooo@gmail.com`
- **Website:** `https://tokobukusahabatnabi.web-id.id/`
- **Kebijakan Privasi:** `https://tokobukusahabatnabi.web-id.id/privacy-policy.html`

---

## 3. Pengisian Form Policy di Play Console (App Content)

| Bagian Play Console | Jawaban yang Direkomendasikan |
|---|---|
| **Privacy Policy** | `https://tokobukusahabatnabi.web-id.id/privacy-policy.html` |
| **App Access (Akses Aplikasi)** | Pilih *"All or some functionality is restricted"* agar reviewer bisa menguji Panel Penjual & Panel Admin, lalu berikan kredensial demo:<br>• **Penjual Demo:** `pustaka@sahabatnabi.id` / Kata sandi: `123456`<br>• **Panel Admin (PIN):** `admin123` |
| **Ads (Iklan)** | **No**, aplikasi ini tidak menampilkan iklan. |
| **Content Rating (IARC)** | Isi kuesioner sesuai fakta (tanpa kekerasan, perjudian, konten dewasa, atau interaksi sosial publik) → hasil rating **3+ / Everyone**. |
| **Target Audience** | Pilih **13–15, 16–17, 18 and over** (jangan centang anak di bawah 13 tahun agar tidak terkena kebijakan Families). |
| **Data Safety (Keamanan Data)** | **Does your app collect or share any of the required user data types?** → Pilih **No** (seluruh data hanya tersimpan lokal di perangkat, tidak dikirim ke server eksternal). |
| **Government Apps / Financial Features / Health** | Bukan aplikasi pemerintah, keuangan, maupun kesehatan (**No**). |

---

## 4. Langkah Upload Pertama ke Google Play Console

1. Buka [Google Play Console](https://play.google.com/console) → klik **Create app (Buat aplikasi)**.
2. Masukkan nama **`Toko Buku Sahabat Nabi`**, bahasa default **Indonesian (Indonesia)**, jenis **App**, **Free**, lalu klik **Create app**.
3. Lengkapi seluruh checklist di menu **App content** (tabel di bagian 3 di atas) dan **Main store listing** (bagian 1 & 2).
4. Buka **Testing → Internal testing** (atau **Closed testing** bila akun Personal baru yang mensyaratkan 12 tester selama 14 hari sebelum Production).
5. Klik **Create new release**:
   - Aktifkan **Play App Signing** (otomatis default di Play Console).
   - Upload berkas **`TokoBukuSahabatNabi-v<versi>-playstore.aab`** yang diunduh dari GitHub Actions Artifacts.
   - *(Opsional)* Upload `mapping.txt` pada menu *ReTrace mapping file*.
   - Isi **Release notes** lalu klik **Next → Save → Roll out**.

---

## 5. Mengaktifkan Auto-Upload dari GitHub Actions ke Play Console *(Opsional — setelah upload pertama selesai)*

Google Play API mengharuskan **upload `.aab` pertama dilakukan 1 kali secara manual** di Play Console agar aplikasi terdaftar. Setelah itu, Anda bisa mengotomatiskan rilis berikutnya langsung dari GitHub Actions:

1. Di Google Cloud Console (yang terhubung dengan Play Console), aktifkan **Google Play Android Developer API**.
2. Buat **Service Account**, lalu unduh kunci JSON-nya.
3. Di **Google Play Console → Users and permissions → Invite new users**, tambahkan email Service Account tersebut dan berikan izin **Release manager / Releases** untuk aplikasi `Toko Buku Sahabat Nabi`.
4. Di GitHub repository `reeennnooo/Tokobukusahabatnabi`, buka **Settings → Secrets and variables → Actions → New repository secret**:
   - Name: `PLAY_SERVICE_ACCOUNT_JSON`
   - Value: isi penuh file JSON Service Account tadi.
5. Untuk merilis versi baru ke Play Store, cukup buka tab **Actions → Build & Publish Play Store AAB → Run workflow**, pilih `upload_to_play = true`, pilih track (`internal` / `alpha` / `beta` / `production`), dan klik **Run workflow**!

---

## 6. Cadangan Upload Keystore (PENTING!)

Upload Keystore PKCS#12 (`upload-keystore.p12`) sudah dibuat secara aman di komputer lokal Anda pada folder **`playstore-keys/`** (dikecualikan oleh `.gitignore` sehingga **tidak pernah masuk ke repository publik GitHub**) dan salinannya sudah dipasang di **GitHub Repository Secrets**:
- `SIGNING_KEYSTORE_BASE64`
- `SIGNING_STORE_PASSWORD`
- `SIGNING_KEY_ALIAS`
- `SIGNING_KEY_PASSWORD`

Simpan cadangan folder `playstore-keys/` di tempat pribadi yang aman (misalnya Google Drive pribadi / flashdisk).
