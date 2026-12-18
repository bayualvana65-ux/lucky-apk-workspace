package com.simulasi;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import android.graphics.Typeface;
import java.util.Random;

public class MainActivity extends Activity {

    LinearLayout root;
    TextView title, story, status;
    Button btn1, btn2, btn3;

    int energi = 100;
    int keberanian = 50;
    int kunci = 0;
    int teman = 0;
    int babak = 0;

    String[] namaAnak = {
        "Andi", "Budi", "Siti"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tampilkanMenu();
    }

    void buatTampilan() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(25, 30, 25, 25);
        root.setBackgroundColor(Color.rgb(20, 27, 40));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);

        setContentView(scroll);
    }

    TextView teks(String isi, int ukuran, int warna) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(ukuran);
        t.setTextColor(warna);
        t.setPadding(8, 15, 8, 15);
        return t;
    }

    Button tombol(String isi) {
        Button b = new Button(this);
        b.setText(isi);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(38, 110, 180)
            )
        );

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(
                -1, -2
            );
        p.setMargins(0, 8, 0, 8);
        b.setLayoutParams(p);

        return b;
    }

    void tampilkanMenu() {
        buatTampilan();

        title = teks(
            "🌙 PETUALANGAN ANAK",
            27, Color.YELLOW
        );
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView gambar = teks(
            "🏚️ 🔦 👦 👧 🌲",
            35, Color.WHITE
        );
        gambar.setGravity(Gravity.CENTER);
        root.addView(gambar);

        root.addView(teks(
            "MISI: KELUAR DARI RUMAH MISTERIUS",
            19, Color.CYAN
        ));

        root.addView(teks(
            "Tiga orang anak sedang bermain. " +
            "Tiba-tiba mereka dibawa secara paksa " +
            "oleh seorang pria asing ke sebuah rumah " +
            "terpencil. Kini mereka harus bekerja sama " +
            "untuk menemukan jalan keluar dan meminta pertolongan.\n\n" +
            "Apakah mereka berhasil menyelamatkan diri?",
            17, Color.WHITE
        ));

        Button mulai = tombol("▶ MULAI PETUALANGAN");
        root.addView(mulai);

        mulai.setOnClickListener(v -> mulaiGame());
    }

    void mulaiGame() {
        energi = 100;
        keberanian = 50;
        kunci = 0;
        teman = 0;
        babak = 0;

        babakSatu();
    }

    void buatGame(String cerita) {
        buatTampilan();

        title = teks("🏚️ RUMAH MISTERIUS",
            23, Color.YELLOW);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        status = teks(
            "❤️ Energi: " + energi +
            "     💪 Keberanian: " + keberanian +
            "\n🔑 Kunci: " + kunci +
            "     👦 Teman: " + teman + "/2",
            16, Color.GREEN
        );
        root.addView(status);

        root.addView(teks(
            "━━━━━━━━━━━━━━━━━━",
            15, Color.GRAY
        ));

        story = teks(cerita, 18, Color.WHITE);
        root.addView(story);
    }

    void pilihan(String a, String b, String c,
                 Runnable aksi1,
                 Runnable aksi2,
                 Runnable aksi3) {

        btn1 = tombol(a);
        btn2 = tombol(b);
        btn3 = tombol(c);

        root.addView(btn1);
        root.addView(btn2);
        root.addView(btn3);

        btn1.setOnClickListener(v -> aksi1.run());
        btn2.setOnClickListener(v -> aksi2.run());
        btn3.setOnClickListener(v -> aksi3.run());
    }

    void babakSatu() {
        buatGame(
            "BABAK 1: TERBANGUN\n\n" +
            "Andi membuka matanya. Ia berada di sebuah " +
            "ruangan gelap bersama Budi dan Siti.\n\n" +
            "Andi: \"Teman-teman, bangun! Kita harus keluar!\"\n\n" +
            "Siti: \"Aku takut, Andi... Di mana kita?\"\n\n" +
            "Dari kejauhan terdengar suara langkah kaki."
        );

        pilihan(
            "🔦 Mencari senter",
            "🚪 Memeriksa pintu",
            "🗣️ Memanggil bantuan",

            () -> {
                keberanian += 10;
                babakDua();
            },

            () -> {
                energi -= 10;
                babakDua();
            },

            () -> {
                keberanian += 5;
                babakDua();
            }
        );
    }

    void babakDua() {
        buatGame(
            "BABAK 2: MENCARI JALAN\n\n" +
            "Ketiga anak melihat sebuah lemari tua. " +
            "Ada sesuatu yang berkilauan di dalamnya.\n\n" +
            "Budi: \"Sepertinya ada kunci!\"\n\n" +
            "Siti: \"Tapi bagaimana cara mengambilnya?\""
        );

        pilihan(
            "🔑 Mengambil kunci",
            "🔍 Memeriksa meja",
            "🤝 Menenangkan teman",

            () -> {
                kunci++;
                babakTiga();
            },

            () -> {
                keberanian += 15;
                babakTiga();
            },

            () -> {
                energi += 10;
                babakTiga();
            }
        );
    }

    void babakTiga() {
        buatGame(
            "BABAK 3: TEMAN TERPISAH\n\n" +
            "Andi mendengar suara seseorang dari ruangan " +
            "sebelah.\n\n" +
            "Andi: \"Itu suara anak lain! Kita harus menolongnya!\"\n\n" +
            "Budi: \"Kita harus berhati-hati. Jangan sampai " +
            "kita kehilangan kesempatan untuk meminta bantuan.\""
        );

        pilihan(
            "👦 Menyelamatkan teman",
            "📱 Mencari telepon",
            "🚪 Mencari pintu keluar",

            () -> {
                teman++;
                babakEmpat();
            },

            () -> {
                keberanian += 10;
                babakEmpat();
            },

            () -> {
                if (kunci > 0) {
                    babakLima();
                } else {
                    energi -= 10;
                    babakEmpat();
                }
            }
        );
    }

    void babakEmpat() {
        buatGame(
            "BABAK 4: HARAPAN\n\n" +
            "Ketiga anak menemukan sebuah telepon tua. " +
            "Ternyata masih bisa digunakan!\n\n" +
            "Siti: \"Andi! Kita bisa meminta bantuan!\"\n\n" +
            "Andi: \"Tenang, kita akan segera pulang.\""
        );

        pilihan(
            "📞 Menghubungi polisi",
            "🔦 Mencari jalan aman",
            "🤝 Menguatkan teman",

            () -> {
                keberanian += 20;
                babakLima();
            },

            () -> {
                energi -= 5;
                babakLima();
            },

            () -> {
                energi += 10;
                babakLima();
            }
        );
    }

    void babakLima() {
        buatGame(
            "BABAK 5: PINTU KELUAR\n\n" +
            "Andi melihat sebuah pintu menuju halaman. " +
            "Mereka harus segera menuju tempat aman.\n\n" +
            "Budi: \"Ayo! Kita bisa melakukannya!\"\n\n" +
            "Siti: \"Aku ingin bertemu keluargaku lagi.\""
        );

        pilihan(
            "🔑 Membuka pintu",
            "📢 Meminta pertolongan",
            "🏃 Menuju tempat aman",

            () -> {
                if (kunci > 0) {
                    teman++;
                    ending();
                } else {
                    energi -= 15;
                    babakEnam();
                }
            },

            () -> {
                keberanian += 20;
                ending();
            },

            () -> {
                ending();
            }
        );
    }

    void babakEnam() {
        buatGame(
            "BABAK 6: KESEMPATAN TERAKHIR\n\n" +
            "Anak-anak menemukan jendela yang menghadap " +
            "ke jalan raya. Mereka melihat seorang warga.\n\n" +
            "Andi: \"Tolong! Kami membutuhkan bantuan!\""
        );

        pilihan(
            "📢 Memanggil warga",
            "🔦 Memberi tanda dengan senter",
            "🤝 Tetap bersama teman",

            () -> {
                keberanian += 20;
                ending();
            },

            () -> {
                ending();
            },

            () -> {
                energi += 10;
                ending();
            }
        );
    }

    void ending() {
        buatGame(
            "🎉 AKHIR PETUALANGAN\n\n" +
            "Suara sirene terdengar dari kejauhan.\n\n" +
            "Petugas kepolisian dan warga datang " +
            "memberikan pertolongan.\n\n" +
            "Andi: \"Akhirnya kita selamat!\"\n\n" +
            "Siti: \"Terima kasih, semuanya.\"\n\n" +
            "Ketiga anak akhirnya kembali bertemu " +
            "keluarga mereka.\n\n" +
            "Mereka belajar bahwa keberanian, " +
            "persahabatan, dan saling menolong " +
            "sangat berarti.\n\n" +
            "🏆 MISI PENYELAMATAN SELESAI!"
        );

        TextView hasil = teks(
            "Energi akhir: " + energi +
            "\nKeberanian: " + keberanian +
            "\nTeman terselamatkan: " + teman,
            18, Color.GREEN
        );

        root.addView(hasil);

        Button ulang = tombol("🔄 MAIN LAGI");
        root.addView(ulang);

        ulang.setOnClickListener(v -> mulaiGame());

        Button menu = tombol("🏠 MENU UTAMA");
        root.addView(menu);

        menu.setOnClickListener(v -> tampilkanMenu());
    }

    @Override
    public void onBackPressed() {
        tampilkanMenu();
    }
}
