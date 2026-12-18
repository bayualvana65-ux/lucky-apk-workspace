package com.penculikan;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    LinearLayout mainLayout;
    TextView title, story, status;
    int chapter = 0;
    int progress = 0;

    String[] chapters = {
        "HARI PERTAMA",
        "HARI KEDUA",
        "HARI KETIGA",
        "MINGGU PERTAMA",
        "MINGGU KEDUA",
        "MINGGU KETIGA",
        "MINGGU KEEMPAT",
        "PENYELAMATAN"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showMenu();
    }

    void setup(String heading) {

        ScrollView scroll = new ScrollView(this);

        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(25, 25, 25, 25);
        mainLayout.setBackgroundColor(Color.rgb(25, 25, 35));

        title = new TextView(this);
        title.setText(heading);
        title.setTextSize(25);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setPadding(5, 20, 5, 25);

        story = new TextView(this);
        story.setTextSize(17);
        story.setTextColor(Color.WHITE);
        story.setPadding(10, 20, 10, 25);
        story.setLineSpacing(8, 1);

        status = new TextView(this);
        status.setTextColor(Color.YELLOW);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        status.setPadding(5, 15, 5, 15);

        mainLayout.addView(title);
        mainLayout.addView(status);
        mainLayout.addView(story);

        scroll.addView(mainLayout);
        setContentView(scroll);
    }

    void addButton(String text, Runnable action) {

        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(15);
        button.setAllCaps(false);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                -1, -2
            );

        params.setMargins(5, 10, 5, 10);

        mainLayout.addView(button, params);

        button.setOnClickListener(v -> action.run());
    }

    void showMenu() {

        setup("MISTERI ANAK YANG HILANG");

        status.setText("GAME PETUALANGAN • MISTERI • DRAMA");

        story.setText(
            "Sebuah kisah fiksi tentang seorang anak kecil " +
            "yang tiba-tiba menghilang dari lingkungan tempat tinggalnya.\n\n" +
            "Seorang perempuan bernama Ratna mengalami gangguan " +
            "kejiwaan dan memiliki keyakinan keliru bahwa anak " +
            "yang ditemuinya adalah anak kandungnya.\n\n" +
            "Tanpa sepengetahuan keluarga, anak tersebut dibawa " +
            "ke rumahnya. Hari demi hari berlalu. Keluarga anak " +
            "mulai melakukan pencarian.\n\n" +
            "Mampukah kamu menemukan anak tersebut dan membawanya " +
            "kembali kepada keluarganya?"
        );

        addButton("MULAI PERMAINAN", () -> {
            chapter = 0;
            progress = 0;
            nextChapter();
        });

        addButton("KELUAR", () -> finish());
    }

    void nextChapter() {

        switch (chapter) {
            case 0:
                dayOne();
                break;

            case 1:
                dayTwo();
                break;

            case 2:
                dayThree();
                break;

            case 3:
                weekOne();
                break;

            case 4:
                weekTwo();
                break;

            case 5:
                weekThree();
                break;

            case 6:
                weekFour();
                break;

            case 7:
                rescue();
                break;

            default:
                ending();
                break;
        }
    }

    void dayOne() {

        setup("HARI PERTAMA");

        status.setText("BAB 1 • AWAL MULA");

        story.setText(
            "Pagi itu, seorang anak bernama Dimas sedang " +
            "bermain di halaman rumah.\n\n" +
            "Seorang perempuan bernama Ratna melihat Dimas " +
            "dari kejauhan.\n\n" +
            "RATNA: \"Nak... sini sebentar. Kamu anak Ibu, kan?\"\n\n" +
            "DIMAS: \"Bukan, Bu. Aku mau pulang.\"\n\n" +
            "Ratna mengalami delusi dan mengira Dimas adalah " +
            "anaknya yang telah lama hilang.\n\n" +
            "Ketika Dimas tidak berada dalam pengawasan, " +
            "Ratna membawanya ke rumahnya.\n\n" +
            "Keluarga Dimas mulai menyadari bahwa anak mereka hilang."
        );

        addButton("Cari tahu siapa Ratna", () -> {
            progress += 1;
            chapter++;
            nextChapter();
        });

        addButton("Hubungi keluarga Dimas", () -> {
            progress += 2;
            chapter++;
            nextChapter();
        });
    }

    void dayTwo() {

        setup("HARI KEDUA");

        status.setText("BAB 2 • RUMAH MISTERIUS");

        story.setText(
            "Dimas berada di rumah Ratna.\n\n" +
            "Ratna menyediakan makanan, pakaian, dan tempat tidur.\n\n" +
            "RATNA: \"Anakku sayang, sekarang kamu tinggal bersama Ibu.\"\n\n" +
            "DIMAS: \"Aku mau Mama... Aku mau pulang.\"\n\n" +
            "Ratna tetap percaya bahwa Dimas adalah anak kandungnya.\n\n" +
            "Ia bahkan berusaha menyusui Dimas karena mengira " +
            "dirinya adalah ibu kandung anak tersebut. " +
            "Dimas merasa bingung dan ketakutan.\n\n" +
            "Di sisi lain, keluarga Dimas mulai melaporkan " +
            "kehilangan anak kepada pihak berwenang."
        );

        addButton("Cari bantuan pihak berwenang", () -> {
            progress += 2;
            chapter++;
            nextChapter();
        });

        addButton("Menunggu informasi warga", () -> {
            progress += 1;
            chapter++;
            nextChapter();
        });
    }

    void dayThree() {

        setup("HARI KETIGA");

        status.setText("BAB 3 • TANGISAN DI MALAM HARI");

        story.setText(
            "Malam mulai tiba.\n\n" +
            "Dimas duduk di sudut kamar sambil memeluk bonekanya.\n\n" +
            "DIMAS: \"Ibu... aku ingin bertemu Mama asliku.\"\n\n" +
            "RATNA: \"Jangan menangis, Nak. Ibu di sini.\"\n\n" +
            "DIMAS: \"Namaku Dimas, bukan anak Ibu.\"\n\n" +
            "Ratna terdiam. Ia terlihat kebingungan.\n\n" +
            "Sementara itu, seorang tetangga melihat sesuatu " +
            "yang mencurigakan di sekitar rumah Ratna."
        );

        addButton("Temui tetangga", () -> {
            progress += 2;
            chapter++;
            nextChapter();
        });

        addButton("Selidiki informasi kehilangan", () -> {
            progress += 1;
            chapter++;
            nextChapter();
        });
    }

    void weekOne() {

        setup("MINGGU PERTAMA");

        status.setText("BAB 4 • TUJUH HARI BERLALU");

        story.setText(
            "Sudah tujuh hari Dimas tidak pulang.\n\n" +
            "Ratna semakin yakin bahwa Dimas adalah anaknya.\n\n" +
            "Setiap pagi ia menyiapkan sarapan dan pakaian untuk Dimas.\n\n" +
            "RATNA: \"Hari ini kita bermain bersama, ya, Nak.\"\n\n" +
            "DIMAS: \"Aku mau pulang. Mama pasti mencariku.\"\n\n" +
            "Di rumah, ibu Dimas menangis setiap malam.\n\n" +
            "IBU DIMAS: \"Nak, kamu di mana? Mama merindukanmu.\"\n\n" +
            "Pencarian semakin diperluas."
        );

        addButton("Periksa laporan warga", () -> {
            progress += 2;
            chapter++;
            nextChapter();
        });

        addButton("Cari petunjuk lainnya", () -> {
            progress += 1;
            chapter++;
            nextChapter();
        });
    }

    void weekTwo() {

        setup("MINGGU KEDUA");

        status.setText("BAB 5 • DUA MINGGU KEMUDIAN");

        story.setText(
            "Dua minggu telah berlalu.\n\n" +
            "Ratna masih menganggap Dimas sebagai anaknya.\n\n" +
            "Ia memperlakukan Dimas seperti seorang ibu " +
            "yang sedang merawat anak kecil.\n\n" +
            "Namun Dimas semakin sering meminta pulang.\n\n" +
            "DIMAS: \"Tolong, Bu. Aku ingin bertemu Mama.\"\n\n" +
            "RATNA: \"Kenapa kamu selalu mengatakan itu? Ibu ini ibumu.\"\n\n" +
            "Seorang warga akhirnya mengenali Dimas dari " +
            "foto anak hilang yang beredar."
        );

        addButton("Laporkan petunjuk kepada polisi", () -> {
            progress += 3;
            chapter++;
            nextChapter();
        });

        addButton("Mencari saksi tambahan", () -> {
            progress += 1;
            chapter++;
            nextChapter();
        });
    }

    void weekThree() {

        setup("MINGGU KETIGA");

        status.setText("BAB 6 • PETUNJUK TERUNGKAP");

        story.setText(
            "Tiga minggu telah berlalu.\n\n" +
            "Polisi mendapatkan informasi mengenai keberadaan " +
            "seorang anak di rumah Ratna.\n\n" +
            "PETUGAS: \"Apakah benar ada seorang anak kecil " +
            "yang tinggal di rumah ini?\"\n\n" +
            "TETANGGA: \"Iya, Pak. Saya beberapa kali melihatnya.\"\n\n" +
            "Petugas mulai mengumpulkan informasi untuk " +
            "memastikan keselamatan anak tersebut.\n\n" +
            "Nama Dimas akhirnya muncul dalam penyelidikan."
        );

        addButton("Dampingi petugas melakukan pemeriksaan", () -> {
            progress += 3;
            chapter++;
            nextChapter();
        });

        addButton("Cari informasi dari keluarga", () -> {
            progress += 1;
            chapter++;
            nextChapter();
        });
    }

    void weekFour() {

        setup("MINGGU KEEMPAT");

        status.setText("BAB 7 • MENDEKATI AKHIR");

        story.setText(
            "Empat minggu telah berlalu sejak Dimas menghilang.\n\n" +
            "Ratna sedang duduk bersama Dimas di ruang keluarga.\n\n" +
            "RATNA: \"Ibu tidak ingin kehilangan kamu lagi.\"\n\n" +
            "DIMAS: \"Tolong, aku ingin bertemu Mama.\"\n\n" +
            "Tiba-tiba terdengar suara ketukan pintu.\n\n" +
            "TOK! TOK! TOK!\n\n" +
            "POLISI: \"Selamat siang. Kami ingin memastikan " +
            "keadaan anak yang berada di dalam rumah.\"\n\n" +
            "Ratna terlihat terkejut."
        );

        addButton("Lanjutkan proses penyelamatan", () -> {
            progress += 3;
            chapter++;
            nextChapter();
        });
    }

    void rescue() {

        setup("MISI PENYELAMATAN");

        status.setText("BAB 8 • DIMAS HARUS PULANG");

        story.setText(
            "Petugas masuk dengan pendekatan yang tenang.\n\n" +
            "POLISI: \"Bu Ratna, kami ingin berbicara baik-baik.\"\n\n" +
            "RATNA: \"Jangan ambil anak saya! Dia anak saya!\"\n\n" +
            "POLISI: \"Kami memahami Ibu merasa sangat dekat " +
            "dengan anak ini. Namun, kami harus memastikan " +
            "identitas dan keselamatannya.\"\n\n" +
            "Petugas memberikan perlindungan kepada Dimas " +
            "dan menghubungi keluarganya.\n\n" +
            "Dimas akhirnya bertemu kembali dengan ibunya.\n\n" +
            "IBU DIMAS: \"Dimas! Sayang! Akhirnya kamu pulang!\"\n\n" +
            "DIMAS: \"Mama! Aku kangen Mama!\"\n\n" +
            "Ratna kemudian mendapatkan pendampingan " +
            "dan pemeriksaan dari tenaga kesehatan jiwa."
        );

        addButton("Selesaikan cerita", () -> {
            ending();
        });
    }

    void ending() {

        setup("AKHIR CERITA");

        status.setText("MISI SELESAI");

        story.setText(
            "ALHAMDULILLAH!\n\n" +
            "Dimas berhasil ditemukan dan kembali ke pelukan " +
            "keluarganya.\n\n" +
            "Sudah berminggu-minggu keluarga menantikan " +
            "kepulangannya.\n\n" +
            "Sementara itu, Ratna mendapatkan penanganan " +
            "yang sesuai dari tenaga profesional.\n\n" +
            "Kisah ini mengingatkan kita bahwa keselamatan " +
            "anak harus selalu menjadi prioritas. Orang dengan " +
            "gangguan kesehatan jiwa juga membutuhkan " +
            "pertolongan, bukan penghinaan atau kekerasan.\n\n" +
            "TERIMA KASIH TELAH BERMAIN!\n\n" +
            "Petunjuk yang berhasil dikumpulkan: " + progress
        );

        addButton("MAIN LAGI", () -> showMenu());

        addButton("KELUAR GAME", () -> finish());
    }
}
