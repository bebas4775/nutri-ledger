# Nutri Ledger Android + Dashboard

Project ini berisi:

- `android/` - aplikasi Android Studio native untuk ibu hamil.
- `server/` - dashboard web + API untuk menerima konfirmasi scan.
- `render.yaml` - konfigurasi deploy gratis ke Render.

## Jalankan Dashboard Lokal

```bash
cd server
npm start
```

Dashboard lokal:

```text
http://localhost:3000
```

API lokal:

```text
POST http://localhost:3000/api/scan
GET  http://localhost:3000/api/patients
```

## Buka Android Studio

1. Buka Android Studio.
2. Pilih `Open`.
3. Pilih folder `android/`.
4. Tunggu Gradle sync.
5. Run ke emulator atau HP Android.

Saat memakai emulator, `API_BASE_URL` sudah diarahkan ke:

```java
http://10.0.2.2:3000
```

Kalau dashboard sudah dihosting, ubah nilai ini di:

```text
android/app/src/main/java/com/nutriledger/app/MainActivity.java
```

Contoh:

```java
private static final String API_BASE_URL = "https://nama-project.onrender.com";
```

## Hosting Gratis Dashboard + API

Rekomendasi untuk project ini: Render Free.

1. Buat repo GitHub dan upload isi folder `nutri-ledger-android-web`.
2. Buka Render.
3. Pilih `New` lalu `Web Service`.
4. Connect repo GitHub.
5. Render akan membaca `render.yaml`.
6. Deploy.
7. Salin URL Render ke `API_BASE_URL` di Android.
8. Build APK di Android Studio.

Catatan: Render Free bisa sleep setelah idle. Saat dibuka lagi, start awal bisa butuh sekitar satu menit.

## Format QR Token

Untuk demo, QR apa pun akan diterima sebagai token. Token yang terbaca dikirim ke dashboard sebagai `tokenId`.
