package com.motor.balap;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {

    int uang = 5000000;
    int level = 1;
    int xp = 0;

    int mesin = 0;
    int ban = 0;
    int knalpot = 0;
    int rem = 0;
    int turbo = 0;

    int totalServis = 0;

    LinearLayout root;
    TextView txtUang, txtLevel, txtStatus;
    Random random = new Random();

    String[] pelanggan = {
        "Rider Moto GP",
        "Pembalap Drag",
        "Pembalap Road Race",
        "Rider Sport",
        "Pembalap Lokal"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tampilkanMenu();
    }

    GradientDrawable background(int warna, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(warna);
        bg.setCornerRadius(radius);
        return bg;
    }

    TextView teks(String tulisan, int ukuran, int warna) {
        TextView t = new TextView(this);
        t.setText(tulisan);
        t.setTextSize(ukuran);
        t.setTextColor(warna);
        t.setPadding(12, 12, 12, 12);
        return t;
    }

    Button tombol(String tulisan, Runnable aksi) {
        Button b = new Button(this);
        b.setText(tulisan);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setBackground(background(
            Color.rgb(25, 130, 220), 18
        ));

        b.setOnClickListener(v -> aksi.run());
        return b;
    }

    void mulaiTampilan(String judul) {

        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 15, 18, 25);
        root.setBackgroundColor(Color.rgb(17, 20, 29));

        scroll.addView(root);
        setContentView(scroll);

        TextView title = teks(
            "🏁 " + judul,
            25,
            Color.WHITE
        );

        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        root.addView(title);

        txtUang = teks(
            "💰 Saldo: Rp" + uang,
            18,
            Color.YELLOW
        );

        txtLevel = teks(
            "⭐ Level Bengkel: " + level +
            " | XP: " + xp,
            16,
            Color.WHITE
        );

        root.addView(txtUang);
        root.addView(txtLevel);

        View garis = new View(this);
        garis.setBackgroundColor(Color.GRAY);
        root.addView(garis,
            new LinearLayout.LayoutParams(
                -1, 2
            )
        );
    }

    void updateInfo() {
        txtUang.setText("💰 Saldo: Rp" + uang);
        txtLevel.setText(
            "⭐ Level Bengkel: " + level +
            " | XP: " + xp
        );
    }

    void tambahXP(int jumlah) {
        xp += jumlah;

        if (xp >= level * 100) {
            xp -= level * 100;
            level++;

            Toast.makeText(
                this,
                "SELAMAT! Bengkel naik ke level " + level,
                Toast.LENGTH_LONG
            ).show();
        }
    }

    void tampilkanMenu() {

        mulaiTampilan("BENGKEL MOTOR BALAP");

        TextView banner = teks(
            "🏍️ RACING MOTOR WORKSHOP\n" +
            "Bangun bengkel balap terbaik!\n" +
            "Servis • Modifikasi • Upgrade",
            18,
            Color.CYAN
        );

        banner.setGravity(Gravity.CENTER);
        banner.setPadding(15, 35, 15, 35);

        root.addView(banner);

        root.addView(tombol(
            "🔧 MULAI SERVIS MOTOR",
            () -> menuServis()
        ));

        root.addView(tombol(
            "⚙️ MODIFIKASI MOTOR",
            () -> menuModifikasi()
        ));

        root.addView(tombol(
            "🛒 TOKO SPAREPART",
            () -> menuToko()
        ));

        root.addView(tombol(
            "🏁 BALAP MOTOR",
            () -> menuBalap()
        ));

        root.addView(tombol(
            "📊 STATUS BENGKEL",
            () -> menuStatus()
        ));

        root.addView(tombol(
            "🚪 KELUAR",
            () -> finish()
        ));
    }

    void menuServis() {

        mulaiTampilan("PENERIMAAN SERVIS");

        String nama = pelanggan[
            random.nextInt(pelanggan.length)
        ];

        root.addView(teks(
            "🏍️ Pelanggan datang!\n" +
            "Nama: " + nama +
            "\nKeluhan: Motor kurang bertenaga",
            17,
            Color.WHITE
        ));

        root.addView(teks(
            "Pilih pekerjaan bengkel:",
            18,
            Color.YELLOW
        ));

        root.addView(tombol(
            "🔧 Servis Mesin - Rp500.000",
            () -> servis(500000, "Servis Mesin")
        ));

        root.addView(tombol(
            "🛞 Ganti Ban - Rp300.000",
            () -> servis(300000, "Ganti Ban")
        ));

        root.addView(tombol(
            "💨 Servis Knalpot - Rp250.000",
            () -> servis(250000, "Servis Knalpot")
        ));

        root.addView(tombol(
            "🛑 Perbaikan Rem - Rp200.000",
            () -> servis(200000, "Perbaikan Rem")
        ));

        root.addView(tombol(
            "🔙 Kembali",
            () -> tampilkanMenu()
        ));
    }

    void servis(int harga, String pekerjaan) {

        int biaya = harga / 2;

        if (uang < biaya) {
            Toast.makeText(
                this,
                "Uang tidak cukup untuk membeli bahan!",
                Toast.LENGTH_SHORT
            ).show();
            return;
        }

        uang -= biaya;

        int pendapatan = harga;
        uang += pendapatan;

        totalServis++;
        tambahXP(25);

        new AlertDialog.Builder(this)
            .setTitle("✅ SERVIS BERHASIL")
            .setMessage(
                "Pekerjaan: " + pekerjaan +
                "\nBiaya bahan: Rp" + biaya +
                "\nPembayaran pelanggan: Rp" + pendapatan +
                "\nKeuntungan: Rp" + (pendapatan-biaya)
            )
            .setPositiveButton("OK",
                (d, w) -> menuServis())
            .show();
    }

    void menuModifikasi() {

        mulaiTampilan("MODIFIKASI MOTOR");

        root.addView(teks(
            "Tingkatkan performa motor balap!",
            17,
            Color.CYAN
        ));

        root.addView(tombol(
            "⚙️ Upgrade Mesin",
            () -> upgrade("mesin", 1000000)
        ));

        root.addView(tombol(
            "🛞 Upgrade Ban Racing",
            () -> upgrade("ban", 750000)
        ));

        root.addView(tombol(
            "💨 Knalpot Racing",
            () -> upgrade("knalpot", 850000)
        ));

        root.addView(tombol(
            "🛑 Rem Racing",
            () -> upgrade("rem", 600000)
        ));

        root.addView(tombol(
            "🚀 Turbo Racing",
            () -> upgrade("turbo", 2000000)
        ));

        root.addView(tombol(
            "🔙 Kembali",
            () -> tampilkanMenu()
        ));
    }

    void upgrade(String bagian, int harga) {

        if (uang < harga) {
            Toast.makeText(
                this,
                "Saldo tidak mencukupi!",
                Toast.LENGTH_SHORT
            ).show();
            return;
        }

        uang -= harga;

        switch (bagian) {
            case "mesin": mesin++; break;
            case "ban": ban++; break;
            case "knalpot": knalpot++; break;
            case "rem": rem++; break;
            case "turbo": turbo++; break;
        }

        tambahXP(40);

        Toast.makeText(
            this,
            bagian.toUpperCase() +
            " berhasil di-upgrade!",
            Toast.LENGTH_SHORT
        ).show();

        menuModifikasi();
    }

    void menuToko() {

        mulaiTampilan("TOKO SPAREPART");

        root.addView(teks(
            "🛒 Selamat datang di toko sparepart!",
            17,
            Color.WHITE
        ));

        root.addView(tombol(
            "🔩 Paket Baut Racing - Rp100.000",
            () -> beli(100000)
        ));

        root.addView(tombol(
            "🛞 Ban Racing - Rp500.000",
            () -> beli(500000)
        ));

        root.addView(tombol(
            "💨 Knalpot Racing - Rp800.000",
            () -> beli(800000)
        ));

        root.addView(tombol(
            "🔧 Paket Mesin Balap - Rp1.500.000",
            () -> beli(1500000)
        ));

        root.addView(tombol(
            "🔙 Kembali",
            () -> tampilkanMenu()
        ));
    }

    void beli(int harga) {

        if (uang >= harga) {
            uang -= harga;

            Toast.makeText(
                this,
                "Pembelian berhasil!",
                Toast.LENGTH_SHORT
            ).show();
        } else {
            Toast.makeText(
                this,
                "Uang tidak cukup!",
                Toast.LENGTH_SHORT
            ).show();
        }

        menuToko();
    }

    void menuBalap() {

        mulaiTampilan("ARENA BALAP");

        int performa =
            mesin * 15 +
            ban * 10 +
            knalpot * 12 +
            rem * 5 +
            turbo * 25;

        root.addView(teks(
            "🏁 SELAMAT DATANG DI ARENA BALAP!\n\n" +
            "Performa motor: " + performa +
            "\nMesin: " + mesin +
            "\nBan: " + ban +
            "\nKnalpot: " + knalpot +
            "\nTurbo: " + turbo,
            17,
            Color.WHITE
        ));

        root.addView(tombol(
            "🏎️ MULAI BALAP",
            () -> mulaiBalapan(performa)
        ));

        root.addView(tombol(
            "🔙 Kembali",
            () -> tampilkanMenu()
        ));
    }

    void mulaiBalapan(int performa) {

        int lawan = random.nextInt(100) + 20;
        int hasil = performa + random.nextInt(50);

        if (hasil > lawan) {

            int hadiah = 500000 + performa * 10000;
            uang += hadiah;
            tambahXP(50);

            new AlertDialog.Builder(this)
                .setTitle("🏆 KAMU MENANG!")
                .setMessage(
                    "Selamat! Kamu memenangkan balapan.\n" +
                    "Hadiah: Rp" + hadiah
                )
                .setPositiveButton("OK",
                    (d,w) -> menuBalap())
                .show();

        } else {

            new AlertDialog.Builder(this)
                .setTitle("🏁 KAMU KALAH")
                .setMessage(
                    "Motor lawan lebih cepat!\n" +
                    "Tingkatkan performa motor dan coba lagi."
                )
                .setPositiveButton("OK",
                    (d,w) -> menuBalap())
                .show();
        }
    }

    void menuStatus() {

        mulaiTampilan("STATUS BENGKEL");

        root.addView(teks(
            "🏆 PROFIL BENGKEL\n\n" +
            "Level: " + level +
            "\nPengalaman: " + xp +
            "\nSaldo: Rp" + uang +
            "\nTotal Servis: " + totalServis +
            "\n\n⚙️ SPESIFIKASI MOTOR\n" +
            "Upgrade Mesin: " + mesin +
            "\nUpgrade Ban: " + ban +
            "\nKnalpot: " + knalpot +
            "\nRem: " + rem +
            "\nTurbo: " + turbo,
            17,
            Color.WHITE
        ));

        root.addView(tombol(
            "🔙 Kembali",
            () -> tampilkanMenu()
        ));
    }
}
