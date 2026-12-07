# Sysmatel Booking — aplikasi Android

Pembungkus tipis halaman booking Sysmatel (`book.sysmatel.id`) menjadi aplikasi
Android. Isinya satu WebView; semua fitur datang dari server web.

## Kenapa ada

Tamu yang memesan lewat HP lebih nyaman membuka ikon di layar utama daripada
mengetik alamat dan mencari tombol. Untuk kelas praktik, ikon di layar utama
membuat aplikasi terasa seperti aplikasi hotel sungguhan.

## Satu APK untuk banyak hotel

Alamat hotel **tidak dipaku** di dalam APK. Saat pertama dibuka, pengguna
mengisi alamat hotel. Tombol **Ganti alamat** ada di bagian atas setiap layar.

Kalau alamat dipaku: satu APK hanya untuk satu hotel, sepuluh pelanggan berarti
sepuluh APK, dan setiap perbaikan web harus dibangun ulang semuanya.

## Membangun

Butuh JDK 17 dan Android SDK. Versi plugin **jangan diubah sendiri**:

| Alat | Versi | Kenapa |
|---|---|---|
| Gradle | 9.8.2 | AGP 9.x menolak Gradle 8 |
| Android Gradle Plugin | 9.4.1 | tidak ada di Plugin Portal, harus lewat `buildscript` + `google()` |

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot"
.\gradlew.bat :app:assembleDebug     # app\build\outputs\apk\debug\app-debug.apk
.\gradlew.bat :app:assembleRelease   # app\build\outputs\apk\release\app-release.apk
```

Tanpa `keystore.properties`, build rilis **memakai kunci debug** supaya APK
tetap bisa dipasang untuk dibagikan. Jangan unggah APK itu ke Play Store.

## Keamanan

`usesCleartextTraffic` sengaja tidak dinyalakan. Alamat `http://` ditolak
dengan pesan jelas, kecuali untuk `localhost`, `10.0.2.2`, `192.168.*`,
`10.*`, dan `172.16–31.*` (server lokal di lab sekolah).

Alasannya: form pemesanan memuat nama, telepon, dan kadang nomor identitas.
Lewat jaringan tanpa enkripsi, data itu bisa dibaca siapa pun di WiFi yang sama.

## Tanda tangan rilis

Buat sekali, simpan selamanya:

```powershell
keytool -genkeypair -v -keystore sysmatel-upload.jks -alias sysmatel `
  -keyalg RSA -keysize 4096 -validity 10000
```

Lalu buat `keystore.properties` di akar proyek (tidak masuk repo):

```properties
storeFile=sysmatel-upload.jks
storePassword=...
keyAlias=sysmatel
keyPassword=...
```

**Kalau keystore hilang, aplikasi yang sudah terpasang tidak bisa diperbarui.**
Android menolak APK dengan kunci berbeda untuk paket yang sama; pengguna harus
mencopot lalu memasang ulang, dan data di dalamnya hilang.
