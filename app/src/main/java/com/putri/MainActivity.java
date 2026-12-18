package com.putri;

import android.app.*;
import android.os.*;
import android.media.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import android.graphics.Typeface;
import android.graphics.Color;
import java.util.*;

public class MainActivity extends Activity {

    LinearLayout root;
    TextView judul, cerita, status, petunjuk;
    Button kiri, kanan, lurus, serang, obat, toko;
    
    int level = 1;
    int darah = 100;
    int maxDarah = 100;
    int koin = 0;
    int kekuatan = 20;
    int obatJumlah = 2;
    int langkah = 0;
    int tahap = 0;
    
    boolean musuhAda = false;
    boolean selesai = false;
    
    String namaMusuh = "";
    int darahMusuh = 0;
    int seranganMusuh = 0;
    
    Random random = new Random();
    SoundPool soundPool;
    int suaraJalan, suaraPedang;
    Handler handler = new Handler();

    String[] musuh = {
        "Serigala Hutan",
        "Harimau Buas",
        "Beruang Raksasa",
        "Monster Gua",
        "Ksatria Kegelapan",
        "Raksasa Batu",
        "Iblis Penjaga",
        "Naga Kecil",
        "Naga Api",
        "Naga Raja Kegelapan"
    };

    String[] tempat = {
        "Hutan Terlarang",
        "Lembah Berbahaya",
        "Pegunungan Hitam",
        "Gua Monster",
        "Benteng Kegelapan",
        "Hutan Kematian",
        "Lembah Iblis",
        "Gerbang Naga",
        "Kastil Kegelapan",
        "Istana Raja Kegelapan"
    };

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        buatAudio();
        buatTampilan();
        mulaiPermainan();
    }

    void buatAudio() {
        AudioAttributes attributes =
            new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attributes)
            .build();

        int jalan = getResources().getIdentifier(
            "langkah_kaki_di_tanah",
            "raw", getPackageName());

        int pedang = getResources().getIdentifier(
            "ayunan_pedang1",
            "raw", getPackageName());

        if (jalan != 0)
            suaraJalan = soundPool.load(this, jalan, 1);

        if (pedang != 0)
            suaraPedang = soundPool.load(this, pedang, 1);
    }

    TextView buatTeks(String isi, int ukuran) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(ukuran);
        t.setTextColor(Color.WHITE);
        t.setPadding(12, 12, 12, 12);
        t.setGravity(Gravity.CENTER);
        t.setFocusable(true);
        return t;
    }

    Button buatTombol(String teks, String deskripsi) {
        Button b = new Button(this);
        b.setText(teks);
        b.setTextSize(16);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(65, 45, 35)));

        b.setContentDescription(deskripsi);
        b.setFocusable(true);
        b.setImportantForAccessibility(
            View.IMPORTANT_FOR_ACCESSIBILITY_YES);

        return b;
    }

    void buatTampilan() {
        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(12, 12, 12, 20);
        root.setBackgroundColor(Color.rgb(20, 20, 25));

        scroll.addView(root);
        setContentView(scroll);

        judul = buatTeks(
            "⚔️ PENYELAMAT PUTRI RAJA ⚔️", 23);
        judul.setTypeface(null, Typeface.BOLD);
        root.addView(judul);

        cerita = buatTeks("", 18);
        root.addView(cerita);

        status = buatTeks("", 17);
        root.addView(status);

        petunjuk = buatTeks(
            "Pilih arah perjalananmu.", 17);
        root.addView(petunjuk);

        kiri = buatTombol(
            "⬅ KIRI", "Pintasan kiri. Belok ke kiri.");
        kanan = buatTombol(
            "KANAN ➡", "Pintasan kanan. Belok ke kanan.");
        lurus = buatTombol(
            "⬆ LURUS", "Pintasan lurus. Terus berjalan.");

        serang = buatTombol(
            "⚔ SERANG", "Serang musuh menggunakan pedang.");

        obat = buatTombol(
            "💊 GUNAKAN OBAT",
            "Gunakan obat untuk memulihkan darah.");

        toko = buatTombol(
            "🏪 TOKO PERBEKALAN",
            "Buka toko untuk membeli obat dan senjata.");

        root.addView(kiri);
        root.addView(kanan);
        root.addView(lurus);
        root.addView(serang);
        root.addView(obat);
        root.addView(toko);

        Button info = buatTombol(
            "📖 PETUNJUK PERMAINAN",
            "Dengarkan petunjuk permainan.");

        root.addView(info);

        kiri.setOnClickListener(v -> berjalan("kiri"));
        kanan.setOnClickListener(v -> berjalan("kanan"));
        lurus.setOnClickListener(v -> berjalan("lurus"));

        serang.setOnClickListener(v -> serangMusuh());
        obat.setOnClickListener(v -> gunakanObat());
        toko.setOnClickListener(v -> bukaToko());

        info.setOnClickListener(v -> {
            umumkan(
                "Petunjuk permainan. " +
                "Gunakan tombol kiri, kanan, atau lurus " +
                "untuk melakukan perjalanan. " +
                "Jika bertemu musuh, tekan tombol serang. " +
                "Gunakan obat untuk memulihkan darah. " +
                "Kumpulkan emas untuk membeli perlengkapan."
            );
        });

        updateTampilan();
    }

    void mulaiPermainan() {
        level = 1;
        darah = 100;
        maxDarah = 100;
        koin = 0;
        kekuatan = 20;
        obatJumlah = 2;
        langkah = 0;
        tahap = 0;
        musuhAda = false;
        selesai = false;

        cerita.setText(
            "Sebuah kerajaan yang damai telah diserang " +
            "oleh Raja Kegelapan. Sang putri diculik " +
            "dan dibawa ke istana yang sangat jauh.\n\n" +
            "Kamulah seorang kesatria yang terpilih " +
            "untuk menyelamatkan sang putri."
        );

        umumkan("Petualangan dimulai. " +
            "Misi penyelamatan putri raja dimulai dari level satu.");

        updateTampilan();
    }

    void umumkan(String pesan) {
        cerita.setText(pesan);
        cerita.announceForAccessibility(pesan);
    }

    void updateTampilan() {
        status.setText(
            "LEVEL: " + level + " dari 10\n" +
            "DARAH: " + darah + "/" + maxDarah +
            "\nKOIN EMAS: " + koin +
            "\nKEKUATAN PEDANG: " + kekuatan +
            "\nOBAT: " + obatJumlah
        );

        if (selesai) {
            petunjuk.setText("MISI BERHASIL!");
        } else if (musuhAda) {
            petunjuk.setText(
                "MUSUH: " + namaMusuh +
                "\nDARAH MUSUH: " + darahMusuh);
        } else {
            petunjuk.setText(
                "Lokasi: " + tempat[level - 1] +
                "\nPilih arah perjalanan.");
        }

        serang.setEnabled(musuhAda && !selesai);
        kiri.setEnabled(!musuhAda && !selesai);
        kanan.setEnabled(!musuhAda && !selesai);
        lurus.setEnabled(!musuhAda && !selesai);
    }

    void berjalan(String arah) {
        if (selesai || musuhAda) return;

        langkah++;

        if (suaraJalan != 0)
            soundPool.play(suaraJalan, 1, 1, 1, 0, 1);

        int hadiah = 5 + random.nextInt(16);
        koin += hadiah;

        String pesan =
            "Kamu berjalan ke arah " + arah +
            ". Suara langkah kaki terdengar di tanah. " +
            "Kamu menemukan " + hadiah +
            " koin emas.";

        tahap++;

        if (random.nextInt(100) < 35) {
            int kerusakan = 5 + level * 2;
            darah -= kerusakan;

            pesan += " Awas! Kamu terkena rintangan. " +
                "Darah berkurang " + kerusakan + ".";

            if (darah <= 0) {
                darah = 0;
                kalah();
                return;
            }
        }

        if (tahap >= 3) {
            mulaiPertarungan();
            return;
        }

        umumkan(pesan);
        updateTampilan();
    }

    void mulaiPertarungan() {
        musuhAda = true;

        namaMusuh = musuh[level - 1];

        darahMusuh = 35 + (level * 15);
        seranganMusuh = 5 + (level * 3);

        umumkan(
            "BAHAYA! " + namaMusuh +
            " menghadang perjalananmu. " +
            "Bersiaplah menghadapi pertarungan. " +
            "Tekan tombol serang untuk menyerang."
        );

        updateTampilan();
    }

    void serangMusuh() {
        if (!musuhAda || selesai) return;

        if (suaraPedang != 0)
            soundPool.play(suaraPedang, 1, 1, 1, 0, 1);

        int serangan = kekuatan +
            random.nextInt(11);

        darahMusuh -= serangan;

        String pesan = "Kamu mengayunkan pedang! " +
            "Serangan menghasilkan " + serangan +
            " kerusakan.";

        if (darahMusuh <= 0) {
            darahMusuh = 0;
            musuhAda = false;

            int hadiah = 50 + level * 20;
            koin += hadiah;

            pesan += " " + namaMusuh +
                " berhasil dikalahkan! " +
                "Kamu mendapatkan " + hadiah +
                " koin emas.";

            tahap = 0;

            if (level == 10) {
                menang();
                return;
            }

            if (langkah >= 6) {
                level++;
                langkah = 0;

                pesan += " Selamat! Kamu berhasil " +
                    "menyelesaikan level. Sekarang memasuki " +
                    "level " + level + ".";
            }

        } else {
            int kerusakan = Math.max(
                1, seranganMusuh - (level / 3));

            darah -= kerusakan;

            pesan += " Musuh membalas serangan. " +
                "Darahmu berkurang " + kerusakan + ".";
        }

        if (darah <= 0) {
            darah = 0;
            kalah();
            return;
        }

        umumkan(pesan);
        updateTampilan();
    }

    void gunakanObat() {
        if (selesai) return;

        if (obatJumlah <= 0) {
            umumkan(
                "Obatmu habis. Kunjungi toko untuk membeli obat."
            );
            return;
        }

        if (darah >= maxDarah) {
            umumkan("Darahmu masih penuh.");
            return;
        }

        obatJumlah++;

        obatJumlah -= 2;

        darah += 45;

        if (darah > maxDarah)
            darah = maxDarah;

        umumkan(
            "Obat digunakan. Darahmu berhasil dipulihkan. " +
            "Sisa obat " + obatJumlah + "."
        );

        updateTampilan();
    }

    void bukaToko() {
        if (selesai) return;

        new AlertDialog.Builder(this)
            .setTitle("TOKO PERBEKALAN")
            .setMessage(
                "Koin emas kamu: " + koin +
                "\n\n1. Obat pemulih darah - 30 emas" +
                "\n2. Pedang baja - 100 emas" +
                "\n3. Ramuan kesehatan maksimal - 60 emas"
            )
            .setPositiveButton("BELI OBAT", (d, w) -> {
                if (koin >= 30) {
                    koin -= 30;
                    obatJumlah++;
                    umumkan("Berhasil membeli satu obat.");
                } else {
                    umumkan("Koin emas tidak mencukupi.");
                }
                updateTampilan();
            })
            .setNeutralButton("BELI PEDANG", (d, w) -> {
                if (koin >= 100) {
                    koin -= 100;
                    kekuatan += 15;
                    umumkan(
                        "Pedang berhasil ditingkatkan. " +
                        "Kekuatan serangan bertambah."
                    );
                } else {
                    umumkan("Koin emas tidak mencukupi.");
                }
                updateTampilan();
            })
            .setNegativeButton("TUTUP", null)
            .show();
    }

    void menang() {
        selesai = true;
        musuhAda = false;

        umumkan(
            "SELAMAT! KAMU BERHASIL! " +
            "Naga Raja Kegelapan telah dikalahkan. " +
            "Gerbang istana terbuka. " +
            "Sang putri berhasil diselamatkan. " +
            "Seluruh kerajaan kembali damai. " +
            "Kamu adalah pahlawan kerajaan!"
        );

        updateTampilan();

        new AlertDialog.Builder(this)
            .setTitle("MISI BERHASIL")
            .setMessage(
                "Kamu berhasil menyelesaikan 10 level " +
                "dan menyelamatkan putri kerajaan!"
            )
            .setPositiveButton("MAIN LAGI", (d, w) -> {
                mulaiPermainan();
            })
            .show();
    }

    void kalah() {
        selesai = true;
        musuhAda = false;

        umumkan(
            "Kamu kehabisan darah. " +
            "Petualangan berakhir. " +
            "Jangan menyerah, cobalah kembali."
        );

        updateTampilan();

        new AlertDialog.Builder(this)
            .setTitle("PETUALANGAN BERAKHIR")
            .setMessage(
                "Kamu dikalahkan oleh kekuatan kegelapan."
            )
            .setPositiveButton("ULANGI PERMAINAN",
                (d, w) -> mulaiPermainan())
            .show();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {

        if (event.getRepeatCount() == 0) {

            switch (keyCode) {

                case KeyEvent.KEYCODE_DPAD_LEFT:
                    if (!musuhAda && !selesai)
                        berjalan("kiri");
                    return true;

                case KeyEvent.KEYCODE_DPAD_RIGHT:
                    if (!musuhAda && !selesai)
                        berjalan("kanan");
                    return true;

                case KeyEvent.KEYCODE_DPAD_UP:
                case KeyEvent.KEYCODE_ENTER:
                    if (musuhAda)
                        serangMusuh();
                    else if (!selesai)
                        berjalan("lurus");
                    return true;

                case KeyEvent.KEYCODE_DPAD_DOWN:
                    gunakanObat();
                    return true;
            }
        }

        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }

        handler.removeCallbacksAndMessages(null);
    }
}
