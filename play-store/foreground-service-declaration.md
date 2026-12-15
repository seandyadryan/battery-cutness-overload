# Play Console foreground service declaration

- **Service type** `specialUse`
- **Permission** `android.permission.FOREGROUND_SERVICE_SPECIAL_USE`
- **Use case** Other

## Task that requires the foreground service

Display a user-enabled animated battery strip just below the Android status bar while the user is on the Home screen or using other apps. The strip shows the selected mascot, local time, and live battery percentage. It updates the mascot and charge indicator when the device is connected to or disconnected from power.

## Why the task must start immediately and stay active

The user starts the feature by tapping **Apply to screen** or **Show strip**. After the user grants Android's **Display over other apps** access, the strip must appear immediately so the user can confirm that their companion was applied and switch to another app. Deferring the task would leave the strip missing after the user enabled it. If Android pauses or stops the service during that session, the visible strip can disappear or stop showing the latest battery state and miss a charging transition. A later restart cannot restore the live feedback that was missed. The user can stop the service at any time with **Hide strip** in the app or its optional notification. After a full system or user stop, the app waits for the user to enable the strip again.

## Versi Bahasa Indonesia

**Tugas**

Menampilkan strip baterai animasi yang diaktifkan pengguna tepat di bawah bilah status Android saat pengguna berada di layar utama atau memakai aplikasi lain. Strip memperlihatkan karakter pilihan, waktu lokal, dan persentase baterai. Karakter dan indikator daya berubah ketika charger disambungkan atau dilepas.

**Alasan harus segera dimulai dan tetap berjalan**

Pengguna memulai fitur dengan mengetuk **Apply to screen** atau **Show strip**. Setelah pengguna memberi izin **Tampilkan di atas aplikasi lain**, strip harus langsung muncul agar pengguna bisa memastikan karakter sudah diterapkan sebelum beralih aplikasi. Jika tugas ditunda, strip yang sudah pengguna aktifkan akan belum terlihat. Jika sistem menjeda atau menghentikan layanan saat sesi berlangsung, strip bisa hilang atau menampilkan status baterai yang sudah tidak terbaru, termasuk melewatkan perubahan saat charger dipasang atau dilepas. Memulai ulang belakangan tidak dapat mengembalikan perubahan yang terlewat. Pengguna dapat menghentikannya kapan saja melalui **Hide strip** di aplikasi atau di notifikasi opsional. Setelah dihentikan sepenuhnya, aplikasi menunggu pengguna mengaktifkannya kembali.

## Video link

Upload the local `foreground-service-demo.mp4` to YouTube as **Unlisted** and paste its URL into **Video link**. This is the reviewer demonstration for the foreground service declaration.

[Google Play Console foreground service requirements](https://support.google.com/googleplay/android-developer/answer/13392821)
