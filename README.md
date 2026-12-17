# Aksara — Pasar Buku Baru & Preloved Pintar

Website jual beli buku baru, preloved mulus, dan edisi kolektor dalam satu halaman web mandiri yang responsif (desktop & mobile) tanpa dependensi backend.

## Fitur Utama

- **Katalog Editorial & Sampul Buku 3D**: Katalog buku terkurasi dengan sampul SVG editorial unik, pencarian cepat (`/`), filter kategori, kondisi (*Baru Segel*, *Preloved Mulus*, *Langka / Kolektor*), rentang harga, hemat ≥30%, dan opsi *Bisa Tawar*.
- **Kurator Buku Pintar**: Pencocokan preferensi baca 3 langkah (*Tujuan Baca*, *Ketebalan Halaman*, *Anggaran*) dengan skor `% Cocok` dan alasan rekomendasi.
- **Detail Buku, Intip Bab 1 & Tawar Harga**: Pratinjau kutipan Bab 1 dengan pengaturan ukuran huruf (`A-` / `A+`), laporan cek fisik, ulasan pembaca, serta fitur tawar harga instan untuk buku preloved.
- **Jual Buku 30 Detik**: Deteksi cepat ISBN-13, estimator saran harga pasar + estimasi terima bersih penjual, pratinjau sampul langsung, dan publikasi langsung ke katalog.
- **Keranjang, Voucher & Checkout**: Diskon paket 5% untuk pembelian 2+ buku, progres gratis ongkir (≥ Rp 150.000), kode promo (`AKSARA10`, `ONGKIRFREE`), serta penyimpanan Wishlist, Lapak Saya, dan riwayat Pesanan di `localStorage`.

## Auto-Deploy ke `https://tokobukusahabatnabi.web-id.id/` via SSH

Workflow GitHub Actions sudah tersedia di [`.github/workflows/deploy.yml`](.github/workflows/deploy.yml) dan akan berjalan otomatis setiap kali ada `push` ke branch `main` (atau dijalankan manual dari tab **Actions**).

Tambahkan **Repository Secrets** berikut di GitHub (**Settings → Secrets and variables → Actions → New repository secret**):

| Secret | Wajib | Keterangan / Contoh |
| --- | --- | --- |
| `SSH_HOST` | Ya | IP server atau hostname SSH (mis. `123.45.67.89` atau `ssh.serveranda.com` — jangan pakai domain yang di-proxy orange-cloud Cloudflare) |
| `SSH_USER` | Ya | Username SSH server (mis. `root`, `ubuntu`, atau username cPanel) |
| `SSH_PRIVATE_KEY` | Ya | Isi lengkap SSH private key (`-----BEGIN OPENSSH PRIVATE KEY----- ...`) yang pasangan public key-nya sudah ada di `~/.ssh/authorized_keys` server |
| `SSH_TARGET_DIR` | Ya | Path folder web root di server (mis. `/var/www/tokobukusahabatnabi` atau `/home/user/public_html`) |
| `SSH_PORT` | Opsional | Port SSH jika bukan default `22` (mis. `2222` atau `65002`) |
