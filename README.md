<div align="center">

# Ruka

Aplikasi Android untuk peminjaman ruang Gedung Karya Mahasiswa (GKM)

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Supabase](https://img.shields.io/badge/Supabase-3.9-3FCF8E?logo=supabase&logoColor=white)
![Unit test](https://img.shields.io/badge/unit%20test-56%20lulus-FF4E12)

<img src="docs/screenshots/02-katalog.png" width="230" alt="Katalog ruang GKM" />
&nbsp;
<img src="docs/screenshots/04-pilih-jam.png" width="230" alt="Pemilihan slot jam peminjaman" />
&nbsp;
<img src="docs/screenshots/05-peminjaman.png" width="230" alt="Tiket peminjaman" />

</div>

Ruka adalah aplikasi Android untuk peminjaman ruang di Gedung Karya Mahasiswa (GKM). Melalui aplikasi ini, mahasiswa dapat melihat ketersediaan ruang, mengajukan peminjaman pada jam yang masih kosong, serta melaporkan kendala fasilitas. Pengelola gedung menggunakan aplikasi yang sama untuk meninjau pengajuan, menindaklanjuti laporan, dan mengelola data ruang.

## Daftar isi

- [Ruang yang tersedia](#ruang-yang-tersedia)
- [Peran pengguna](#peran-pengguna)
- [Fitur untuk mahasiswa](#fitur-untuk-mahasiswa)
- [Fitur untuk pengelola](#fitur-untuk-pengelola)
- [Alur peminjaman](#alur-peminjaman)
- [Status peminjaman dan laporan](#status-peminjaman-dan-laporan)
- [Arsitektur aplikasi](#arsitektur-aplikasi)
- [Teknologi](#teknologi)
- [Keamanan data](#keamanan-data)
- [Pengujian](#pengujian)
- [Menjalankan proyek](#menjalankan-proyek)
- [Tim pengembang](#tim-pengembang)

## Ruang yang tersedia

Saat ini terdapat lima ruang yang dapat dipinjam. Pengelola dapat menambahkan ruang baru melalui aplikasi.

| Ruang | Lantai | Kapasitas |
|---|---|---|
| GKM 1 | 1 | 40 orang |
| GKM 3.1 | 3 | 30 orang |
| GKM 3.2 | 3 | 30 orang |
| GKM 4.1 | 4 | 30 orang |
| GKM 4.2 | 4 | 30 orang |

Ruang dapat dipinjam setiap hari pukul 07.00 sampai 21.00 dalam satuan slot satu jam, untuk tanggal hari ini hingga 13 hari ke depan.

## Peran pengguna

| Peran | Cara memperoleh | Menu utama |
|---|---|---|
| Mahasiswa | Mendaftar melalui halaman Daftar | Ruang, Peminjaman, Laporan, Profil |
| Pengelola | Ditetapkan oleh administrator pada basis data | Kelola, Pengajuan, Laporan, Profil |

Setiap akun yang dibuat melalui aplikasi otomatis berperan sebagai mahasiswa. Peran pengelola tidak dapat diubah dari dalam aplikasi.

## Fitur untuk mahasiswa

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01-masuk.png" width="180" alt="Halaman masuk" /><br /><sub>Masuk</sub></td>
    <td align="center"><img src="docs/screenshots/02-katalog.png" width="180" alt="Katalog ruang" /><br /><sub>Katalog ruang</sub></td>
    <td align="center"><img src="docs/screenshots/03-detail.png" width="180" alt="Detail dan jadwal ruang" /><br /><sub>Detail dan jadwal</sub></td>
    <td align="center"><img src="docs/screenshots/04-pilih-jam.png" width="180" alt="Pemilihan slot jam" /><br /><sub>Pemilihan slot jam</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/05-peminjaman.png" width="180" alt="Riwayat peminjaman" /><br /><sub>Riwayat peminjaman</sub></td>
    <td align="center"><img src="docs/screenshots/06-lapor.png" width="180" alt="Formulir laporan kendala" /><br /><sub>Lapor kendala</sub></td>
    <td align="center"><img src="docs/screenshots/07-laporan.png" width="180" alt="Daftar laporan saya" /><br /><sub>Laporan saya</sub></td>
  </tr>
</table>

### Pendaftaran dan masuk

Mahasiswa mendaftar dengan nama lengkap, NIM, email, dan kata sandi minimal enam karakter. Sesi login tersimpan di perangkat, sehingga pengguna tidak perlu masuk ulang setiap kali membuka aplikasi.

### Katalog ruang

Halaman utama menampilkan ruang yang dikelompokkan per lantai, lengkap dengan foto dan kapasitas. Setiap ruang dilengkapi indikator 14 slot untuk hari berjalan yang menunjukkan jam yang masih kosong, sudah terpakai, atau sudah lewat.

### Detail dan jadwal ruang

Halaman detail menampilkan foto, lokasi lantai, kapasitas, fasilitas, dan jadwal pemakaian ruang pada tanggal yang dipilih, termasuk keperluan setiap peminjaman yang telah disetujui.

### Pengajuan peminjaman

Pemilihan waktu dibuat menyerupai pemesanan tiket bioskop. Mahasiswa memilih tanggal, kemudian mengetuk slot jam yang tersedia. Slot yang sudah dipakai atau waktunya telah lewat tidak dapat dipilih. Slot yang dipilih selalu berurutan: mengetuk slot di sebelahnya akan menambah durasi, sedangkan mengetuk slot yang berjauhan akan memulai pilihan baru. Ringkasan waktu, tanggal, dan durasi tampil di bagian bawah layar sebelum pengajuan dikirim.

### Riwayat peminjaman

Setiap pengajuan ditampilkan dalam bentuk tiket berisi ruang, tanggal, jam, keperluan, dan status. Warna tiket mengikuti status pengajuan. Catatan dari pengelola, misalnya lokasi pengambilan kunci atau alasan penolakan, juga ditampilkan pada tiket.

### Laporan kendala

Mahasiswa dapat melaporkan kerusakan atau gangguan fasilitas dengan memilih ruang, mengisi judul dan uraian, serta melampirkan foto bila ada. Perkembangan setiap laporan dapat dipantau melalui jalur status pada kartu laporan.

### Profil

Pengguna dapat mengubah nama, NIM, dan foto profil.

## Fitur untuk pengelola

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/08-kelola.png" width="180" alt="Kelola ruang" /><br /><sub>Kelola ruang</sub></td>
    <td align="center"><img src="docs/screenshots/09-pengajuan.png" width="180" alt="Peninjauan pengajuan" /><br /><sub>Peninjauan pengajuan</sub></td>
    <td align="center"><img src="docs/screenshots/10-laporan-masuk.png" width="180" alt="Laporan masuk" /><br /><sub>Laporan masuk</sub></td>
  </tr>
</table>

### Peninjauan pengajuan

Pengelola melihat seluruh pengajuan beserta nama dan NIM pemohon, lalu menyetujui atau menolaknya. Persetujuan dapat disertai catatan, sedangkan penolakan wajib menyertakan alasan. Daftar pengajuan dapat disaring berdasarkan status.

### Penanganan laporan

Laporan dari mahasiswa ditampilkan bersama nama pelapor dan foto kendala. Status laporan diubah dengan mengetuk tahap yang sesuai pada jalur status. Jumlah laporan untuk setiap status ditampilkan pada filter di bagian atas daftar.

### Pengelolaan ruang

Pengelola dapat menambahkan ruang baru dengan mengisi nama, gedung, kapasitas, fasilitas, dan foto ruang.

## Alur peminjaman

```mermaid
sequenceDiagram
    actor M as Mahasiswa
    participant A as Aplikasi Ruka
    participant DB as Basis data
    actor P as Pengelola

    M->>A: Memilih ruang, tanggal, dan slot jam
    A->>DB: Membaca slot yang sudah disetujui
    DB-->>A: Slot terisi ditandai dan tidak dapat dipilih
    M->>A: Mengisi keperluan dan mengajukan
    A->>DB: Menyimpan pengajuan berstatus Menunggu
    P->>A: Membuka daftar Pengajuan
    alt Disetujui
        P->>A: Menyetujui, dapat disertai catatan
        A->>DB: Mengubah status menjadi Disetujui
        DB-->>A: Ditolak bila jam bertabrakan dengan peminjaman lain
    else Ditolak
        P->>A: Menolak dengan alasan
        A->>DB: Mengubah status menjadi Ditolak
    end
    M->>A: Melihat status dan catatan pada tiket
```

Pemeriksaan jadwal yang bertabrakan dilakukan di basis data, sehingga tetap berlaku meskipun dua pengelola menyetujui pengajuan untuk jam yang sama pada saat yang bersamaan.

## Status peminjaman dan laporan

```mermaid
stateDiagram-v2
    direction LR
    state "Peminjaman" as P {
        [*] --> Menunggu
        Menunggu --> Disetujui
        Menunggu --> Ditolak
    }
    state "Laporan" as L {
        [*] --> Terbuka
        Terbuka --> Diproses
        Diproses --> Selesai
    }
```

| Status | Arti |
|---|---|
| Menunggu | Pengajuan belum ditinjau pengelola |
| Disetujui | Ruang dapat digunakan pada jam tersebut |
| Ditolak | Pengajuan tidak dapat dipenuhi, disertai alasan |
| Terbuka | Laporan baru diterima |
| Diproses | Pengelola sedang menindaklanjuti |
| Selesai | Kendala telah ditangani |

Pengelola dapat memindahkan status laporan ke tahap mana pun, termasuk mengembalikannya ke tahap sebelumnya.

## Arsitektur aplikasi

Ruka menggunakan pola MVVM dengan struktur kode berbasis fitur.

```mermaid
flowchart LR
    V["View<br/>ui/screen, ui/component"] -->|aksi pengguna| VM["ViewModel<br/>viewmodel"]
    VM -->|StateFlow| V
    VM --> R["Repository<br/>data/repository"]
    R --> S[("Supabase<br/>Auth, PostgreSQL, Storage")]
```

```
app/src/main/java/com/example/ruka/
├── core/          komponen bersama: tema, komponen UI, sesi, navigasi, utilitas
└── feature/
    ├── auth/      masuk dan pendaftaran
    ├── profile/   profil pengguna
    ├── room/      katalog, detail, dan penambahan ruang
    ├── booking/   pengajuan, riwayat, dan peninjauan peminjaman
    └── report/    laporan kendala
```

Setiap fitur terdiri dari tiga lapisan:

- Model (`data/model` dan `data/repository`) menyimpan struktur data dan menjadi satu-satunya lapisan yang berkomunikasi dengan Supabase. Setiap fungsi repository mengembalikan `Result`.
- ViewModel (`viewmodel`) mengelola state layar dan logika, termasuk validasi input, lalu menyediakannya sebagai `StateFlow`.
- View (`ui/screen` dan `ui/component`) menampilkan state dan meneruskan aksi pengguna ke ViewModel. Setiap daftar menangani kondisi memuat, gagal, dan kosong.

Fitur tidak saling bergantung secara langsung. Kode yang digunakan oleh lebih dari satu fitur ditempatkan di `core`. Dependensi disusun secara manual melalui `AppContainer` tanpa pustaka injeksi dependensi.

## Teknologi

| Bagian | Teknologi |
|---|---|
| Bahasa | Kotlin 2.5 |
| Antarmuka | Jetpack Compose, Material 3, Navigation Compose |
| State | AndroidX ViewModel, Kotlin StateFlow |
| Backend | Supabase 3.9 (Auth, PostgreSQL, Storage) |
| Jaringan | Ktor dengan engine OkHttp |
| Data | kotlinx.serialization, kotlinx-datetime |
| Gambar | Coil 3, Photo Picker Android |
| Platform | Android 8.0 (API 26) ke atas |

Antarmuka menggunakan sistem desain sendiri dengan font Poppins, palet oranye, kuning, dan hijau limau, serta tombol bergaya tiga dimensi.

## Keamanan data

Hak akses diatur pada basis data menggunakan Row Level Security (RLS), sehingga aturan tetap berlaku walaupun ada pihak yang mencoba mengakses data di luar aplikasi.

- Mahasiswa hanya dapat membuat pengajuan dan laporan atas nama sendiri, dan pengajuan baru selalu berstatus Menunggu.
- Mahasiswa hanya dapat melihat laporan miliknya sendiri. Pengelola dapat melihat seluruh laporan.
- Hanya pengelola yang dapat menambah ruang, menyetujui atau menolak pengajuan, dan mengubah status laporan.
- Pengguna tidak dapat mengubah perannya sendiri.
- Foto profil dan foto laporan disimpan dalam folder milik masing-masing pengguna.

Skema basis data, kebijakan RLS, dan konfigurasi penyimpanan foto tersedia di [`supabase/schema.sql`](supabase/schema.sql).

## Pengujian

Logika aplikasi diuji dengan 56 unit test pada lapisan ViewModel menggunakan repository tiruan, sehingga pengujian tidak memerlukan koneksi ke Supabase.

| Area | Yang diuji |
|---|---|
| Autentikasi | Validasi masuk dan pendaftaran, pesan kesalahan, penentuan peran setelah login |
| Ruang | Pemuatan katalog, pengelompokan per lantai, slot terisi hari ini, jadwal per tanggal, penambahan ruang |
| Peminjaman | Aturan pemilihan slot, slot terisi dan lewat, pengiriman pengajuan, persetujuan, penolakan, jadwal bertabrakan |
| Laporan | Validasi formulir, foto opsional, penyaringan status, perubahan status |
| Profil | Pengubahan data diri dan foto profil |

```bash
./gradlew testDebugUnitTest
```

## Menjalankan proyek

Prasyarat: Android Studio terbaru, JDK 17 atau lebih baru, dan sebuah proyek Supabase yang sudah menjalankan [`supabase/schema.sql`](supabase/schema.sql).

1. Tambahkan URL proyek dan publishable key Supabase ke `local.properties`:

   ```properties
   SUPABASE_URL=https://<project>.supabase.co
   SUPABASE_ANON_KEY=<publishable key>
   ```

2. Pasang aplikasi ke emulator atau perangkat:

   ```bash
   ./gradlew installDebug
   ```

Apabila kunci Supabase belum diisi, aplikasi tetap dapat dibuka dan menampilkan petunjuk untuk melengkapinya.

## Tim pengembang

| Nama | Tanggung jawab |
|---|---|
| Dirga Yuditama | Autentikasi, profil, dan fitur ruang |
| Raditya Bintang | Fitur peminjaman |
| M. Nabiel Yandra | Fitur laporan kendala |
