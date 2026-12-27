# Panduan Mudah Hand Trace (Part A — 5 Rekod, 7 Langkah)

> **📋 Copy-Paste Prompt Untuk AI Korang (ChatGPT / Gemini):**  
> Upload / tampal fail ni sekali dengan prompt pendek ni:
> ```text
> Tolong terangkan fail HAND_TRACE_GUIDE.md ini dalam Bahasa Melayu yang paling mudah untuk pelajar yang tak biasa buat Hand Trace. Fokus pada bahagian saya ([tulis: STACK / QUEUE / BST]). Tunjukkan langkah demi langkah apa yang saya perlu lukis atas kertas A4 (kotak apa, anak panah mana, susunan macam mana) dari Langkah 1 sampai Langkah 7 supaya saya boleh salin & tandatangan dengan faham.
> ```

---

## 1. Apa Sebenarnya "Hand Trace" Ni? (Versi Paling Senang)

Hand Trace bermaksud kita **simulasi program guna pen atas kertas** (macam main game board langkah demi langkah) untuk buktikan kita betul-betul faham macam mana data bergerak dalam **Stack**, **Queue**, dan **BST** — dan jawapan kita **100% sama** dengan output program Java (`java -cp out HandTraceVerifier`).

**Kenapa dalam trace ni parking ada `3` slot (bukan `10`)?**  
Supaya dengan **5 kereta sahaja**, kita dah cukup untuk tunjuk **parking penuh**, **kereta masuk Queue**, **Undo (Signature Feature)**, dan **kereta keluar + auto-masuk**! (Kalau guna 10 slot, kena tulis 12 kereta panjang sangat atas kertas.)

**5 kereta yang kita guna (ikut turutan masuk):**
1. `JKL5510` (10:20) — masuk pertama
2. `BKM2041` (10:05) — masuk kedua
3. `WXY1234` (10:28) — masuk ketiga *(anggap guard tersilap key-in kereta ni!)*
4. `ABC5678` (10:29) — datang masa parking penuh → beratur luar palang
5. `DEF9012` (10:30) — datang masa parking penuh → beratur belakang `ABC5678`

---

## 2. Analogi Mudah (Supaya Tak Pening!)

- **Stack (`GateUndoStack`) — Macam susunan pinggan bertindih:**  
  Pinggan terakhir yang kita letak di **ATAS (`TOP`)**, itu juga yang keluar dulu bila guard tekan **Undo**.
- **Queue (`WaitingGateQueue`) — Macam beratur kat kaunter:**  
  Siapa sampai dulu di **DEPAN (`FRONT`)**, dia masuk parking dulu bila ada slot kosong.
- **BST (`ParkedVehicleBST`) — Macam pokok susun abjad:**  
  Kereta pertama jadi **akar (`ROOT`)**. Untuk kereta baru:
  - Huruf plat **lebih kecil** (contoh `B` < `J`) → pergi **KIRI**
  - Huruf plat **lebih besar** (contoh `W` > `J`) → pergi **KANAN**  
  *(Turutan abjad 5 plat kita: `ABC5678` < `BKM2041` < `DEF9012` < `JKL5510` < `WXY1234`)*

---

## 3. Tugas Atas Kertas Mengikut Semua 5 Ahli

*(Pembahagian ini ikut modul kod masing-masing — boleh tukar sesama sendiri kalau ada ahli lain nak lukis, asalkan siapa yang lukis/tulis, **dia yang tandatangan**!)*

1. **Nur Insyirah (`1250799` — Syira) — Lukis `STACK`:** Tulis kotak bertindih (paling baru di atas, label `TOP`) untuk Langkah 1 hingga 7 → letak nama, tarikh & **tandatangan**. *(Sebab Syira pegang modul `GateUndoStack`.)*
2. **Muhammad Afif Izzul (`1252336` — Tan) — Lukis `QUEUE`:** Tulis baris mendatar (`FRONT → REAR`) untuk Langkah 1 hingga 7 → letak nama, tarikh & **tandatangan**. *(Sebab Afif pegang modul `WaitingGateQueue`.)*
3. **Muhammad Farid Naufal (`1250493`) — Lukis `BST`:** Lukis bulatan & anak panah pokok ikut gambar ASCII di bawah untuk Langkah 1 hingga 7 → letak nama, tarikh & **tandatangan**. *(Sebab Farid pegang modul `ParkedVehicleBST` — kalau ahli lain nak lukis pun boleh, cuma tukar tandatangan.)*
4. **Muhammad 'Azim (`1250407`) — Tulis Jadual Ringkasan Cascade:** Salin jadual Langkah 1–7 (fokus pada **Langkah 6 Signature Feature Cascade** & **Langkah 7 Exit Auto-Admit**) untuk buktikan ketiga-tiga struktur bergerak serentak → letak nama, tarikh & **tandatangan**. *(Sebab 'Azim pegang `ParkingLotManager`.)*
5. **Muhammad Nabil (`1250550`) — Sahkan Dengan Program & Screenshot:** Jalankan `java -cp out HandTraceVerifier` *(fail milik Nabil)*, semak semua hasil kertas ahli 1–4 **100% sama** dengan output program, dan ambil **screenshot terminal** untuk dimasukkan bersama gambar kertas dalam Report **Section 8.6 / Appendix A**.

---

## 4. Jawapan Tepat Langkah 1–7 (100% Sama Dengan Program!)

| Langkah | Apa Berlaku | BST (Dalam Parking, max `3/3`) | Queue (Luar Palang, max `5`) | Stack (Sejarah Undo, `TOP → BOTTOM`) |
|---:|---|---|---|---|
| **1** | `ENTER JKL5510` | `1/3` \| Root: `JKL5510`<br>In-order: `[JKL5510]` | `0/5` — kosong `[]` | `[ENTRY_PARKED(JKL5510)]` |
| **2** | `ENTER BKM2041` | `2/3` \| Root: `JKL5510`<br>In-order: `[BKM2041, JKL5510]` | `0/5` — kosong `[]` | `[ENTRY_PARKED(BKM2041), ENTRY_PARKED(JKL5510)]` |
| **3** | `ENTER WXY1234` *(penuh!)* | `3/3` \| Root: `JKL5510`<br>In-order: `[BKM2041, JKL5510, WXY1234]` | `0/5` — kosong `[]` | `[ENTRY_PARKED(WXY1234), ENTRY_PARKED(BKM2041), ENTRY_PARKED(JKL5510)]` |
| **4** | `ENTER ABC5678` *(masuk Queue)* | `3/3` — tak berubah | `1/5`: **`[ABC5678]`** | `3` — tak berubah |
| **5** | `ENTER DEF9012` *(masuk Queue)* | `3/3` — tak berubah | `2/5`: **`[ABC5678, DEF9012]`** | `3` — tak berubah |
| **6** | **`UNDO`** *(Signature Feature!)*<br>Buang `WXY1234` → `ABC5678` terus masuk! | `3/3` \| Root: `JKL5510`<br>In-order: `[ABC5678, BKM2041, JKL5510]` | `1/5`: **`[DEF9012]`** | `2`: `[ENTRY_PARKED(BKM2041), ENTRY_PARKED(JKL5510)]` |
| **7** | `EXIT BKM2041` *(RM0)*<br>Padam `BKM2041` → `DEF9012` terus masuk! | `3/3` \| Root: `JKL5510`<br>In-order: `[ABC5678, DEF9012, JKL5510]` | `0/5` — kosong `[]` | `3`: `[EXIT_OR_DELETE(BKM2041), ENTRY_PARKED(BKM2041), ENTRY_PARKED(JKL5510)]` |

---

## 5. Gambar Pokok BST Untuk Disalin Atas Kertas (Pemilik BST: Farid Naufal)

```text
Langkah 1 (Masuk JKL5510):    Langkah 2 (BKM < JKL -> KIRI):    Langkah 3-5 (WXY > JKL -> KANAN):
       (JKL5510)                      (JKL5510)                           (JKL5510)
                                     /                                   /         \
                                (BKM2041)                           (BKM2041)   (WXY1234)

Langkah 6 (UNDO: buang WXY1234, masuk ABC5678 < BKM2041 -> KIRI):
            (JKL5510)
           /
      (BKM2041)
     /
 (ABC5678)

Langkah 7 (EXIT BKM2041 -> ABC5678 naik ganti, masuk DEF9012 > ABC5678 -> KANAN):
            (JKL5510)
           /
      (ABC5678)
            \
          (DEF9012)
```
