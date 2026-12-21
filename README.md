# Aksara — Pasar Buku Baru & Preloved Pintar

Website jual beli buku baru, preloved mulus, dan edisi kolektor dalam satu halaman web mandiri yang responsif (desktop & mobile) tanpa dependensi backend.

## Fitur Utama

- **Katalog Editorial & Sampul Buku 3D**: Katalog buku terkurasi dengan sampul SVG editorial unik, pencarian cepat (`/`), filter kategori, kondisi (*Baru Segel*, *Preloved Mulus*, *Langka / Kolektor*), rentang harga, hemat ≥30%, dan opsi *Bisa Tawar*.
- **Kurator Buku Pintar**: Pencocokan preferensi baca 3 langkah (*Tujuan Baca*, *Ketebalan Halaman*, *Anggaran*) dengan skor `% Cocok` dan alasan rekomendasi.
- **Detail Buku, Intip Bab 1 & Tawar Harga**: Pratinjau kutipan Bab 1 dengan pengaturan ukuran huruf (`A-` / `A+`), laporan cek fisik, ulasan pembaca, serta fitur tawar harga instan untuk buku preloved.
- **Jual Buku 30 Detik**: Deteksi cepat ISBN-13, estimator saran harga pasar + estimasi terima bersih penjual, pratinjau sampul langsung, dan publikasi langsung ke katalog.
- **Keranjang, Voucher & Checkout**: Diskon paket 5% untuk pembelian 2+ buku, progres gratis ongkir (≥ Rp 150.000), kode promo (`AKSARA10`, `ONGKIRFREE`), serta penyimpanan Wishlist, Lapak Saya, dan riwayat Pesanan di `localStorage`.

## Auto-Deploy via GitHub Pages

Setiap perubahan yang di-*push* ke branch `main` akan otomatis di-deploy ke **GitHub Pages** melalui [`.github/workflows/deploy.yml`](.github/workflows/deploy.yml) dengan custom domain [`https://tokobukusahabatnabi.web-id.id/`](https://tokobukusahabatnabi.web-id.id/).

### Pengaturan DNS di Cloudflare (domain `web-id.id`)

Tambahkan 1 record **CNAME** pada panel DNS Cloudflare:

| Type | Name | Target | Proxy status |
| --- | --- | --- | --- |
| `CNAME` | `tokobukusahabatnabi` | `reeennnooo.github.io` | DNS only (disarankan saat verifikasi SSL awal) |
