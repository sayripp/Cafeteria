# Cafeteria (Java Swing)

Aplikasi kasir (Point of Sale) untuk kafe kecil, desktop berbasis Java Swing & AWT tanpa library eksternal, menggunakan wildcard import (`*`), dan mengimplementasikan ke-13 materi dasar Java & OOP.

## Akun Default
- **Admin** (akses penuh termasuk kelola menu): `admin` / `admin`
- **Kasir** (akses layar Kasir & riwayat transaksi): `kasir` / `1234`

## Cara Compile & Run Tanpa `.bat`
Buka CMD / PowerShell / Terminal di dalam folder `CashierPro/`, lalu jalankan:

### Windows (CMD / PowerShell)
```bash
mkdir bin
javac -d bin src\com\cashierpro\model\*.java src\com\cashierpro\data\*.java src\com\cashierpro\ui\*.java src\com\cashierpro\Main.java
java -ea -cp bin com.cashierpro.Main
```

### Linux / macOS
```bash
mkdir -p bin
javac -d bin src/com/cashierpro/model/*.java src/com/cashierpro/data/*.java src/com/cashierpro/ui/*.java src/com/cashierpro/Main.java
java -ea -cp bin com.cashierpro.Main
```

## Cara Membuat Executable `.jar` (Pengganti `.bat`)
Setelah menjalankan perintah `javac` di atas, bungkus hasil kompilasi menjadi 1 file `.jar`:

```bash
jar cfe CashierPro.jar com.cashierpro.Main -C bin .
```

Jalankan lewat terminal:
```bash
java -ea -jar CashierPro.jar
```
Atau langsung **klik ganda (double-click)** file `CashierPro.jar` karena aplikasi ini berbasis GUI (Swing).
