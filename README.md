# Cashflow

Aplikasi pencatatan transaksi pribadi dengan Spring Boot, Vaadin, JDBC, dan PostgreSQL. Struktur layer dan daftar dependency mengikuti proyek praktikum asal; domainnya diganti menjadi transaksi Cashflow.

## Menjalankan

1. Buat database PostgreSQL `pbo2026_cashflow`.
2. Salin `.env.example` menjadi `.env`, lalu sesuaikan konfigurasi database dan API AI. Jangan commit `.env`.
3. Jalankan `.\mvnw.cmd spring-boot:run`.

Tabel `users` dan `transactions` dibuat otomatis saat aplikasi mulai. Akun admin awal mengikuti `ROOT_USERNAME` dan `ROOT_PASSWORD` (default: `admin` / `admin`); ganti password tersebut sebelum digunakan di luar lingkungan lokal.

## Pengujian

Jalankan `.\mvnw.cmd test`. Test konteks aplikasi menggunakan H2; test domain mencakup validasi, filter/pencarian/pengurutan, kepemilikan transaksi, dan perhitungan saldo.
